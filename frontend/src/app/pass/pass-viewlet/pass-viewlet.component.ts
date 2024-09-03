import {Component} from '@angular/core';
import {PassDependent} from "../pass-entities";
import {PassViewletActionsComponent} from "./pass-viewlet-actions/pass-viewlet-actions.component";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {FormsModule} from "@angular/forms";
import {PassViewletLevelsComponent} from "./pass-viewlet-levels/pass-viewlet-levels.component";
import {DatePipe} from "@angular/common";
import {PassViewletRewardsComponent} from "./pass-viewlet-rewards/pass-viewlet-rewards.component";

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
    PassViewletRewardsComponent
  ],
  templateUrl: './pass-viewlet.component.html',
  styleUrl: './pass-viewlet.component.scss'
})
export class PassViewletComponent extends PassDependent {

}
