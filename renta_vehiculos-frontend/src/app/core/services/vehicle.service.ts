import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { VehicleStatus } from '../enums/model.enum';
import { CategoryResponse } from '../models/category.model';
import { VehicleRequest, VehicleResponse } from '../models/vehicle.model';
import { API_URL } from './api.config';

@Injectable({ 
    providedIn: 'root' 
})
export class VehicleService {
  private http = inject(HttpClient);
  private url = `${API_URL}/vehicles`;

  getCategories(): Observable<CategoryResponse[]> {
    return this.http.get<CategoryResponse[]>(`${API_URL}/categories`);
  }

  findAll(categoryId?: number | null, status?: VehicleStatus | ''): Observable<VehicleResponse[]> {
    let params = new HttpParams();
    if (categoryId) params = params.set('categoryId', categoryId);
    if (status) params = params.set('status', status);
    return this.http.get<VehicleResponse[]>(this.url, { params });
  }

  findAvailable(categoryId?: number | null): Observable<VehicleResponse[]> {
    let params = new HttpParams();
    if (categoryId) params = params.set('categoryId', categoryId);
    return this.http.get<VehicleResponse[]>(`${this.url}/available`, { params });
  }

  create(request: VehicleRequest): Observable<VehicleResponse> {
    return this.http.post<VehicleResponse>(this.url, request);
  }

  update(id: number, request: VehicleRequest): Observable<VehicleResponse> {
    return this.http.put<VehicleResponse>(`${this.url}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}