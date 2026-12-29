import { Routes } from '@angular/router';
import { Home, Student } from './pages/layout';
import { Binding, Directives } from './pages/basics';
import { Parent, LifecyclePage } from './pages/comm';
import { Students, StudentDetail, AddStudent } from './pages/api';
import { Dashboard } from './pages/dashboard';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'student', component: Student },
  { path: 'binding', component: Binding },
  { path: 'directives', component: Directives },
  { path: 'parent', component: Parent },
  { path: 'lifecycle', component: LifecyclePage },
  { path: 'students', component: Students },
  { path: 'students/:id', component: StudentDetail },
  { path: 'add-student', component: AddStudent },
  { path: 'dashboard', component: Dashboard }
];
