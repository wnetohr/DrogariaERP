import type { InputHTMLAttributes } from 'react'
import './Checkbox.css'

interface CheckboxProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
}

export function Checkbox({ label, id, className, ...props }: CheckboxProps) {
  const inputId = id ?? props.name
  const classes = ['checkbox', className].filter(Boolean).join(' ')

  return (
    <label className={classes} htmlFor={inputId}>
      <input id={inputId} type="checkbox" {...props} />
      <span className="checkbox__label">{label}</span>
    </label>
  )
}
