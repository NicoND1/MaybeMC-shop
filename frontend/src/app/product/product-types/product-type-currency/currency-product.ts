import {Product} from "../../product-entities";

export class CurrencyProduct implements Product {
  type?: string = "currency";
  key?: string;
  amount?: number;

  constructor(init?: Partial<CurrencyProduct>) {
    Object.assign(this, init);
    this.type = init?.type || "currency";
  }
}
