import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletRewardsAddComponent } from './pass-viewlet-rewards-add.component';

describe('PassViewletRewardsAddComponent', () => {
  let component: PassViewletRewardsAddComponent;
  let fixture: ComponentFixture<PassViewletRewardsAddComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletRewardsAddComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletRewardsAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
