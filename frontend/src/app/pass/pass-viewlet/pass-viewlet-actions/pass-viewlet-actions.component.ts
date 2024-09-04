import {Component} from '@angular/core';
import {PassDependent} from "../../pass-entities";
import {MatButton, MatFabButton} from "@angular/material/button";
import {MatIcon} from "@angular/material/icon";
import {RouterLink} from "@angular/router";
import {PassService} from "../../pass.service";

@Component({
  selector: 'app-pass-viewlet-actions',
  standalone: true,
  imports: [
    MatButton,
    MatFabButton,
    MatIcon,
    RouterLink
  ],
  templateUrl: './pass-viewlet-actions.component.html',
  styleUrl: './pass-viewlet-actions.component.scss'
})
export class PassViewletActionsComponent extends PassDependent {
  constructor(private service: PassService) {
    super();
  }

  save() {
    console.log("!!");
    if (this.pass) {
      this.service.update(this.pass).pipe().subscribe(value => {
        console.log("Finish update: ", value);
      });
    } else {
      console.log("????");
    }
  }
}
