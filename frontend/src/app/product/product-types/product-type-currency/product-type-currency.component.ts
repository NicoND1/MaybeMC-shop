import {Component} from '@angular/core';
import {ProductType} from "../product-type";
import {CurrencyProduct} from "./currency-product";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";

@Component({
  selector: 'app-product-type-currency',
  standalone: true,
  imports: [
    MatFormField,
    MatInput,
    MatLabel,
    ReactiveFormsModule,
    FormsModule
  ],
  templateUrl: './product-type-currency.component.html',
  styleUrl: './product-type-currency.component.scss'
})
export class ProductTypeCurrencyComponent extends ProductType<CurrencyProduct> {
  override ngOnInit() {
    if (this.jsonRaw) {
      let rawObject = JSON.parse(this.jsonRaw);
      if (!rawObject.type || rawObject.type == 'currency') {
        this.data = new CurrencyProduct(rawObject);
      } else {
        this.data = {type: 'currency'} as CurrencyProduct;
      }
    } else {
      this.data = {type: 'currency'} as CurrencyProduct;
    }
  }
}
