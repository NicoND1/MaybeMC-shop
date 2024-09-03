export interface ProductData {
  type: string;
  jsonRaw: string;
}

export enum ProductTypes {
  CURRENCY = "currency",
  COSMETIC = "cosmetic",
}

export interface Product {
  type?: string;
}
