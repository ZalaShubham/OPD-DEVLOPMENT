import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from './api';
import { Consultation, ConsultationRequest } from './models';

@Injectable({ providedIn: 'root' })
export class ConsultationService {
  private readonly http = inject(HttpClient);

  create(consultation: ConsultationRequest): Observable<Consultation> {
    return this.http.post<Consultation>(`${API_URL}/consultations`, consultation);
  }

  complete(id: number): Observable<Consultation> {
    return this.http.put<Consultation>(`${API_URL}/consultations/${id}/complete`, {});
  }

  getByPatient(patientId: number): Observable<Consultation[]> {
    return this.http.get<Consultation[]>(`${API_URL}/consultations/patient/${patientId}`);
  }
}
