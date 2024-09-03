import {Component, EventEmitter, Input, Output} from '@angular/core';
import {Product, ProductData, ProductTypes} from "./product-entities";
import {ProductTypeCurrencyComponent} from "./product-types/product-type-currency/product-type-currency.component";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {ProductTypeCosmeticComponent} from "./product-types/product-type-cosmetic/product-type-cosmetic.component";
import {MatOption, MatSelect} from "@angular/material/select";

@Component({
  selector: 'app-product',
  standalone: true,
  imports: [
    ProductTypeCurrencyComponent,
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule,
    FormsModule,
    ProductTypeCosmeticComponent,
    MatSelect,
    MatOption
  ],
  templateUrl: './product.component.html',
  styleUrl: './product.component.scss'
})
export class ProductComponent {
  protected readonly ProductTypes = ProductTypes;

  private type_: string = this.types()[0];
  @Input() data?: ProductData;
  @Input() readOnly: boolean = false;
  @Output() dataChange = new EventEmitter<ProductData>();

  set type(value: string) {
    this.type_ = value;
    if (this.data) {
      this.data.type = value;
      console.log("Set type to ", value);
    }
  }

  get type() {
    return this.type_;
  }

  types(): ProductTypes[] {
    return Object.values(ProductTypes);
  }

  handleDataChange(data?: Product) {
    if (data) {
      console.log("Product data changed: ", data);
      this.data = {
        type: data.type!,
        jsonRaw: JSON.stringify(data)
      };
      console.log("New data: ", this.data);
      this.dataChange.emit(this.data);
    }
  }
}
