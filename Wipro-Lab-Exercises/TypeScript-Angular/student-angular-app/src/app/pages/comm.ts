import { AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit, Component, DoCheck, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, inject } from '@angular/core';
import { StudentModel, StudentService } from '../student.service';

@Component({
  selector: 'app-student-card',
  template: `<div style="border:1px solid #999;border-radius:8px;padding:8px;margin:6px;display:inline-block">
    {{ student.studentName }} ({{ student.department }}) <button (click)="picked.emit(student)">Select</button></div>`
})
export class StudentCard {
  @Input({ required: true }) student!: StudentModel;
  @Output() picked = new EventEmitter<StudentModel>();
}

@Component({
  selector: 'app-child',
  imports: [StudentCard],
  template: `<app-student-card [student]="student" (picked)="selected.emit($event)" />`
})
export class Child {
  @Input({ required: true }) student!: StudentModel;
  @Output() selected = new EventEmitter<StudentModel>();
}

@Component({
  imports: [Child],
  template: `<h2>Parent and Child</h2>
    @for (s of students; track s.studentId) { <app-child [student]="s" (selected)="chosen = $event" /> }
    @if (chosen) { <p>Selected in parent: {{ chosen.studentName }}, marks {{ chosen.marks }}</p> }`
})
export class Parent {
  students = inject(StudentService).getStudents();
  chosen?: StudentModel;
}

@Component({ selector: 'app-life', template: `<p>Lifecycle child, value = {{ value }}</p><ng-content />` })
export class Life implements OnChanges, OnInit, DoCheck, AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() value = 0;
  students: StudentModel[] = [];
  private service = inject(StudentService);
  private timer?: ReturnType<typeof setInterval>;
  ngOnChanges(c: SimpleChanges) { console.log('ngOnChanges', c['value']?.currentValue); }
  ngOnInit() { this.students = this.service.getStudents(); console.log('ngOnInit loaded', this.students.length); this.timer = setInterval(() => console.log('timer running'), 5000); }
  ngDoCheck() { console.log('ngDoCheck'); }
  ngAfterContentInit() { console.log('ngAfterContentInit'); }
  ngAfterContentChecked() { console.log('ngAfterContentChecked'); }
  ngAfterViewInit() { console.log('ngAfterViewInit'); }
  ngAfterViewChecked() { console.log('ngAfterViewChecked'); }
  ngOnDestroy() { clearInterval(this.timer); console.log('ngOnDestroy cleanup'); }
}

@Component({
  imports: [Life],
  template: `<h2>Lifecycle (open console with F12)</h2>
    <button (click)="n = n + 1">Change input</button> <button (click)="show = !show">Create / destroy</button>
    @if (show) { <app-life [value]="n"><span>projected content</span></app-life> }`
})
export class LifecyclePage { n = 0; show = true; }
