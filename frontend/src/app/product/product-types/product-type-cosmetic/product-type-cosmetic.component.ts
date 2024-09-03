import {Component} from '@angular/core';
import {ProductType} from "../product-type";
import {CosmeticProduct} from "./cosmetic-product";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'app-product-type-cosmetic',
  standalone: true,
  imports: [
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule,
    FormsModule
  ],
  templateUrl: './product-type-cosmetic.component.html',
  styleUrl: './product-type-cosmetic.component.scss'
})
export class ProductTypeCosmeticComponent extends ProductType<CosmeticProduct> {
  override ngOnInit() {
    if (this.jsonRaw) {
      let rawObject = JSON.parse(this.jsonRaw);
      if (!rawObject.type || rawObject.type === 'cosmetic') {
        this.data = new CosmeticProduct(rawObject);
      } else {
        this.data = {type: 'cosmetic'} as CosmeticProduct
      }
    } else {
      this.data = {type: 'cosmetic'} as CosmeticProduct;
    }
  }
}
