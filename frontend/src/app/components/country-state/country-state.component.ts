import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, distinctUntilChanged, finalize, of, startWith, switchMap, tap } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CountryStateService } from '../../services/country-state.service';
import { Country } from '../../models/country.model';
import { State } from '../../models/state.model';

@Component({
  selector: 'app-country-state',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './country-state.component.html',
  styleUrl: './country-state.component.css'
})
export class CountryStateComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(CountryStateService);
  private readonly destroyRef = inject(DestroyRef);

  readonly countries = signal<Country[]>([]);
  readonly states = signal<State[]>([]);
  readonly loadingCountries = signal(false);
  readonly loadingStates = signal(false);
  readonly saving = signal(false);
  readonly errorMessage = signal('');
  readonly successMessage = signal('');
  readonly submitted = signal(false);

  readonly addressForm = this.fb.group({
    customerName: ['', [Validators.required, Validators.maxLength(100)]],
    addressLine: ['', [Validators.required, Validators.maxLength(250)]],
    countryId: [null as number | null, Validators.required],
    stateId: [{ value: null as number | null, disabled: true }, Validators.required]
  });

  ngOnInit(): void {
    this.loadCountries();

    const countryControl = this.addressForm.controls.countryId;
    const stateControl = this.addressForm.controls.stateId;

    countryControl.valueChanges.pipe(
      startWith(countryControl.value),
      distinctUntilChanged(),
      tap(() => {
        stateControl.reset(null, { emitEvent: false });
        stateControl.disable({ emitEvent: false });
        this.states.set([]);
        this.errorMessage.set('');
        this.successMessage.set('');
      }),
      switchMap(countryId => {
        if (countryId === null) {
          this.loadingStates.set(false);
          return of([] as State[]);
        }

        this.loadingStates.set(true);
        return this.service.getStates(countryId).pipe(
          catchError(() => {
            this.errorMessage.set('Unable to load states. Please try again.');
            return of([] as State[]);
          }),
          finalize(() => this.loadingStates.set(false))
        );
      }),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(states => {
      this.states.set(states);
      if (states.length > 0) {
        stateControl.enable({ emitEvent: false });
      }
    });
  }

  loadCountries(): void {
    this.loadingCountries.set(true);
    this.service.getCountries().pipe(
      catchError(() => {
        this.errorMessage.set('Unable to load countries. Please refresh or retry.');
        return of([] as Country[]);
      }),
      finalize(() => this.loadingCountries.set(false)),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(countries => this.countries.set(countries));
  }

  submitForm(): void {
    this.submitted.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    if (this.addressForm.invalid) {
      this.addressForm.markAllAsTouched();
      return;
    }

    const value = this.addressForm.getRawValue();
    if (value.countryId === null || value.stateId === null) return;

    this.saving.set(true);
    this.service.saveAddress({
      customerName: value.customerName ?? '',
      addressLine: value.addressLine ?? '',
      countryId: value.countryId,
      stateId: value.stateId
    }).pipe(
      finalize(() => this.saving.set(false)),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe({
      next: response => this.successMessage.set(
        `${response.message}. Address ID: ${response.addressId}`
      ),
      error: error => this.errorMessage.set(
        error.error?.message ?? 'Unable to save customer address.'
      )
    });
  }

  resetForm(): void {
    this.addressForm.reset();
    this.states.set([]);
    this.submitted.set(false);
    this.successMessage.set('');
    this.errorMessage.set('');
  }

  isInvalid(controlName: string): boolean {
    const control = this.addressForm.get(controlName);
    return !!control && control.invalid &&
      (control.touched || this.submitted());
  }
}
