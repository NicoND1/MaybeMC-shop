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
    this.dataChange.emit(this.data);
  }
}
