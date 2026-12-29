import { useEffect, useState } from 'react'

const blank = { studentName: '', department: '', email: '', marks: '' }
async function request(url, options) {
  const res = await fetch('/api' + url, { headers: { 'Content-Type': 'application/json' }, ...options })
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new Error(typeof body.message === 'object' ? Object.values(body.message).join(', ') : body.message || `Request failed (${res.status})`)
  }
  return res.status === 204 ? null : res.json()
}
export default function Api() {
  const [list, setList] = useState([])
  const [form, setForm] = useState(blank)
  const [editing, setEditing] = useState(null)
  const [query, setQuery] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  async function run(action) {
    setLoading(true); setError('')
    try { if (action) await action(); setList(await request('/students')) }
    catch (e) { setError(e.message) }
    finally { setLoading(false) }
  }
  useEffect(() => { run() }, [])

  const save = e => {
    e.preventDefault()
    run(async () => {
      await request(editing ? `/students/${editing}` : '/students', { method: editing ? 'PUT' : 'POST', body: JSON.stringify({ ...form, marks: form.marks === '' ? null : Number(form.marks) }) })
      setForm(blank); setEditing(null)
    })
  }
  const shown = list.filter(s => s.studentName.toLowerCase().includes(query.toLowerCase()))
  return (
    <>
      <h2>Students from Spring Boot API</h2>
      <form onSubmit={save}>
        {Object.keys(blank).map(k => <input key={k} placeholder={k} value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })} />)}
        <button>{editing ? 'Update' : 'Register'}</button>
      </form>
      <input placeholder="Search by name" value={query} onChange={e => setQuery(e.target.value)} />
      {loading && <p>Loading...</p>}
      {error && <p className="error">Error: {error}</p>}
      <table border="1" cellPadding="6">
        <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
        <tbody>{shown.map(s => <tr key={s.studentId}><td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
          <td><button onClick={() => { setEditing(s.studentId); setForm({ studentName: s.studentName, department: s.department, email: s.email, marks: s.marks }) }}>Edit</button>
            <button onClick={() => run(() => request(`/students/${s.studentId}`, { method: 'DELETE' }))}>Delete</button></td></tr>)}</tbody>
      </table>
    </>
  )
}
