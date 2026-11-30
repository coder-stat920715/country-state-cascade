import { Component } from '@angular/core';
import { CountryStateComponent } from './components/country-state/country-state.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CountryStateComponent],
  template: '<app-country-state />'
})
export class AppComponent {}
