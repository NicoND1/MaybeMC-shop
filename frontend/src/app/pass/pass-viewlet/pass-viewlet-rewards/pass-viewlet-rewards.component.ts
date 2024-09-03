import {Component, inject, OnInit} from '@angular/core';
import {PassDependent, PassReward} from "../../pass-entities";
import {MatIcon} from "@angular/material/icon";
import {MatFabButton, MatIconButton} from "@angular/material/button";
import {MatTableModule} from "@angular/material/table";
import {FormsModule} from "@angular/forms";
import {ProductComponent} from "../../../product/product.component";
import {MatDialog} from "@angular/material/dialog";
import {JsonPipe} from "@angular/common";
import {ProductData} from "../../../product/product-entities";

@Component({
  selector: 'app-pass-viewlet-rewards',
  standalone: true,
  imports: [
    MatTableModule,
    MatIcon,
    MatFabButton,
    FormsModule,
    ProductComponent,
    MatIconButton,
    JsonPipe
  ],
  templateUrl: './pass-viewlet-rewards.component.html',
  styleUrl: './pass-viewlet-rewards.component.scss'
})
export class PassViewletRewardsComponent extends PassDependent implements OnInit {
  displayedColumns: string[] = ['id', 'level', 'product', 'actions'];
  rewards: PassReward[] = [];
  dialog = inject(MatDialog);
  readOnly: boolean = false;

  ngOnInit() {
    this.rewards = this.pass!.rewards;
  }

  addReward() {
    if (!this.rewards) {
      this.rewards = [];
    }

    this.rewards = [...this.rewards, {levels: []}]
    this.pass!.rewards = this.rewards;
  }

  editReward(element: any) {

  }

  deleteReward(element: any) {

  }

  handleDataChange($event: ProductData, data?: PassReward) {
    console.log($event, data);
    if (data) {
      data.product = $event;
    }
  }

  save() {
    console.log("Should save?");
  }
}
