function Welcome({ student }) {
  return <div className="card"><h3>Welcome, {student.name}</h3><p>ID: {student.id}</p><p>Department: {student.department}</p></div>
}
export default function Intro() {
  return (
    <>
      <h2>React Introduction</h2>
      <Welcome student={{ id: 1, name: 'Asha', department: 'CSE' }} />
      <ul>
        <li>package.json: dependencies and scripts</li><li>src: application source</li><li>public: static files served as they are</li>
        <li>App.jsx: root component</li><li>main.jsx: entry point that renders App</li>
      </ul>
    </>
  )
}
