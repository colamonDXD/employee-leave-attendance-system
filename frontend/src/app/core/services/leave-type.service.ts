import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { LeaveType } from '../models/leave-type.model';
import { API_BASE_URL } from './api-base';

@Injectable({ providedIn: 'root' })
export class LeaveTypeService {
  private readonly baseUrl = `${API_BASE_URL}/leave-types`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<LeaveType[]> {
    return this.http.get<LeaveType[]>(this.baseUrl);
  }

  getById(id: number): Observable<LeaveType> {
    return this.http.get<LeaveType>(`${this.baseUrl}/${id}`);
  }

  create(leaveType: LeaveType): Observable<LeaveType> {
    return this.http.post<LeaveType>(this.baseUrl, leaveType);
  }

  update(id: number, leaveType: LeaveType): Observable<LeaveType> {
    return this.http.put<LeaveType>(`${this.baseUrl}/${id}`, leaveType);
  }

  deactivate(id: number): Observable<LeaveType> {
    return this.http.patch<LeaveType>(`${this.baseUrl}/${id}/deactivate`, {});
  }
}
