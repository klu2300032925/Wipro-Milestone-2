import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe, NgClass, NgFor, NgIf, NgStyle, NgSwitch, NgSwitchCase, NgSwitchDefault, UpperCasePipe } from '@angular/common';

@Component({
  imports: [FormsModule],
  template: `<h2>Data Binding - Student Profile</h2>
    <p>Interpolation: {{ name }}</p>
    <input [value]="name" [disabled]="locked"> (property binding)
    <p><button (click)="locked = !locked">Event binding: toggle lock</button></p>
    <input [(ngModel)]="name"> <p>Two-way binding: {{ name }}</p>
    <h3>Profile</h3><p>Name: {{ name }}<br>Department: CSE<br>Marks: 85</p>`
})
export class Binding { name = 'Asha'; locked = true; }

@Component({
  imports: [FormsModule, NgClass, NgStyle, NgIf, NgFor, NgSwitch, NgSwitchCase, NgSwitchDefault, UpperCasePipe, LowerCasePipe, DatePipe, CurrencyPipe, DecimalPipe],
  styles: `.high { font-weight: bold; color: green; }`,
  template: `<h2>Directives and Pipes</h2>
    <select [(ngModel)]="dept"><option>All</option><option>CSE</option><option>ECE</option></select>
    <ul>@for (s of filtered; track s.name) {
      <li [ngClass]="{ high: s.marks >= 80 }" [ngStyle]="{ 'font-size.px': 16 }">{{ s.name }} - {{ s.dept }}
        @if (s.marks >= 35) { (Pass) } @else { (Fail) }
        @switch (s.dept) { @case ('CSE') { Computer } @case ('ECE') { Electronics } @default { Other } }
      </li> }</ul>
    <h3>Traditional directives</h3>
    <p *ngIf="filtered.length > 0">*ngIf: students found</p>
    <p *ngFor="let s of filtered">*ngFor: {{ s.name }}</p>
    <div [ngSwitch]="dept"><span *ngSwitchCase="'CSE'">*ngSwitch: CSE selected</span><span *ngSwitchDefault>*ngSwitch: other</span></div>
    <h3>Pipes</h3>
    <p>{{ 'Asha' | uppercase }} | {{ 'Asha' | lowercase }} | {{ today | date:'dd-MM-yyyy' }} | {{ 45000 | currency:'INR' }} | {{ 85.4567 | number:'1.2-2' }}</p>`
})
export class Directives {
  dept = 'All'; today = new Date();
  students = [{ name: 'Asha', dept: 'CSE', marks: 85 }, { name: 'Ravi', dept: 'ECE', marks: 30 }, { name: 'Divya', dept: 'CSE', marks: 91 }];
  get filtered() { return this.students.filter(s => this.dept === 'All' || s.dept === this.dept); }
}
