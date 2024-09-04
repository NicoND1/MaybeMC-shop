import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassListViewletComponent } from './pass-list-viewlet.component';

describe('PassListViewletComponent', () => {
  let component: PassListViewletComponent;
  let fixture: ComponentFixture<PassListViewletComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassListViewletComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassListViewletComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
