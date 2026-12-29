import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import { Header, Footer } from './pages/layout';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatSidenavModule, MatButtonModule, Header, Footer],
  template: `
    <mat-toolbar><button mat-button (click)="nav.toggle()">Menu</button><app-header /></mat-toolbar>
    <mat-sidenav-container style="min-height:75vh">
      <mat-sidenav #nav mode="side" opened style="width:180px">
        @for (l of links; track l) { <a mat-button [routerLink]="'/' + l" style="display:block">{{ l }}</a> }
      </mat-sidenav>
      <mat-sidenav-content style="padding:16px"><router-outlet /></mat-sidenav-content>
    </mat-sidenav-container>
    <app-footer />`
})
export class App {
  links = ['home', 'student', 'binding', 'directives', 'parent', 'lifecycle', 'students', 'add-student', 'dashboard'];
}
