import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Country } from '../models/country.model';
import { State } from '../models/state.model';

export interface AddressPayload {
  customerName: string;
  addressLine: string;
  countryId: number;
  stateId: number;
}

export interface SaveAddressResponse {
  message: string;
  addressId: number;
}

@Injectable({ providedIn: 'root' })
export class CountryStateService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/v1';

  getCountries(): Observable<Country[]> {
    return this.http.get<Country[]>(`${this.apiUrl}/countries`);
  }

  getStates(countryId: number): Observable<State[]> {
    return this.http.get<State[]>(`${this.apiUrl}/countries/${countryId}/states`);
  }

  saveAddress(payload: AddressPayload): Observable<SaveAddressResponse> {
    return this.http.post<SaveAddressResponse>(
      `${this.apiUrl}/customer-addresses`, payload
    );
  }
}
