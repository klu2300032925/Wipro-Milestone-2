import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface StudentModel { studentId?: number; studentName: string; department: string; email: string; marks: number; }

// In-memory data (Services and Dependency Injection)
@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: StudentModel[] = [
    { studentId: 1, studentName: 'Asha', department: 'CSE', email: 'asha@example.com', marks: 85 },
    { studentId: 2, studentName: 'Ravi', department: 'ECE', email: 'ravi@example.com', marks: 72 },
    { studentId: 3, studentName: 'Divya', department: 'CSE', email: 'divya@example.com', marks: 91 }
  ];
  getStudents() { return [...this.students]; }
  getStudentById(id: number) { return this.students.find(s => s.studentId === id); }
  addStudent(s: StudentModel) { this.students.push({ ...s, studentId: Math.max(0, ...this.students.map(x => x.studentId!)) + 1 }); }
  updateStudent(s: StudentModel) { this.students = this.students.map(x => x.studentId === s.studentId ? s : x); }
  deleteStudent(id: number) { this.students = this.students.filter(x => x.studentId !== id); }
}

// Spring Boot REST API (HttpClient)
@Injectable({ providedIn: 'root' })
export class StudentApi {
  private http = inject(HttpClient);
  private url = '/api/students';
  list() { return this.http.get<StudentModel[]>(this.url); }
  get(id: number) { return this.http.get<StudentModel>(`${this.url}/${id}`); }
  add(s: StudentModel) { return this.http.post<StudentModel>(this.url, s); }
  update(id: number, s: StudentModel) { return this.http.put<StudentModel>(`${this.url}/${id}`, s); }
  remove(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }
}
