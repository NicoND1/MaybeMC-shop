import {Product} from "../../product-entities";

export class CosmeticProduct implements Product {
  type?: string = "cosmetic";
  cosmeticId?: string;

  constructor(init?: Partial<CosmeticProduct>) {
    Object.assign(this, init);
    this.type = init?.type || "cosmetic";
  }
}
