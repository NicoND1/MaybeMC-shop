import {Component, Input} from '@angular/core';
import {PassReward} from "../../../pass-entities";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";

@Component({
  selector: 'app-pass-viewlet-rewards-level-input',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    FormsModule,
    MatFormField,
    MatInput,
    MatLabel
  ],
  templateUrl: './pass-viewlet-rewards-level-input.component.html',
  styleUrl: './pass-viewlet-rewards-level-input.component.scss'
})
export class PassViewletRewardsLevelInputComponent {
  @Input() reward!: PassReward;

  get transformToString(): string {
    return this.reward.levels.join(',');
  }

  set transformToString(value: string) {
    this.reward.levels = value.split(',').map(Number);
  }

}
