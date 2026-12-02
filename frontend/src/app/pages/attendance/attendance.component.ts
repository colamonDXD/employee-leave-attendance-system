import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Attendance, AttendanceStatus } from '../../core/models/attendance.model';
import { Employee } from '../../core/models/employee.model';
import { AttendanceService } from '../../core/services/attendance.service';
import { EmployeeService } from '../../core/services/employee.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-attendance',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './attendance.component.html'
})
export class AttendanceComponent implements OnInit {
  records: Attendance[] = [];
  employees: Employee[] = [];
  loading = true;
  showForm = false;
  editingId: number | null = null;
  saving = false;

  filterEmployeeId: number | null = null;
  filterDate: string | null = null;

  readonly statuses: AttendanceStatus[] = ['PRESENT', 'ABSENT', 'HALF_DAY', 'ON_LEAVE'];
  private fb = inject(FormBuilder);

  form = this.fb.group({
    employeeId: [null as number | null, [Validators.required]],
    attendanceDate: ['', [Validators.required]],
    status: ['PRESENT' as AttendanceStatus, [Validators.required]],
    checkInTime: [''],
    checkOutTime: [''],
    remarks: ['', [Validators.maxLength(255)]]
  });

  constructor(
    private attendanceService: AttendanceService,
    private employeeService: EmployeeService,
    private notifications: NotificationService
  ) {}

  ngOnInit(): void {
    this.employeeService.getAll().subscribe({
      next: (data) => (this.employees = data),
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
    this.load();
  }

  load(): void {
    this.loading = true;
    this.attendanceService
      .getAll({
        employeeId: this.filterEmployeeId ?? undefined,
        date: this.filterDate ?? undefined
      })
      .subscribe({
        next: (data) => {
          this.records = data;
          this.loading = false;
        },
        error: (err) => {
          this.notifications.error(this.notifications.extractErrorMessage(err));
          this.loading = false;
        }
      });
  }

  onFilterChange(): void {
    this.load();
  }

  openCreate(): void {
    this.editingId = null;
    this.form.reset({
      employeeId: this.employees[0]?.employeeId ?? null,
      attendanceDate: new Date().toISOString().substring(0, 10),
      status: 'PRESENT',
      checkInTime: '',
      checkOutTime: '',
      remarks: ''
    });
    this.showForm = true;
  }

  openEdit(a: Attendance): void {
    this.editingId = a.attendanceId ?? null;
    this.form.reset({
      employeeId: a.employeeId,
      attendanceDate: a.attendanceDate,
      status: a.status,
      checkInTime: a.checkInTime ?? '',
      checkOutTime: a.checkOutTime ?? '',
      remarks: a.remarks ?? ''
    });
    this.showForm = true;
  }

  cancel(): void {
    this.showForm = false;
    this.editingId = null;
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const payload: Attendance = {
      employeeId: raw.employeeId!,
      attendanceDate: raw.attendanceDate!,
      status: raw.status!,
      checkInTime: raw.checkInTime || null,
      checkOutTime: raw.checkOutTime || null,
      remarks: raw.remarks || undefined
    };
    this.saving = true;

    const obs = this.editingId
      ? this.attendanceService.update(this.editingId, payload)
      : this.attendanceService.create(payload);

    obs.subscribe({
      next: () => {
        this.notifications.success(this.editingId ? 'Attendance updated.' : 'Attendance recorded.');
        this.saving = false;
        this.showForm = false;
        this.load();
      },
      error: (err) => {
        this.notifications.error(this.notifications.extractErrorMessage(err));
        this.saving = false;
      }
    });
  }

  remove(a: Attendance): void {
    if (!a.attendanceId) {
      return;
    }
    if (!confirm('Delete this attendance record?')) {
      return;
    }
    this.attendanceService.delete(a.attendanceId).subscribe({
      next: () => {
        this.notifications.success('Attendance record deleted.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }
}
