import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PassImportViewletComponent } from './pass-import-viewlet.component';

describe('PassImportViewletComponent', () => {
  let component: PassImportViewletComponent;
  let fixture: ComponentFixture<PassImportViewletComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PassImportViewletComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PassImportViewletComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
