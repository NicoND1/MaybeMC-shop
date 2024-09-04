import {Component} from '@angular/core';
import {PassService} from "../pass.service";
import {Pass} from "../pass-entities";
import {MatTableModule} from "@angular/material/table";
import {FormsModule} from "@angular/forms";
import {MatLabel} from "@angular/material/form-field";
import {DatePipe} from "@angular/common";
import {MatButton, MatIconButton} from "@angular/material/button";
import {MatIcon} from "@angular/material/icon";
import {RouterLink} from "@angular/router";

@Component({
  selector: 'app-pass-list-viewlet',
  standalone: true,
  imports: [
    MatTableModule,
    FormsModule,
    MatLabel,
    DatePipe,
    MatIconButton,
    MatIcon,
    RouterLink,
    MatButton
  ],
  templateUrl: './pass-list-viewlet.component.html',
  styleUrl: './pass-list-viewlet.component.scss'
})
export class PassListViewletComponent {
  displayedColumns: string[] = ['id', 'name', 'startTime', 'endTime', 'actions'];
  allPasses: Pass[] = [];

  constructor(private service: PassService) {
    this.load();
  }

  load() {
    this.service.listAll().pipe().subscribe(value => {
      this.allPasses = value;
    });
  }

  deletePass(element: Pass) {

  }

  editPass(element: Pass) {

  }

  createPass() {
    this.service.create("Default").subscribe(value => {
      this.load();
    });
  }
}
