import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatSlider} from "@angular/material/slider";
import {MatButton} from "@angular/material/button";
import {NgIf} from "@angular/common";
import {MatSlideToggle} from "@angular/material/slide-toggle";

@Component({
  selector: 'app-edit-and-save',
  standalone: true,
  imports: [
    MatSlider,
    MatButton,
    NgIf,
    MatSlideToggle
  ],
  templateUrl: './edit-and-save.component.html',
  styleUrl: './edit-and-save.component.scss'
})
export class EditAndSaveComponent {
  @Input() editMode: boolean = false;
  @Output() onToggle = new EventEmitter<boolean>();

  toggle() {
    this.editMode = !this.editMode;
    this.onToggle.emit(this.editMode);
  }
}
