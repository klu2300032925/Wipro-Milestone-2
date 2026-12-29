import { Component, inject } from '@angular/core';
import { StudentService } from '../student.service';

@Component({ selector: 'app-header', template: `<span>Student Management System</span>` })
export class Header {}

@Component({ selector: 'app-footer', template: `<footer style="padding:8px">Wipro Lab Practice</footer>` })
export class Footer {}

@Component({ template: `<h2>Home</h2><p>Welcome to the Angular Student application.</p>` })
export class Home {}

@Component({
  selector: 'app-student',
  template: `<h2>Students (from StudentService)</h2>
    <ul>@for (s of list; track s.studentId) { <li>{{ s.studentName }} - {{ s.department }} <button (click)="remove(s.studentId!)">Delete</button></li> }</ul>
    <button (click)="add()">Add sample</button> <button (click)="update()">Update first</button>
    <p>Student by id 2: {{ second }}</p>`
})
export class Student {
  private service = inject(StudentService);
  list = this.service.getStudents();
  get second() { return this.service.getStudentById(2)?.studentName ?? 'not found'; }
  add() { this.service.addStudent({ studentName: 'Kiran', department: 'IT', email: 'kiran@example.com', marks: 66 }); this.list = this.service.getStudents(); }
  update() { const f = this.list[0]; if (f) this.service.updateStudent({ ...f, marks: f.marks + 1, studentName: f.studentName + '*' }); this.list = this.service.getStudents(); }
  remove(id: number) { this.service.deleteStudent(id); this.list = this.service.getStudents(); }
}
