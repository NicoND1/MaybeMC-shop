import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassViewletLevelsComponent } from './pass-viewlet-levels.component';

describe('PassViewletLevelsComponent', () => {
  let component: PassViewletLevelsComponent;
  let fixture: ComponentFixture<PassViewletLevelsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassViewletLevelsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassViewletLevelsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
