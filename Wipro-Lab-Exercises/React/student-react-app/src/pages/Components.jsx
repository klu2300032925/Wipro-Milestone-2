import { students } from '../data.js'
export const Header = () => <header><h1>Student Management System</h1></header>
export const Footer = () => <footer><hr />Wipro Lab Practice</footer>
export const StudentCard = ({ student }) => <div className="card"><b>{student.name}</b><div>{student.department}</div></div>
export const StudentList = () => <div>{students.map(s => <StudentCard key={s.id} student={s} />)}</div>
export const StudentDetails = ({ student }) => <p>Details: {student.id} - {student.name} - {student.department} - {student.marks}</p>
export default function Components() {
  return <><h2>Components and JSX</h2><StudentList /><StudentDetails student={students[0]} /></>
}
