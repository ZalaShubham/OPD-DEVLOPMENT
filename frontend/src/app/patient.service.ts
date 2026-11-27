import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';
import { Patient, PatientRequest } from './models';

@Injectable({ providedIn: 'root' })
export class PatientService {
  private readonly http = inject(HttpClient);

  create(patient: PatientRequest): Observable<Patient> {
    return this.http.post<Patient>(`${API_URL}/patients`, patient);
  }

  getAll(): Observable<Patient[]> {
    return this.http.get<Patient[]>(`${API_URL}/patients`);
  }

  search(keyword: string): Observable<Patient[]> {
    return this.http.get<Patient[]>(`${API_URL}/patients/search`, { params: { keyword } });
  }

  getById(id: number): Observable<Patient> {
    return this.http.get<Patient>(`${API_URL}/patients/${id}`);
  }
}
