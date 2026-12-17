import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ActiveRentalsReportResponse, RentalsReportResponse, VehicleAvailabilityReportResponse } from '../models/report.model';
import { API_URL } from './api.config';

@Injectable({ 
    providedIn: 'root' 
})
export class ReportService {
  private http = inject(HttpClient);
  private url = `${API_URL}/reports`;

  getRentalsReport(from?: string, to?: string): Observable<RentalsReportResponse> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<RentalsReportResponse>(`${this.url}/rentals`, { params });
  }

  getActiveRentalsReport(): Observable<ActiveRentalsReportResponse> {
    return this.http.get<ActiveRentalsReportResponse>(`${this.url}/active-rentals`);
  }

  getVehicleAvailabilityReport(): Observable<VehicleAvailabilityReportResponse> {
    return this.http.get<VehicleAvailabilityReportResponse>(`${this.url}/vehicle-availability`);
  }
}