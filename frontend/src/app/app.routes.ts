import {Routes} from '@angular/router';
import {PassListViewletComponent} from "./pass/pass-list-viewlet/pass-list-viewlet.component";
import {PassViewletComponent} from "./pass/pass-viewlet/pass-viewlet.component";

export const routes: Routes = [
  {path: 'all', component: PassListViewletComponent},
  {path: '', redirectTo: '/all', pathMatch: 'full'},
  {path: 'view/:id', component: PassViewletComponent}
];
