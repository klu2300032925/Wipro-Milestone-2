import { useRef, useState } from 'react'
const empty = { name: '', roll: '', email: '', department: '', gender: '' }

function validate(v) {
  const e = {}
  Object.keys(empty).forEach(k => { if (!v[k].trim()) e[k] = `${k} is required` })
  if (v.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v.email)) e.email = 'Enter a valid email'
  if (v.roll && !/^[0-9]{2}[A-Z]{2}[0-9]{3}$/.test(v.roll)) e.roll = 'Roll number format: 22CS001'
  return e
}
export function RegistrationForm({ onSubmit }) {
  const [values, setValues] = useState(empty)
  const [errors, setErrors] = useState({})
  const change = e => setValues({ ...values, [e.target.name]: e.target.value })
  const submit = e => {
    e.preventDefault()
    const found = validate(values)
    setErrors(found)
    if (!Object.keys(found).length) { onSubmit(values); setValues(empty) }
  }
  const error = k => errors[k] && <span className="error">{errors[k]}</span>
  return (
    <form onSubmit={submit} noValidate>
      <div><input name="name" placeholder="Student Name" value={values.name} onChange={change} />{error('name')}</div>
      <div><input name="roll" placeholder="Roll Number (22CS001)" value={values.roll} onChange={change} />{error('roll')}</div>
      <div><input name="email" placeholder="Email" value={values.email} onChange={change} />{error('email')}</div>
      <div><select name="department" value={values.department} onChange={change}><option value="">Department</option><option>CSE</option><option>ECE</option><option>IT</option></select>{error('department')}</div>
      <div>{['Female', 'Male', 'Other'].map(g => <label key={g}><input type="radio" name="gender" value={g} checked={values.gender === g} onChange={change} />{g}</label>)}{error('gender')}</div>
      <button type="submit">Register</button>
    </form>
  )
}
function Uncontrolled() {
  const ref = useRef(null)
  const [value, setValue] = useState('')
  return <form onSubmit={e => { e.preventDefault(); setValue(ref.current.value) }}><input ref={ref} defaultValue="" placeholder="Uncontrolled name" /><button>Read</button> {value}</form>
}
export default function Forms() {
  const [submitted, setSubmitted] = useState(null)
  return <><h2>Student Registration (controlled)</h2><RegistrationForm onSubmit={setSubmitted} />
    {submitted && <div className="card">{Object.entries(submitted).map(([k, v]) => <div key={k}>{k}: {v}</div>)}</div>}
    <h3>Uncontrolled component</h3><Uncontrolled /></>
}
