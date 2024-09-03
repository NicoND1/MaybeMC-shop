import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {MatToolbar, MatToolbarRow} from "@angular/material/toolbar";
import {NgOptimizedImage} from "@angular/common";
import {PassViewletComponent} from "./pass/pass-viewlet/pass-viewlet.component";
import {Pass} from "./pass/pass-entities";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, MatToolbarRow, MatToolbar, NgOptimizedImage, PassViewletComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  title = 'frontend';
  dummyPass = {
    id: 69,
    name: "Test",
    startTime: new Date(),
    endTime: new Date(),
    levels: [
      {
        id: 1,
        level: 1,
        experience: 10
      },
      {
        id: 2,
        level: 2,
        experience: 20
      },
      {
        id: 3,
        level: 3,
        experience: 30
      }
    ],
    rewards: [
      {
        id: 1,
        product: {
          type: "currency",
          jsonRaw: "{\"type\":\"currency\",\"key\":\"coins\",\"amount\":100}",
        },
        levels: [1, 2]
      }
    ]
  } as Pass;
}
