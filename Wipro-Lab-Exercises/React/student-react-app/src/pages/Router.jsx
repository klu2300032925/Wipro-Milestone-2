import { useState } from 'react'
import { Link, Outlet, useLocation, useNavigate, useParams } from 'react-router-dom'
import { students, courses } from '../data.js'
import { useAuth } from '../auth.jsx'

export const Home = () => <><h2>Home</h2><p>Welcome to the Student Management System.</p></>
export const About = () => <><h2>About</h2><p>React lab exercises with Router and Context.</p></>
export const Courses = () => <><h2>Courses</h2><ul>{courses.map(c => <li key={c}>{c}</li>)}</ul></>
export const StudentLayout = () => <><h2>Student (nested routes)</h2><Outlet /></>
export const StudentIndex = () => <ul>{students.map(s => <li key={s.id}><Link to={`${s.id}`}>{s.name}</Link></li>)}</ul>
export function StudentDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const s = students.find(x => x.id === Number(id))
  return <>{s ? <p>ID {s.id}: {s.name}, {s.department}, marks {s.marks}</p> : <p>Student not found</p>}<button onClick={() => navigate('/student')}>Back</button></>
}
export function Login() {
  const [name, setName] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()
  const from = useLocation().state?.from || '/dashboard'
  return <form onSubmit={e => { e.preventDefault(); if (name.trim()) { login(name); navigate(from) } }}><h2>Login (demo)</h2>
    <input placeholder="User name" value={name} onChange={e => setName(e.target.value)} /><button>Login</button></form>
}
export function Dashboard() {
  const { user, logout } = useAuth()
  return <><h2>Student Dashboard (protected)</h2><p>Logged in as {user}</p><p>Total students: {students.length}</p><button onClick={logout}>Logout</button></>
}
