import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProductTypeCurrencyComponent } from './product-type-currency.component';

describe('ProductTypeCurrencyComponent', () => {
  let component: ProductTypeCurrencyComponent;
  let fixture: ComponentFixture<ProductTypeCurrencyComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductTypeCurrencyComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ProductTypeCurrencyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
