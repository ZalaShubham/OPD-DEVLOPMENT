import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AppointmentService } from './appointment.service';
import { ConsultationService } from './consultation.service';
import { Appointment, Consultation, Gender, Patient } from './models';
import { PatientService } from './patient.service';

type Section = 'overview' | 'patients' | 'appointments' | 'consultations';

@Component({
  selector: 'app-root',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly patientService = inject(PatientService);
  private readonly appointmentService = inject(AppointmentService);
  private readonly consultationService = inject(ConsultationService);

  activeSection: Section = 'overview';
  patients: Patient[] = [];
  todayAppointments: Appointment[] = [];
  appointments: Appointment[] = [];
  consultations: Consultation[] = [];
  searchKeyword = '';
  historyPatientId: number | null = null;
  consultationId: number | null = null;
  loading = true;
  saving = false;
  toastMessage = '';
  toastType: 'success' | 'error' = 'success';
  readonly today = this.localDate();
  get sectionDescription(): string {
    switch (this.activeSection) {
      case 'patients': return 'Register patients and keep their details up to date.';
      case 'appointments': return 'Schedule and track visits for your clinic.';
      case 'consultations': return 'Document patient visits and review care history.';
      default: return 'A clear view of today’s patient care.';
    }
  }

  get todayCompletedCount(): number {
    return this.todayAppointments.filter((appointment) => appointment.status === 'COMPLETED').length;
  }

  get availableAppointments(): Appointment[] {
    return this.appointments.filter((appointment) => appointment.status === 'SCHEDULED');
  }

  readonly patientForm = this.formBuilder.group({
    name: ['', [Validators.required, Validators.maxLength(120)]],
    gender: ['', Validators.required],
    age: [null as number | null, [Validators.required, Validators.min(0), Validators.max(130)]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9+() -]{7,20}$/)]]
  });

  readonly appointmentForm = this.formBuilder.group({
    patientId: [null as number | null, Validators.required],
    doctorName: ['', [Validators.required, Validators.maxLength(120)]],
    appointmentDate: [this.today, Validators.required],
    appointmentTime: ['', Validators.required]
  });

  readonly consultationForm = this.formBuilder.group({
    appointmentId: [null as number | null, Validators.required],
    bloodPressure: ['', [Validators.required, Validators.maxLength(20)]],
    temperature: [null as number | null, [Validators.required, Validators.min(25), Validators.max(45)]],
    notes: ['', [Validators.required, Validators.maxLength(2000)]]
  });

  ngOnInit(): void {
    this.loadPatients();
    this.loadAppointments();
  }

  navigate(section: Section): void {
    this.activeSection = section;
    if (section === 'patients') this.loadPatients();
    if (section === 'appointments') this.loadAppointments();
  }

  loadPatients(): void {
    this.loading = true;
    const request = this.searchKeyword.trim()
      ? this.patientService.search(this.searchKeyword.trim())
      : this.patientService.getAll();
    request.subscribe({
      next: (patients) => {
        this.patients = patients;
        this.loading = false;
      },
      error: (error: unknown) => {
        this.loading = false;
        this.showError(error);
      }
    });
  }

  searchPatients(keyword: string): void {
    this.searchKeyword = keyword;
    this.loadPatients();
  }

  registerPatient(): void {
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      return;
    }
    const value = this.patientForm.getRawValue();
    if (value.name === null || value.gender === null || value.gender === ''
      || value.age === null || value.phone === null) return;
    this.saving = true;
    this.patientService.create({
      name: value.name.trim(),
      gender: value.gender as Gender,
      age: Number(value.age),
      phone: value.phone.trim()
    }).subscribe({
      next: () => {
        this.saving = false;
        this.patientForm.reset();
        this.patientForm.controls.age.setValue(null);
        this.searchKeyword = '';
        this.showSuccess('Patient registered successfully.');
        this.loadPatients();
      },
      error: (error: unknown) => {
        this.saving = false;
        this.showError(error);
      }
    });
  }

  loadAppointments(): void {
    this.appointmentService.getAll().subscribe({
      next: (appointments) => this.appointments = appointments,
      error: (error: unknown) => this.showError(error)
    });
    this.appointmentService.getToday().subscribe({
      next: (appointments) => this.todayAppointments = appointments,
      error: (error: unknown) => this.showError(error)
    });
  }

  bookAppointment(): void {
    if (this.appointmentForm.invalid) {
      this.appointmentForm.markAllAsTouched();
      return;
    }
    const value = this.appointmentForm.getRawValue();
    if (value.patientId === null || value.doctorName === null
      || value.appointmentDate === null || value.appointmentTime === null) return;
    this.saving = true;
    this.appointmentService.create({
      patientId: Number(value.patientId),
      doctorName: value.doctorName.trim(),
      appointmentDate: value.appointmentDate,
      appointmentTime: value.appointmentTime
    }).subscribe({
      next: () => {
        this.saving = false;
        this.appointmentForm.reset({
          patientId: null,
          doctorName: '',
          appointmentDate: this.today,
          appointmentTime: ''
        });
        this.showSuccess('Appointment booked successfully.');
        this.loadAppointments();
      },
      error: (error: unknown) => {
        this.saving = false;
        this.showError(error);
      }
    });
  }

  selectAppointment(id: number | null): void {
    this.consultationId = null;
    this.consultationForm.controls.bloodPressure.setValue('');
    this.consultationForm.controls.temperature.setValue(null);
    this.consultationForm.controls.notes.setValue('');
    this.consultationForm.controls.appointmentId.setValue(id);
  }

  get selectedAppointment(): Appointment | undefined {
    const id = this.consultationForm.controls.appointmentId.value;
    return this.appointments.find((appointment) => appointment.id === Number(id));
  }

  saveConsultation(): void {
    if (this.consultationForm.invalid) {
      this.consultationForm.markAllAsTouched();
      return;
    }
    const value = this.consultationForm.getRawValue();
    if (value.appointmentId === null || value.bloodPressure === null
      || value.temperature === null || value.notes === null) return;
    this.saving = true;
    this.consultationService.create({
      appointmentId: Number(value.appointmentId),
      bloodPressure: value.bloodPressure.trim(),
      temperature: Number(value.temperature),
      notes: value.notes.trim()
    }).subscribe({
      next: (consultation) => {
        this.saving = false;
        this.consultationId = consultation.id;
        this.showSuccess('Consultation saved. Mark it complete when the visit is finished.');
      },
      error: (error: unknown) => {
        this.saving = false;
        this.showError(error);
      }
    });
  }

  completeConsultation(): void {
    if (this.consultationId === null) return;
    this.saving = true;
    this.consultationService.complete(this.consultationId).subscribe({
      next: () => {
        this.saving = false;
        this.consultationId = null;
        this.consultationForm.reset();
        this.showSuccess('Consultation completed and appointment status updated.');
        this.loadAppointments();
        if (this.historyPatientId !== null) this.loadHistory(this.historyPatientId);
      },
      error: (error: unknown) => {
        this.saving = false;
        this.showError(error);
      }
    });
  }

  loadHistory(patientId: number | null): void {
    this.historyPatientId = patientId;
    this.consultations = [];
    if (patientId === null) return;
    this.consultationService.getByPatient(patientId).subscribe({
      next: (consultations) => this.consultations = consultations,
      error: (error: unknown) => this.showError(error)
    });
  }

  private localDate(): string {
    const date = new Date();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
  }

  private showSuccess(message: string): void {
    this.toastType = 'success';
    this.toastMessage = message;
    window.setTimeout(() => this.toastMessage = '', 5000);
  }

  private showError(error: unknown): void {
    this.toastType = 'error';
    if (error instanceof HttpErrorResponse) {
      const body = error.error as { message?: string } | Record<string, unknown> | null;
      const detail = body && 'message' in body && typeof body.message === 'string'
        ? body.message
        : body ? Object.values(body).find((value): value is string => typeof value === 'string') : undefined;
      this.toastMessage = detail ?? 'Could not reach the OPD service. Check that the backend and database are running.';
    } else {
      this.toastMessage = 'Something went wrong. Please try again.';
    }
    window.setTimeout(() => this.toastMessage = '', 7000);
  }
}
