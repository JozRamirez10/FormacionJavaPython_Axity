import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ClientRequest, ClientResponse } from '../models/client.model';
import { API_URL } from './api.config';

@Injectable({ 
    providedIn: 'root' 
})
export class ClientService {
  private http = inject(HttpClient);
  private url = `${API_URL}/clients`;

  findAll(search?: string): Observable<ClientResponse[]> {
    let params = new HttpParams();
    if (search?.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<ClientResponse[]>(this.url, { params });
  }

  create(request: ClientRequest): Observable<ClientResponse> {
    return this.http.post<ClientResponse>(this.url, request);
  }

  update(id: number, request: ClientRequest): Observable<ClientResponse> {
    return this.http.put<ClientResponse>(`${this.url}/${id}`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}