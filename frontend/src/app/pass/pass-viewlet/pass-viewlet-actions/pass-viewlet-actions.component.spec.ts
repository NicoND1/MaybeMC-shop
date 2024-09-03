import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletActionsComponent } from './pass-viewlet-actions.component';

describe('PassViewletActionsComponent', () => {
  let component: PassViewletActionsComponent;
  let fixture: ComponentFixture<PassViewletActionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletActionsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletActionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
