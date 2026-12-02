import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { LeaveRequest, LeaveStatus, LeaveStatusUpdate } from '../models/leave-request.model';
import { API_BASE_URL } from './api-base';

@Injectable({ providedIn: 'root' })
export class LeaveRequestService {
  private readonly baseUrl = `${API_BASE_URL}/leave-requests`;

  constructor(private http: HttpClient) {}

  getAll(employeeId?: number, status?: LeaveStatus): Observable<LeaveRequest[]> {
    let params = new HttpParams();
    if (employeeId) {
      params = params.set('employeeId', employeeId);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<LeaveRequest[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<LeaveRequest> {
    return this.http.get<LeaveRequest>(`${this.baseUrl}/${id}`);
  }

  create(request: LeaveRequest): Observable<LeaveRequest> {
    return this.http.post<LeaveRequest>(this.baseUrl, request);
  }

  update(id: number, request: LeaveRequest): Observable<LeaveRequest> {
    return this.http.put<LeaveRequest>(`${this.baseUrl}/${id}`, request);
  }

  updateStatus(id: number, update: LeaveStatusUpdate): Observable<LeaveRequest> {
    return this.http.patch<LeaveRequest>(`${this.baseUrl}/${id}/status`, update);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
