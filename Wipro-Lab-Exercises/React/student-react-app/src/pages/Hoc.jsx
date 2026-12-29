import { useEffect, useState } from 'react'
import { students, courses } from '../data.js'

function withLogger(Wrapped) {
  return function Logged(props) {
    useEffect(() => { console.log(`[withLogger] ${Wrapped.name} mounted`, props) }, [])
    return <Wrapped {...props} />
  }
}
function StudentList() { return <ul>{students.map(s => <li key={s.id}>{s.name}</li>)}</ul> }
function CourseList() { return <ul>{courses.map(c => <li key={c}>{c}</li>)}</ul> }
const LoggedStudents = withLogger(StudentList)
const LoggedCourses = withLogger(CourseList)

function Toggle({ render }) {
  const [on, setOn] = useState(false)
  return render(on, () => setOn(!on))
}
export default function Hoc() {
  return (
    <>
      <h2>HOC and Render Props</h2>
      <LoggedStudents /><LoggedCourses />
      <Toggle render={(on, flip) => <button onClick={flip}>Render prop: {on ? 'ON' : 'OFF'}</button>} />
      <h3>Comparison</h3>
      <ul>
        <li>Normal component: takes props and returns UI.</li>
        <li>Higher Order Component: a function that wraps a component to add behaviour.</li>
        <li>Render props: a component shares its logic by calling a function prop.</li>
      </ul>
    </>
  )
}
