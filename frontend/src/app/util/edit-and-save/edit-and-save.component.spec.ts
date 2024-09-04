import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditAndSaveComponent } from './edit-and-save.component';

describe('EditAndSaveComponent', () => {
  let component: EditAndSaveComponent;
  let fixture: ComponentFixture<EditAndSaveComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditAndSaveComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditAndSaveComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
