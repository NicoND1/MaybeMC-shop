import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassImportViewletDialogComponent } from './pass-import-viewlet-dialog.component';

describe('PassImportViewletDialogComponent', () => {
  let component: PassImportViewletDialogComponent;
  let fixture: ComponentFixture<PassImportViewletDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassImportViewletDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassImportViewletDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
