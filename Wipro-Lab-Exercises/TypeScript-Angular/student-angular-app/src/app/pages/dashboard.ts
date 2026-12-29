import { AfterViewInit, Component, OnInit, TemplateRef, ViewChild, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { StudentApi, StudentModel } from '../student.service';

@Component({
  imports: [FormsModule, MatTableModule, MatPaginatorModule, MatSortModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule],
  template: `<h2>Student Management Dashboard</h2>
    <mat-form-field><mat-label>Filter</mat-label><input matInput (input)="filter($event)"></mat-form-field>
    <button mat-raised-button (click)="open(editor)">Add Student</button>
    <p>{{ error() }}</p>
    <table mat-table [dataSource]="data" matSort style="width:100%">
      @for (c of columns; track c) {
        <ng-container [matColumnDef]="c"><th mat-header-cell *matHeaderCellDef mat-sort-header>{{ c }}</th><td mat-cell *matCellDef="let s">{{ s[c] }}</td></ng-container> }
      <ng-container matColumnDef="actions"><th mat-header-cell *matHeaderCellDef>actions</th>
        <td mat-cell *matCellDef="let s"><button mat-button (click)="open(editor, s)">Edit</button><button mat-button (click)="remove(s)">Delete</button></td></ng-container>
      <tr mat-header-row *matHeaderRowDef="shown"></tr><tr mat-row *matRowDef="let row; columns: shown"></tr>
    </table>
    <mat-paginator [pageSize]="5" [pageSizeOptions]="[5, 10]"></mat-paginator>
    <ng-template #editor>
      <h2 mat-dialog-title>{{ model.studentId ? 'Edit' : 'Add' }} Student</h2>
      <mat-dialog-content>
        <mat-form-field><mat-label>Name</mat-label><input matInput [(ngModel)]="model.studentName"></mat-form-field>
        <mat-form-field><mat-label>Department</mat-label><input matInput [(ngModel)]="model.department"></mat-form-field>
        <mat-form-field><mat-label>Email</mat-label><input matInput [(ngModel)]="model.email"></mat-form-field>
        <mat-form-field><mat-label>Marks</mat-label><input matInput type="number" [(ngModel)]="model.marks"></mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions><button mat-button mat-dialog-close>Cancel</button><button mat-raised-button (click)="save()">Save</button></mat-dialog-actions>
    </ng-template>`
})
export class Dashboard implements OnInit, AfterViewInit {
  private api = inject(StudentApi);
  private dialog = inject(MatDialog);
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;
  columns = ['studentId', 'studentName', 'department', 'email', 'marks'];
  shown = [...this.columns, 'actions'];
  data = new MatTableDataSource<StudentModel>([]);
  model: StudentModel = this.blank();
  error = signal('');
  private blank(): StudentModel { return { studentName: '', department: '', email: '', marks: 0 }; }
  ngOnInit() { this.load(); }
  ngAfterViewInit() { this.data.paginator = this.paginator; this.data.sort = this.sort; }
  load() { this.api.list().subscribe({ next: d => this.data.data = d, error: () => this.error.set('Backend is not reachable') }); }
  filter(e: Event) { this.data.filter = (e.target as HTMLInputElement).value.trim().toLowerCase(); }
  open(tpl: TemplateRef<unknown>, s?: StudentModel) { this.model = s ? { ...s } : this.blank(); this.dialog.open(tpl); }
  save() {
    const call = this.model.studentId ? this.api.update(this.model.studentId, this.model) : this.api.add(this.model);
    call.subscribe({ next: () => { this.error.set(''); this.dialog.closeAll(); this.load(); }, error: e => { this.dialog.closeAll(); this.error.set('Save failed: ' + JSON.stringify(e.error?.message ?? e.statusText)); } });
  }
  remove(s: StudentModel) { this.api.remove(s.studentId!).subscribe({ next: () => this.load(), error: () => this.error.set('Delete failed') }); }
}
