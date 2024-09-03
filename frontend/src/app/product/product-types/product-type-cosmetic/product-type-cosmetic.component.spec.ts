import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProductTypeCosmeticComponent } from './product-type-cosmetic.component';

describe('ProductTypeCosmeticComponent', () => {
  let component: ProductTypeCosmeticComponent;
  let fixture: ComponentFixture<ProductTypeCosmeticComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProductTypeCosmeticComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ProductTypeCosmeticComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
