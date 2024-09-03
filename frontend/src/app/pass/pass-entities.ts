import {ProductData} from "../product/product-entities";
import {Directive, Input} from "@angular/core";

export interface Pass {
  id?: number;
  name: string;
  startTime: Date;
  endTime: Date;
  levels: PassLevel[];
  rewards: PassReward[];
}

export interface PassLevel {
  id?: number;
  level: number;
  experience: number;
}

export interface PassReward {
  id?: number;
  product?: ProductData;
  levels: number[];
}

@Directive()
export abstract class PassDependent {
  @Input() pass: Pass | undefined;

  isNew(): boolean {
    return this.pass?.id !== undefined;
  }
}
