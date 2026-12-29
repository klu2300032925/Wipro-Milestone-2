const http = require('http')
const fs = require('fs')
const path = require('path')
const { Readable } = require('stream')

const students = [{ id: 1, name: 'Asha', department: 'CSE' }, { id: 2, name: 'Ravi', department: 'ECE' }]

// Buffer, file system and stream basics
console.log('Buffer:', Buffer.from('Student'))
const file = path.join(__dirname, 'students.json')
fs.writeFileSync(file, JSON.stringify(students))
console.log('Read from file:', fs.readFileSync(file, 'utf8'))
Readable.from(['stream ', 'chunk\n']).pipe(process.stdout)

http.createServer((req, res) => {
  if (req.url === '/students') {
    res.writeHead(200, { 'Content-Type': 'application/json' })
    fs.createReadStream(file).pipe(res)
  } else {
    res.writeHead(200, { 'Content-Type': 'text/plain' })
    res.end('Node server is running. Try /students')
  }
}).listen(3000, () => console.log('http://localhost:3000/students'))
