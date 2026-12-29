import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, NgForm, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { StudentApi, StudentModel } from '../student.service';

@Component({
  imports: [RouterLink],
  template: `<h2>Students from MySQL</h2>
    @if (loading()) { <p>Loading...</p> }
    @if (error()) { <p style="color:#c00">{{ error() }}</p> }
    <ul>@for (s of students(); track s.studentId) { <li><a [routerLink]="['/students', s.studentId]">{{ s.studentName }}</a> - {{ s.department }} - {{ s.marks }}</li> }</ul>`
})
export class Students implements OnInit {
  private api = inject(StudentApi);
  students = signal<StudentModel[]>([]); loading = signal(true); error = signal('');
  ngOnInit() {
    this.api.list().subscribe({
      next: d => { this.students.set(d); this.loading.set(false); },
      error: () => { this.error.set('Could not load students. Is the backend running?'); this.loading.set(false); }
    });
  }
}

@Component({
  imports: [RouterLink],
  template: `<h2>Student Detail</h2>
    @if (student(); as s) { <p>{{ s.studentId }} - {{ s.studentName }} - {{ s.department }} - {{ s.email }} - {{ s.marks }}</p> }
    @if (error()) { <p>{{ error() }}</p> }
    <a routerLink="/students">Back</a>`
})
export class StudentDetail implements OnInit {
  @Input() id = '';
  private api = inject(StudentApi);
  student = signal<StudentModel | undefined>(undefined); error = signal('');
  ngOnInit() { this.api.get(Number(this.id)).subscribe({ next: s => this.student.set(s), error: () => this.error.set('Student not found') }); }
}

@Component({
  imports: [FormsModule, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `<h2>Template-Driven Form</h2>
    <form #f="ngForm" (ngSubmit)="submitTemplate(f)">
      <mat-form-field><mat-label>Name</mat-label><input matInput name="studentName" ngModel required minlength="3" #n="ngModel">
        @if (n.hasError('required')) { <mat-error>Name is required</mat-error> } @if (n.hasError('minlength')) { <mat-error>Minimum 3 characters</mat-error> }</mat-form-field>
      <mat-form-field><mat-label>Department</mat-label><input matInput name="department" ngModel required></mat-form-field>
      <mat-form-field><mat-label>Email</mat-label><input matInput name="email" ngModel required email #e="ngModel">
        @if (e.invalid) { <mat-error>Valid email is required</mat-error> }</mat-form-field>
      <mat-form-field><mat-label>Marks</mat-label><input matInput type="number" name="marks" ngModel required min="0" max="100" #m="ngModel">
        @if (m.invalid) { <mat-error>Marks must be 0 to 100</mat-error> }</mat-form-field>
      <button mat-raised-button type="submit" [disabled]="f.invalid">Submit</button>
    </form>
    <h2>Reactive Form</h2>
    <form [formGroup]="form" (ngSubmit)="submitReactive()">
      @for (field of fields; track field.key) {
        <mat-form-field><mat-label>{{ field.label }}</mat-label><input matInput [type]="field.type" [formControlName]="field.key">
          <mat-error>{{ field.message }}</mat-error></mat-form-field> }
      <button mat-raised-button type="submit">Submit</button>
    </form>
    <p>{{ message() }}</p>`
})
export class AddStudent {
  private api = inject(StudentApi);
  message = signal('');
  form = inject(FormBuilder).group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    department: ['', [Validators.required, Validators.pattern(/^[A-Z]{2,5}$/)]],
    email: ['', [Validators.required, Validators.email]],
    marks: [null as number | null, [Validators.required, Validators.min(0), Validators.max(100)]]
  });
  fields = [
    { key: 'studentName', label: 'Name', type: 'text', message: 'Required, minimum 3 characters' },
    { key: 'department', label: 'Department', type: 'text', message: '2 to 5 capital letters' },
    { key: 'email', label: 'Email', type: 'email', message: 'Valid email required' },
    { key: 'marks', label: 'Marks', type: 'number', message: '0 to 100 required' }
  ];
  private send(s: StudentModel) {
    this.api.add(s).subscribe({ next: r => this.message.set('Saved with id ' + r.studentId), error: e => this.message.set('Error: ' + JSON.stringify(e.error?.message ?? e.statusText)) });
  }
  submitTemplate(f: NgForm) { if (f.valid) this.send(f.value); }
  submitReactive() { this.form.markAllAsTouched(); if (this.form.valid) this.send(this.form.value as StudentModel); }
}
