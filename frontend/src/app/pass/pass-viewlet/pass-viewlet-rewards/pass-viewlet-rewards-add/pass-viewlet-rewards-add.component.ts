import {Component, Input} from '@angular/core';
import {PassReward} from "../../../pass-entities";
import {MatDialogModule} from "@angular/material/dialog";
import {MatFormField} from "@angular/material/form-field";

@Component({
  selector: 'app-pass-viewlet-rewards-add',
  standalone: true,
  imports: [
    MatDialogModule,
    MatFormField
  ],
  templateUrl: './pass-viewlet-rewards-add.component.html',
  styleUrl: './pass-viewlet-rewards-add.component.scss'
})
export class PassViewletRewardsAddComponent {
  @Input() reward!: PassReward;

}
