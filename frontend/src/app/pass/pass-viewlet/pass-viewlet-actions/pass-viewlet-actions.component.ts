import {Component} from '@angular/core';
import {PassDependent} from "../../pass-entities";
import {MatButton, MatFabButton} from "@angular/material/button";
import {MatIcon} from "@angular/material/icon";

@Component({
  selector: 'app-pass-viewlet-actions',
  standalone: true,
  imports: [
    MatButton,
    MatFabButton,
    MatIcon
  ],
  templateUrl: './pass-viewlet-actions.component.html',
  styleUrl: './pass-viewlet-actions.component.scss'
})
export class PassViewletActionsComponent extends PassDependent {
}
