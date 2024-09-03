import {Directive, EventEmitter, Input, OnInit, Output} from "@angular/core";
import {Product} from "../product-entities";

@Directive()
export abstract class ProductType<T extends Product> implements OnInit {
  data?: T;
  @Input() jsonRaw?: string;
  @Input() readOnly: boolean = false;
  @Output() dataChange = new EventEmitter<T>();

  ngOnInit() {
  }

  change() {
    console.log("Change called with data ", this.data, typeof this.data, this.data?.type);
    this.dataChange.emit(this.data);
  }
}
