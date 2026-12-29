import { useState } from 'react'
import { students } from '../data.js'

function StudentCard({ id, name, department, marks }) {
  return <div className="card">ID: {id}<br />Name: {name}<br />Department: {department}<br />Marks: {marks}</div>
}
function Counter() {
  const [count, setCount] = useState(0)
  return <div><h3>Counter: {count}</h3><button onClick={() => setCount(c => c + 1)}>+</button><button onClick={() => setCount(c => c - 1)}>-</button><button onClick={() => setCount(0)}>Reset</button></div>
}
function Calculator() {
  const [marks, setMarks] = useState(['', '', ''])
  const complete = marks.every(m => m !== '' && m >= 0 && m <= 100)
  const total = marks.reduce((sum, m) => sum + Number(m), 0)
  return (
    <div>
      <h3>Marks Calculator (pass: 35 in each subject)</h3>
      {marks.map((m, i) => <input key={i} type="number" min="0" max="100" placeholder={`Subject ${i + 1}`} value={m}
        onChange={e => setMarks(marks.map((x, j) => j === i ? e.target.value : x))} />)}
      {complete
        ? <p>Total: {total} | Average: {(total / marks.length).toFixed(2)} | {marks.every(m => m >= 35) ? 'Pass' : 'Fail'}</p>
        : <p>Enter all marks between 0 and 100</p>}
    </div>
  )
}
function Search() {
  const [query, setQuery] = useState('')
  const found = students.filter(s => s.name.toLowerCase().includes(query.toLowerCase()))
  return <div><h3>Student Search</h3><input placeholder="Search by name" value={query} onChange={e => setQuery(e.target.value)} />
    <ul>{found.map(s => <li key={s.id}>{s.name} - {s.department}</li>)}</ul></div>
}
export default function PropsState() {
  return <><h2>Props and State</h2>{students.slice(0, 2).map(s => <StudentCard key={s.id} {...s} />)}<Counter /><Calculator /><Search /></>
}
