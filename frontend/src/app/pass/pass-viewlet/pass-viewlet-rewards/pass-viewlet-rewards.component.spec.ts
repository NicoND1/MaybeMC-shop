import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletRewardsComponent } from './pass-viewlet-rewards.component';

describe('PassViewletRewardsComponent', () => {
  let component: PassViewletRewardsComponent;
  let fixture: ComponentFixture<PassViewletRewardsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletRewardsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletRewardsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
