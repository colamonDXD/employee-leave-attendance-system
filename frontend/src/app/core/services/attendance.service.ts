import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Attendance } from '../models/attendance.model';
import { API_BASE_URL } from './api-base';

@Injectable({ providedIn: 'root' })
export class AttendanceService {
  private readonly baseUrl = `${API_BASE_URL}/attendance`;

  constructor(private http: HttpClient) {}

  getAll(filters?: { employeeId?: number; date?: string; from?: string; to?: string }): Observable<Attendance[]> {
    let params = new HttpParams();
    if (filters?.employeeId) {
      params = params.set('employeeId', filters.employeeId);
    }
    if (filters?.date) {
      params = params.set('date', filters.date);
    }
    if (filters?.from) {
      params = params.set('from', filters.from);
    }
    if (filters?.to) {
      params = params.set('to', filters.to);
    }
    return this.http.get<Attendance[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Attendance> {
    return this.http.get<Attendance>(`${this.baseUrl}/${id}`);
  }

  create(attendance: Attendance): Observable<Attendance> {
    return this.http.post<Attendance>(this.baseUrl, attendance);
  }

  update(id: number, attendance: Attendance): Observable<Attendance> {
    return this.http.put<Attendance>(`${this.baseUrl}/${id}`, attendance);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
