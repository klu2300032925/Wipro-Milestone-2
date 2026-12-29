import { Component, useEffect, useRef, useState } from 'react'

class ClassTimer extends Component {
  state = { seconds: 0 }
  componentDidMount() { console.log('componentDidMount'); this.timer = setInterval(() => this.setState(s => ({ seconds: s.seconds + 1 })), 1000) }
  componentDidUpdate() { console.log('componentDidUpdate', this.state.seconds) }
  componentWillUnmount() { console.log('componentWillUnmount'); clearInterval(this.timer) }
  render() { return <p>Class timer: {this.state.seconds}</p> }
}
function HookTimer() {
  const [seconds, setSeconds] = useState(0)
  useEffect(() => {
    console.log('useEffect mount')
    const timer = setInterval(() => setSeconds(s => s + 1), 1000)
    return () => { console.log('useEffect cleanup'); clearInterval(timer) }
  }, [])
  useEffect(() => { console.log('useEffect update', seconds) }, [seconds])
  return <p>Hook timer: {seconds}</p>
}
export default function Events() {
  const [text, setText] = useState('')
  const [message, setMessage] = useState('')
  const [show, setShow] = useState(true)
  const inputRef = useRef(null)
  const boxRef = useRef(null)
  return (
    <>
      <h2>Events, Refs and Lifecycle</h2>
      <form onSubmit={e => { e.preventDefault(); setMessage(`Submitted: ${text}`) }}>
        <input value={text} onChange={e => setText(e.target.value)} placeholder="Type here (onChange)" />
        <button type="submit">Submit</button>
      </form>
      <button onClick={() => setMessage('Button clicked')}>onClick</button>
      <p>{message}</p>
      <input ref={inputRef} placeholder="Ref input" />
      <button onClick={() => inputRef.current.focus()}>Focus</button>
      <button onClick={() => setMessage(`Ref value: ${inputRef.current.value}`)}>Read value</button>
      <div ref={boxRef} className="card">DOM box</div>
      <button onClick={() => { boxRef.current.style.background = 'lightyellow' }}>Highlight box</button>
      <div><button onClick={() => setShow(!show)}>{show ? 'Unmount' : 'Mount'} timers</button>{show && <><ClassTimer /><HookTimer /></>}</div>
    </>
  )
}
