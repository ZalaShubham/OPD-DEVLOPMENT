export type Gender = 'MALE' | 'FEMALE' | 'OTHER';
export type AppointmentStatus = 'SCHEDULED' | 'COMPLETED';
export type ConsultationStatus = 'IN_PROGRESS' | 'COMPLETED';

export interface Patient {
  id: number;
  name: string;
  gender: Gender;
  age: number;
  phone: string;
}

export interface PatientRequest {
  name: string;
  gender: Gender;
  age: number;
  phone: string;
}

export interface Appointment {
  id: number;
  patientId: number;
  patientName: string;
  patientGender: Gender;
  patientAge: number;
  patientPhone: string;
  doctorName: string;
  appointmentDate: string;
  appointmentTime: string;
  status: AppointmentStatus;
}

export interface AppointmentRequest {
  patientId: number;
  doctorName: string;
  appointmentDate: string;
  appointmentTime: string;
}

export interface Consultation {
  id: number;
  appointmentId: number;
  patientId: number;
  patientName: string;
  doctorName: string;
  appointmentDate: string;
  appointmentTime: string;
  bloodPressure: string;
  temperature: number;
  notes: string;
  status: ConsultationStatus;
}

export interface ConsultationRequest {
  appointmentId: number;
  bloodPressure: string;
  temperature: number;
  notes: string;
}
