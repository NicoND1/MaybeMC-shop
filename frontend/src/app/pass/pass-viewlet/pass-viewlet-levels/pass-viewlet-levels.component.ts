import {Component, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {
  MatCell,
  MatCellDef,
  MatColumnDef,
  MatHeaderCell,
  MatHeaderCellDef,
  MatTableModule
} from "@angular/material/table";
import {PassDependent, PassLevel} from "../../pass-entities";
import {MatPaginator} from "@angular/material/paginator";
import {JsonPipe} from "@angular/common";
import {MatFabButton, MatIconButton} from "@angular/material/button";
import {MatIcon} from "@angular/material/icon";
import {FormsModule} from "@angular/forms";
import {PassService} from "../../pass.service";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";

@Component({
  selector: 'app-pass-viewlet-levels',
  standalone: true,
  imports: [
    MatTableModule,
    MatColumnDef,
    MatHeaderCell,
    MatCell,
    MatCellDef,
    MatHeaderCellDef,
    MatPaginator,
    JsonPipe,
    MatFabButton,
    MatIcon,
    FormsModule,
    MatIconButton,
    MatFormField,
    MatInput,
    MatLabel
  ],
  templateUrl: './pass-viewlet-levels.component.html',
  styleUrl: './pass-viewlet-levels.component.scss'
})
export class PassViewletLevelsComponent extends PassDependent implements OnInit, OnChanges {
  displayedColumns: string[] = ['id', 'level', 'experience', 'actions'];
  levels: PassLevel[] = [];

  constructor(private service: PassService) {
    super();
  }

  ngOnInit() {
  }

  ngOnChanges(changes: SimpleChanges) {
    if (this.pass) {
      this.levels = this.pass.levels;
    }
  }

  addLevel() {
    if (!this.levels) {
      this.levels = [];
    }

    let freeLevel = this.nextFreeLevel();
    let newLevel = {id: undefined, level: freeLevel[0], experience: freeLevel[1]} as PassLevel;
    this.levels = [...this.levels, newLevel];
    if (this.pass) {
      this.pass.levels = this.levels;

      this.service.createLevel(this.pass.id, newLevel.level, newLevel.experience).pipe().subscribe(value => {
        newLevel.id = value;
      });
    }
  }

  private nextFreeLevel() {
    let l = 1;
    let e = 0;
    for (let level of this.levels) {
      if (level.level == l) {
        l++;
        e = level.experience;
      }
    }
    return [l, e];
  }

  deleteLevel(element: PassLevel) {
    this.levels = this.levels.filter(value => value !== element);

    if (this.pass && element.id) {
      this.service.deleteLevel(this.pass.id, element.id).pipe().subscribe();
    }
  }
}
