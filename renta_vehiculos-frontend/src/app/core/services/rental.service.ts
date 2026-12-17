import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RentalStatus } from '../enums/model.enum';
import { CreateRentalRequest, RentalResponse, ReturnRentalRequest } from '../models/rental.model';
import { API_URL } from './api.config';

@Injectable({ 
    providedIn: 'root' 
})
export class RentalService {
  private http = inject(HttpClient);
  private url = `${API_URL}/rentals`;

  findAll(status?: RentalStatus | ''): Observable<RentalResponse[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http.get<RentalResponse[]>(this.url, { params });
  }

  create(request: CreateRentalRequest): Observable<RentalResponse> {
    return this.http.post<RentalResponse>(this.url, request);
  }

  registerReturn(id: number, request: ReturnRentalRequest): Observable<RentalResponse> {
    return this.http.patch<RentalResponse>(`${this.url}/${id}/return`, request);
  }
}