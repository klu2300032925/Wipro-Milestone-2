import { NavLink, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { Header, Footer } from './pages/Components.jsx'
import Intro from './pages/Intro.jsx'
import Components from './pages/Components.jsx'
import PropsState from './pages/PropsState.jsx'
import Events from './pages/Events.jsx'
import Forms from './pages/Forms.jsx'
import Hoc from './pages/Hoc.jsx'
import { Home, About, Courses, Login, Dashboard, StudentLayout, StudentIndex, StudentDetail } from './pages/Router.jsx'
import Api from './pages/Api.jsx'
import { useAuth } from './auth.jsx'

const links = [['/', 'Home'], ['/intro', 'Intro'], ['/components', 'Components'], ['/props', 'Props & State'], ['/events', 'Events'],
  ['/forms', 'Forms'], ['/hoc', 'HOC'], ['/student', 'Student'], ['/courses', 'Courses'], ['/about', 'About'], ['/dashboard', 'Dashboard'], ['/api-students', 'API']]

function Protected({ children }) {
  const { user } = useAuth()
  const location = useLocation()
  return user ? children : <Navigate to="/login" state={{ from: location.pathname }} replace />
}

export default function App() {
  return (
    <>
      <Header />
      <nav>{links.map(([to, label]) => <NavLink key={to} to={to} end={to === '/'}>{label}</NavLink>)}</nav>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/intro" element={<Intro />} />
        <Route path="/components" element={<Components />} />
        <Route path="/props" element={<PropsState />} />
        <Route path="/events" element={<Events />} />
        <Route path="/forms" element={<Forms />} />
        <Route path="/hoc" element={<Hoc />} />
        <Route path="/student" element={<StudentLayout />}>
          <Route index element={<StudentIndex />} />
          <Route path=":id" element={<StudentDetail />} />
        </Route>
        <Route path="/courses" element={<Courses />} />
        <Route path="/about" element={<About />} />
        <Route path="/login" element={<Login />} />
        <Route path="/dashboard" element={<Protected><Dashboard /></Protected>} />
        <Route path="/api-students" element={<Api />} />
      </Routes>
      <Footer />
    </>
  )
}
