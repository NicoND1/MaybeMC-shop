import {Component, inject, Input, OnInit} from '@angular/core';
import {PassViewletActionsComponent} from "./pass-viewlet-actions/pass-viewlet-actions.component";
import {MatFormField, MatFormFieldModule, MatLabel} from "@angular/material/form-field";
import {MatInput, MatInputModule} from "@angular/material/input";
import {FormsModule} from "@angular/forms";
import {PassViewletLevelsComponent} from "./pass-viewlet-levels/pass-viewlet-levels.component";
import {DatePipe} from "@angular/common";
import {PassViewletRewardsComponent} from "./pass-viewlet-rewards/pass-viewlet-rewards.component";
import {Pass} from "../pass-entities";
import {ActivatedRoute, Params} from "@angular/router";
import {PassService} from "../pass.service";
import {MatDatepickerModule, MatDateRangeInput} from "@angular/material/datepicker";
import {MatDialog, MatDialogModule} from "@angular/material/dialog";
import {
  PassImportViewletDialogComponent
} from "../pass-import-viewlet/pass-import-viewlet-dialog/pass-import-viewlet-dialog.component";
import {MatButton} from "@angular/material/button";

@Component({
  selector: 'app-pass-viewlet',
  standalone: true,
  imports: [
    PassViewletActionsComponent,
    MatFormField,
    MatInput,
    FormsModule,
    PassViewletLevelsComponent,
    DatePipe,
    MatLabel,
    PassViewletRewardsComponent,
    MatDateRangeInput,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatDialogModule,
    MatButton
  ],
  templateUrl: './pass-viewlet.component.html',
  styleUrl: './pass-viewlet.component.scss'
})
export class PassViewletComponent implements OnInit {
  @Input() pass?: Pass;
  startDate_ = new Date();
  endDate_ = new Date();
  dialog = inject(MatDialog);

  constructor(private route: ActivatedRoute, private service: PassService) {
  }

  ngOnInit() {
    this.updateDates();

    this.route.params.forEach((params: Params) => {
      if (params['id'] !== undefined) {
        const id = params['id'];
        this.service.find(id).pipe().subscribe(value => {
          value.startTime = new Date(value.startTime);
          value.endTime = new Date(value.endTime);

          this.pass = value;
          this.updateDates();
        });
      }
    });
  }

  private updateDates() {
    if (this.pass) {
      this.startDate = this.pass.startTime;
      this.endDate = this.pass.endTime;
    }
  }

  set name(value: string) {
    if (this.pass) {
      this.pass.name = value;
    }
  }

  get name(): string {
    return this.pass?.name ?? "";
  }

  set startDate(value: Date) {
    this.startDate_ = value;
    if (this.pass) {
      this.pass.startTime = value;
    }
  }

  get startDate() {
    return this.startDate_;
  }

  set endDate(value: Date) {
    this.endDate_ = value;
    if (this.pass) {
      this.pass.endTime = value;
    }
  }

  get endDate() {
    return this.endDate_;
  }

  openImport() {
    if (!this.pass) {
      return;
    }

    const dialogRef = this.dialog.open(PassImportViewletDialogComponent, {
      data: {pass: this.pass}
    });

    dialogRef.afterClosed().subscribe(value => {
      if (value) {
        this.pass = value;
      }
    });
  }
}
