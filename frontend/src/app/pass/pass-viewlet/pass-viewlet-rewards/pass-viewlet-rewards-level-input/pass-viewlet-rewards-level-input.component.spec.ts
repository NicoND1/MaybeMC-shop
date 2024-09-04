import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletRewardsLevelInputComponent } from './pass-viewlet-rewards-level-input.component';

describe('PassViewletRewardsLevelInputComponent', () => {
  let component: PassViewletRewardsLevelInputComponent;
  let fixture: ComponentFixture<PassViewletRewardsLevelInputComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletRewardsLevelInputComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletRewardsLevelInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
