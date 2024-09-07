import {Component, inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from "@angular/material/dialog";
import {Pass} from "../../pass-entities";
import {PassImportViewletComponent} from "../pass-import-viewlet.component";
import {MatFormField} from "@angular/material/form-field";
import {MatButton} from "@angular/material/button";
import {PassService} from "../../pass.service";
import {defaultContext, PassImportContext} from "./pass-import-entities";

export interface DialogData {
  pass: Pass;
}

@Component({
  selector: 'app-pass-import-viewlet-dialog',
  standalone: true,
  imports: [
    MatDialogModule,
    MatFormField,
    PassImportViewletComponent,
    MatButton
  ],
  templateUrl: './pass-import-viewlet-dialog.component.html',
  styleUrl: './pass-import-viewlet-dialog.component.scss'
})
export class PassImportViewletDialogComponent {
  readonly dialogRef = inject(MatDialogRef<PassImportViewletComponent>);
  readonly data = inject<DialogData>(MAT_DIALOG_DATA);
  importing: boolean = false;
  context: PassImportContext = defaultContext();

  constructor(private service: PassService) {
  }

  import() {
    this.importing = true;

    if (this.context.targetPassId) {
      this.service.import(this.data.pass.id, this.context).pipe().subscribe(value => {
        this.dialogRef.close(value);
      });
    } else {
      this.dialogRef.close(null);
    }
  }

  onSelect(pass: Pass) {
    if (pass) {
      this.context.targetPassId = pass.id;
    }
  }
}
