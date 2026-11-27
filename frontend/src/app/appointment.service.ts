import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';
import { Appointment, AppointmentRequest } from './models';

@Injectable({ providedIn: 'root' })
export class AppointmentService {
  private readonly http = inject(HttpClient);

  create(appointment: AppointmentRequest): Observable<Appointment> {
    return this.http.post<Appointment>(`${API_URL}/appointments`, appointment);
  }

  getAll(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${API_URL}/appointments`);
  }

  getToday(): Observable<Appointment[]> {
    return this.http.get<Appointment[]>(`${API_URL}/appointments/today`);
  }

  getById(id: number): Observable<Appointment> {
    return this.http.get<Appointment>(`${API_URL}/appointments/${id}`);
  }
}
