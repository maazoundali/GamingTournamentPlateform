import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-icon',
  standalone: true,
  template: `<span class="material-icons-round"
                   [class]="extraClass"
                   [style.font-size]="size"
                   aria-hidden="true">{{ name }}</span>`,
  styles: [`:host { display: inline-flex; align-items: center; line-height: 1; }`]
})
export class IconComponent {
  @Input() name = '';
  @Input() size = '20px';
  @Input() extraClass = '';
}
