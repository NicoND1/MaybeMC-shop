import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletMiniComponent } from './pass-viewlet-mini.component';

describe('ViewletMiniComponent', () => {
  let component: PassViewletMiniComponent;
  let fixture: ComponentFixture<PassViewletMiniComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletMiniComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletMiniComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
