// Variables, data types, arrays
const college: string = 'Wipro Lab'
let count: number = 3
const active: boolean = true
const marks: number[] = [78, 45, 91]
console.log(college, count, active, marks)

// Functions, loops, conditions
function result(score: number): string { return score >= 35 ? 'Pass' : 'Fail' }
for (const m of marks) console.log(m, result(m))

// Interface
interface Printable { display(): void }

// Class: properties, constructor, methods (implements interface)
class Student implements Printable {
  constructor(public id: number, public name: string, public score: number) {}
  display(): void { console.log(`${this.id} ${this.name} ${this.score} ${result(this.score)}`) }
}

// Inheritance
class GraduateStudent extends Student {
  constructor(id: number, name: string, score: number, public thesis: string) { super(id, name, score) }
  display(): void { super.display(); console.log(`Thesis: ${this.thesis}`) }
}

// Array of Student objects
const students: Student[] = [new Student(1, 'Asha', 85), new Student(2, 'Ravi', 30), new GraduateStudent(3, 'Divya', 91, 'AI')]
students.forEach(s => s.display())
