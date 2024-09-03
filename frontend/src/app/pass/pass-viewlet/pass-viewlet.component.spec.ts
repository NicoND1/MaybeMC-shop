import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletComponent } from './pass-viewlet.component';

describe('ViewletComponent', () => {
  let component: PassViewletComponent;
  let fixture: ComponentFixture<PassViewletComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
