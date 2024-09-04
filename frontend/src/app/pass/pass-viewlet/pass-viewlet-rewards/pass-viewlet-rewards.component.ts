import {AfterViewInit, Component, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {PassDependent, PassReward} from "../../pass-entities";
import {MatIcon} from "@angular/material/icon";
import {MatFabButton, MatIconButton} from "@angular/material/button";
import {MatTableDataSource, MatTableModule} from "@angular/material/table";
import {FormsModule} from "@angular/forms";
import {ProductComponent} from "../../../product/product.component";
import {JsonPipe} from "@angular/common";
import {ProductData} from "../../../product/product-entities";
import {EditAndSaveComponent} from "../../../util/edit-and-save/edit-and-save.component";
import {MatPaginator, MatPaginatorModule} from "@angular/material/paginator";
import {
  PassViewletRewardsLevelInputComponent
} from "./pass-viewlet-rewards-level-input/pass-viewlet-rewards-level-input.component";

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
    JsonPipe,
    EditAndSaveComponent,
    MatPaginatorModule,
    PassViewletRewardsLevelInputComponent
  ],
  templateUrl: './pass-viewlet-rewards.component.html',
  styleUrl: './pass-viewlet-rewards.component.scss'
})
export class PassViewletRewardsComponent extends PassDependent implements OnInit, OnChanges, AfterViewInit {
  displayedColumns: string[] = ['id', 'level', 'product', 'actions'];
  rewards: PassReward[] = [];
  dataSource = new MatTableDataSource<PassReward>(this.rewards);
  readOnly: boolean = false;

  @ViewChild(MatPaginator) paginator: MatPaginator | undefined;

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator!;
  }

  ngOnInit() {
  }

  ngOnChanges(changes: SimpleChanges) {
    if (this.pass) {
      this.rewards = this.pass.rewards;
      this.dataSource.data = this.rewards;
    }
  }

  addReward() {
    if (!this.rewards) {
      this.rewards = [];
      this.dataSource.data = this.rewards;
    }

    this.rewards = [...this.rewards, {levels: []}]
    if (this.pass) {
      this.pass.rewards = this.rewards;
      this.dataSource.data = this.rewards;
    }
  }

  deleteReward(element: any) {
    this.rewards = this.rewards.filter(value => value !== element);
    this.dataSource.data = this.rewards;
  }

  handleDataChange($event: ProductData, data?: PassReward) {
    if (data) {
      data.product = $event;
    }
  }
}
