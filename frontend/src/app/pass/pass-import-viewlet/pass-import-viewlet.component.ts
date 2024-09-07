import {Component, EventEmitter, Input, Output} from '@angular/core';
import {Pass, PassDependent} from "../pass-entities";
import {PassService} from "../pass.service";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatOption, MatSelect} from "@angular/material/select";
import {defaultContext, PassImportContext} from "./pass-import-viewlet-dialog/pass-import-entities";
import {JsonPipe} from "@angular/common";
import {PassViewletLevelsComponent} from "../pass-viewlet/pass-viewlet-levels/pass-viewlet-levels.component";
import {PassViewletRewardsComponent} from "../pass-viewlet/pass-viewlet-rewards/pass-viewlet-rewards.component";

@Component({
  selector: 'app-pass-import-viewlet',
  standalone: true,
  imports: [
    MatFormField,
    MatSelect,
    MatOption,
    MatLabel,
    JsonPipe,
    PassViewletLevelsComponent,
    PassViewletRewardsComponent
  ],
  templateUrl: './pass-import-viewlet.component.html',
  styleUrl: './pass-import-viewlet.component.scss'
})
export class PassImportViewletComponent extends PassDependent {
  @Input() context: PassImportContext = defaultContext();
  allPasses: Pass[] = [];
  selected_?: Pass;
  @Output() onSelect = new EventEmitter<Pass>();

  constructor(private service: PassService) {
    super();

    this.service.listAll().pipe().subscribe(value => {
      if (this.pass) {
        value = value.filter(v => v.id != this.pass?.id);
      }

      this.allPasses = value;
    });
  }

  set selected(value: Pass) {
    this.selected_ = value;
    this.onSelect.emit(value);
  }

  get selected(): Pass | undefined {
    return this.selected_;
  }

}
