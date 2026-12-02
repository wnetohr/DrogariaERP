package com.drogaria.erp.service;

import com.drogaria.erp.dto.SaidaRequest;
import com.drogaria.erp.dto.SaidaResponse;
import com.drogaria.erp.entity.DispensacaoControlada;
import com.drogaria.erp.entity.Lote;
import com.drogaria.erp.entity.Movimentacao;
import com.drogaria.erp.entity.Produto;
import com.drogaria.erp.entity.TipoMovimentacao;
import com.drogaria.erp.repository.DispensacaoControladaRepository;
import com.drogaria.erp.repository.LoteRepository;
import com.drogaria.erp.repository.MovimentacaoRepository;
import com.drogaria.erp.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaidaServiceTest {

    private static final long PRODUTO_ID = 1L;
    private static final LocalDate HOJE = LocalDate.now();

    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private LoteRepository loteRepository;
    @Mock
    private MovimentacaoRepository movimentacaoRepository;
    @Mock
    private DispensacaoControladaRepository dispensacaoControladaRepository;

    @InjectMocks
    private SaidaService service;

    private final AtomicLong sequenciaMovimentacao = new AtomicLong(100);

    @BeforeEach
    void simularPersistencia() {
        lenient().when(loteRepository.save(any(Lote.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(movimentacaoRepository.save(any(Movimentacao.class))).thenAnswer(inv -> {
            Movimentacao m = inv.getArgument(0);
            m.setId(sequenciaMovimentacao.incrementAndGet());
            return m;
        });
        lenient().when(dispensacaoControladaRepository.save(any(DispensacaoControlada.class))).thenAnswer(inv -> {
            DispensacaoControlada d = inv.getArgument(0);
            d.setId(500L);
            return d;
        });
    }

    @Nested
    class Fefo {

        @Test
        void baixaNoLoteQueVencePrimeiro() {
            Produto produto = produto(false);
            Lote venceAntes = lote(10L, produto, "A", HOJE.plusDays(30), 10);
            Lote venceDepois = lote(11L, produto, "B", HOJE.plusDays(90), 10);
            dadoProdutoComLotes(produto, venceAntes, venceDepois);

            SaidaResponse resposta = service.registrar(saida(4));

            assertThat(resposta.baixas()).singleElement().satisfies(b -> {
                assertThat(b.numeroLote()).isEqualTo("A");
                assertThat(b.quantidadeBaixada()).isEqualTo(4);
                assertThat(b.quantidadeRestante()).isEqualTo(6);
            });
            assertThat(venceAntes.getQuantidadeAtual()).isEqualTo(6);
            assertThat(venceDepois.getQuantidadeAtual()).isEqualTo(10);
        }

        @Test
        void distribuiEntreLotesQuandoOPrimeiroNaoBasta() {
            Produto produto = produto(false);
            Lote primeiro = lote(10L, produto, "A", HOJE.plusDays(30), 3);
            Lote segundo = lote(11L, produto, "B", HOJE.plusDays(60), 10);
            Lote terceiro = lote(12L, produto, "C", HOJE.plusDays(90), 10);
            dadoProdutoComLotes(produto, primeiro, segundo, terceiro);

            SaidaResponse resposta = service.registrar(saida(5));

            assertThat(resposta.baixas())
                    .extracting(SaidaResponse.LoteBaixa::numeroLote, SaidaResponse.LoteBaixa::quantidadeBaixada)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple("A", 3),
                            org.assertj.core.groups.Tuple.tuple("B", 2));
            assertThat(primeiro.getQuantidadeAtual()).isZero();
            assertThat(segundo.getQuantidadeAtual()).isEqualTo(8);
            assertThat(terceiro.getQuantidadeAtual()).isEqualTo(10);
        }

        @Test
        void ignoraLotesZerados() {
            Produto produto = produto(false);
            Lote zerado = lote(10L, produto, "A", HOJE.plusDays(10), 0);
            Lote comSaldo = lote(11L, produto, "B", HOJE.plusDays(60), 5);
            dadoProdutoComLotes(produto, zerado, comSaldo);

            SaidaResponse resposta = service.registrar(saida(2));

            assertThat(resposta.baixas()).extracting(SaidaResponse.LoteBaixa::numeroLote).containsExactly("B");
            verify(movimentacaoRepository, times(1)).save(any(Movimentacao.class));
        }

        @Test
        void registraUmaMovimentacaoDeSaidaPorLoteBaixado() {
            Produto produto = produto(false);
            Lote a = lote(10L, produto, "A", HOJE.plusDays(30), 2);
            Lote b = lote(11L, produto, "B", HOJE.plusDays(60), 5);
            dadoProdutoComLotes(produto, a, b);

            service.registrar(saida(4));

            ArgumentCaptor<Movimentacao> captor = ArgumentCaptor.forClass(Movimentacao.class);
            verify(movimentacaoRepository, times(2)).save(captor.capture());
            assertThat(captor.getAllValues())
                    .extracting(m -> m.getLote().getNumeroLote(), Movimentacao::getQuantidade, Movimentacao::getTipo)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple("A", 2, TipoMovimentacao.SAIDA),
                            org.assertj.core.groups.Tuple.tuple("B", 2, TipoMovimentacao.SAIDA));
            assertThat(captor.getAllValues()).allSatisfy(m -> assertThat(m.getDataHora()).isNotNull());
        }

        @Test
        void consomeExatamenteTodoOEstoque() {
            Produto produto = produto(false);
            Lote a = lote(10L, produto, "A", HOJE.plusDays(30), 2);
            Lote b = lote(11L, produto, "B", HOJE.plusDays(60), 3);
            dadoProdutoComLotes(produto, a, b);

            service.registrar(saida(5));

            assertThat(a.getQuantidadeAtual()).isZero();
            assertThat(b.getQuantidadeAtual()).isZero();
        }

        @Test
        void recusaQuandoEstoqueTotalInsuficiente() {
            Produto produto = produto(false);
            dadoProdutoComLotes(produto,
                    lote(10L, produto, "A", HOJE.plusDays(30), 2),
                    lote(11L, produto, "B", HOJE.plusDays(60), 2));

            assertThatThrownBy(() -> service.registrar(saida(5)))
                    .isInstanceOfSatisfying(ResponseStatusException.class, e -> {
                        assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(e.getReason()).isEqualTo("Estoque insuficiente para o produto");
                    });
        }

        @Test
        void recusaQuandoProdutoNaoTemLotes() {
            Produto produto = produto(false);
            dadoProdutoComLotes(produto);

            assertThatThrownBy(() -> service.registrar(saida(1)))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            e -> assertThat(e.getReason()).isEqualTo("Estoque insuficiente para o produto"));
        }

    }

    @Nested
    class LotesVencidos {

        @Test
        void pulaLoteVencidoEDaBaixaNoProximoValido() {
            Produto produto = produto(false);
            Lote vencido = lote(10L, produto, "V", HOJE.minusDays(1), 10);
            Lote valido = lote(11L, produto, "A", HOJE.plusDays(30), 10);
            dadoProdutoComLotes(produto, vencido, valido);

            SaidaResponse resposta = service.registrar(saida(3));

            assertThat(resposta.baixas()).extracting(SaidaResponse.LoteBaixa::numeroLote).containsExactly("A");
            assertThat(vencido.getQuantidadeAtual()).isEqualTo(10);
            assertThat(valido.getQuantidadeAtual()).isEqualTo(7);
        }

        @Test
        void loteQueVenceHojeAindaPodeSerDispensado() {
            Produto produto = produto(false);
            Lote venceHoje = lote(10L, produto, "H", HOJE, 5);
            dadoProdutoComLotes(produto, venceHoje);

            SaidaResponse resposta = service.registrar(saida(2));

            assertThat(resposta.baixas()).extracting(SaidaResponse.LoteBaixa::numeroLote).containsExactly("H");
            assertThat(venceHoje.getQuantidadeAtual()).isEqualTo(3);
        }

        @Test
        void recusaQuandoSoHaEstoqueVencidoEInformaQuantidadeBloqueada() {
            Produto produto = produto(false);
            dadoProdutoComLotes(produto,
                    lote(10L, produto, "V1", HOJE.minusDays(40), 4),
                    lote(11L, produto, "V2", HOJE.minusDays(1), 6));

            assertThatThrownBy(() -> service.registrar(saida(1)))
                    .isInstanceOfSatisfying(ResponseStatusException.class, e -> {
                        assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(e.getReason()).isEqualTo(
                                "Estoque insuficiente para o produto (10 un. em lotes vencidos não podem ser dispensadas)");
                    });
            verify(movimentacaoRepository, never()).save(any());
        }

        @Test
        void estoqueVencidoNaoCompletaQuantidadeFaltante() {
            Produto produto = produto(false);
            Lote vencido = lote(10L, produto, "V", HOJE.minusDays(1), 10);
            Lote valido = lote(11L, produto, "A", HOJE.plusDays(30), 2);
            dadoProdutoComLotes(produto, vencido, valido);

            assertThatThrownBy(() -> service.registrar(saida(5)))
                    .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getReason())
                            .isEqualTo("Estoque insuficiente para o produto (10 un. em lotes vencidos não podem ser dispensadas)"));
        }

        @Test
        void controladoVencidoNaoGeraDispensacao() {
            Produto produto = produto(true);
            dadoProdutoComLotes(produto, lote(10L, produto, "V", HOJE.minusDays(1), 10));

            assertThatThrownBy(() -> service.registrar(
                    new SaidaRequest(PRODUTO_ID, 1, "Maria", "Dr. Lima", "CRM/MG 1")))
                    .isInstanceOf(ResponseStatusException.class);
            verify(dispensacaoControladaRepository, never()).save(any());
        }
    }

    @Nested
    class ProdutoInexistente {

        @Test
        void recusaProdutoInexistente() {
            when(produtoRepository.findById(PRODUTO_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.registrar(saida(1)))
                    .isInstanceOfSatisfying(ResponseStatusException.class,
                            e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
            verifyNoInteractions(loteRepository, movimentacaoRepository, dispensacaoControladaRepository);
        }
    }

    @Nested
    class Controlados {

        @ParameterizedTest(name = "paciente=''{0}'', prescritor=''{1}'', crm=''{2}''")
        @CsvSource(value = {
                "NULL,      Dr. Lima, CRM/MG 1",
                "Maria,     NULL,     CRM/MG 1",
                "Maria,     Dr. Lima, NULL",
                "'   ',     Dr. Lima, CRM/MG 1",
                "Maria,     '',       CRM/MG 1",
                "Maria,     Dr. Lima, '  '",
                "NULL,      NULL,     NULL",
        }, nullValues = "NULL")
        void exigePacientePrescritorECrm(String paciente, String prescritor, String crm) {
            Produto produto = produto(true);
            when(produtoRepository.findById(PRODUTO_ID)).thenReturn(Optional.of(produto));

            assertThatThrownBy(() -> service.registrar(new SaidaRequest(PRODUTO_ID, 1, paciente, prescritor, crm)))
                    .isInstanceOfSatisfying(ResponseStatusException.class, e -> {
                        assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(e.getReason())
                                .isEqualTo("Para medicamentos controlados, informe paciente, prescritor e CRM");
                    });
            verifyNoInteractions(loteRepository, movimentacaoRepository, dispensacaoControladaRepository);
        }

        @Test
        void registraDispensacaoVinculadaAPrimeiraMovimentacao() {
            Produto produto = produto(true);
            dadoProdutoComLotes(produto,
                    lote(10L, produto, "A", HOJE.plusDays(30), 1),
                    lote(11L, produto, "B", HOJE.plusDays(60), 5));

            SaidaResponse resposta = service.registrar(
                    new SaidaRequest(PRODUTO_ID, 3, "  Maria  ", " Dr. Lima ", " CRM/MG 1 "));

            ArgumentCaptor<DispensacaoControlada> captor = ArgumentCaptor.forClass(DispensacaoControlada.class);
            verify(dispensacaoControladaRepository).save(captor.capture());
            DispensacaoControlada dispensacao = captor.getValue();
            assertThat(dispensacao.getPaciente()).isEqualTo("Maria");
            assertThat(dispensacao.getPrescritor()).isEqualTo("Dr. Lima");
            assertThat(dispensacao.getCrm()).isEqualTo("CRM/MG 1");
            assertThat(dispensacao.getMovimentacao().getLote().getNumeroLote()).isEqualTo("A");
            assertThat(resposta.controlado()).isTrue();
            assertThat(resposta.dispensacaoId()).isEqualTo(500L);
        }

        @Test
        void naoRegistraDispensacaoQuandoEstoqueInsuficiente() {
            Produto produto = produto(true);
            dadoProdutoComLotes(produto, lote(10L, produto, "A", HOJE.plusDays(30), 1));

            assertThatThrownBy(() -> service.registrar(
                    new SaidaRequest(PRODUTO_ID, 2, "Maria", "Dr. Lima", "CRM/MG 1")))
                    .isInstanceOf(ResponseStatusException.class);
            verify(dispensacaoControladaRepository, never()).save(any());
        }

        @Test
        void produtoNaoControladoDispensaDadosDoPaciente() {
            Produto produto = produto(false);
            dadoProdutoComLotes(produto, lote(10L, produto, "A", HOJE.plusDays(30), 5));

            SaidaResponse resposta = service.registrar(saida(1));

            assertThat(resposta.controlado()).isFalse();
            assertThat(resposta.dispensacaoId()).isNull();
            verify(dispensacaoControladaRepository, never()).save(any());
        }
    }

    private void dadoProdutoComLotes(Produto produto, Lote... lotesOrdenadosPorValidade) {
        when(produtoRepository.findById(PRODUTO_ID)).thenReturn(Optional.of(produto));
        when(loteRepository.findByProdutoIdOrderByDataValidadeAscIdAsc(PRODUTO_ID))
                .thenReturn(List.of(lotesOrdenadosPorValidade));
    }

    private static SaidaRequest saida(int quantidade) {
        return new SaidaRequest(PRODUTO_ID, quantidade, null, null, null);
    }

    private static Produto produto(boolean controlado) {
        Produto p = new Produto();
        p.setId(PRODUTO_ID);
        p.setNome(controlado ? "Clonazepam 2mg" : "Dipirona 500mg");
        p.setPreco(BigDecimal.TEN);
        p.setControlado(controlado);
        return p;
    }

    private static Lote lote(Long id, Produto produto, String numero, LocalDate validade, int quantidade) {
        Lote l = new Lote();
        l.setId(id);
        l.setProduto(produto);
        l.setNumeroLote(numero);
        l.setDataValidade(validade);
        l.setQuantidadeAtual(quantidade);
        return l;
    }
}
