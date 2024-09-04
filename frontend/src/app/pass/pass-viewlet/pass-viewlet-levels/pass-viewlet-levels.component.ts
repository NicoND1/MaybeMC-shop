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
    MatIconButton
  ],
  templateUrl: './pass-viewlet-levels.component.html',
  styleUrl: './pass-viewlet-levels.component.scss'
})
export class PassViewletLevelsComponent extends PassDependent implements OnInit, OnChanges {
  displayedColumns: string[] = ['id', 'level', 'experience', 'actions'];
  levels: PassLevel[] = [];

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
    this.levels = [...this.levels, {id: undefined, level: freeLevel[0], experience: freeLevel[1]}];
    if (this.pass) {
      this.pass.levels = this.levels;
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
  }
}
