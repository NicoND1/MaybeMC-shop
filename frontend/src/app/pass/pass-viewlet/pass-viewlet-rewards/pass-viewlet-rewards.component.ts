import {AfterViewInit, Component, Input, OnChanges, SimpleChanges, ViewChild} from '@angular/core';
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
import {PassService} from "../../pass.service";
import {MatLabel} from "@angular/material/form-field";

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
    PassViewletRewardsLevelInputComponent,
    MatLabel
  ],
  templateUrl: './pass-viewlet-rewards.component.html',
  styleUrl: './pass-viewlet-rewards.component.scss'
})
export class PassViewletRewardsComponent extends PassDependent implements OnChanges, AfterViewInit {
  displayedColumns: string[] = ['id', 'level', 'product', 'actions'];
  rewards: PassReward[] = [];
  dataSource = new MatTableDataSource<PassReward>(this.rewards);
  @Input() readOnly: boolean = false;

  @ViewChild(MatPaginator) paginator: MatPaginator | undefined;

  constructor(private service: PassService) {
    super();
  }

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator!;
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

    let newReward = {levels: []} as PassReward;
    this.rewards = [...this.rewards, newReward];
    this.dataSource.data = this.rewards;
    if (this.pass) {
      this.pass.rewards = this.rewards;

      this.service.createReward(this.pass.id).pipe().subscribe(value => {
        newReward.id = value;
      });
    }
  }

  deleteReward(element: any) {
    this.rewards = this.rewards.filter(value => value !== element);
    this.dataSource.data = this.rewards;

    if (this.pass && element.id) {
      this.service.deleteReward(this.pass.id, element.id).pipe().subscribe();
    }
  }

  handleDataChange($event: ProductData, data?: PassReward) {
    if (data) {
      data.product = $event;
    }
  }
}
