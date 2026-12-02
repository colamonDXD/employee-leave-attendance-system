import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Employee } from '../../core/models/employee.model';
import { LeaveRequest, LeaveStatus } from '../../core/models/leave-request.model';
import { LeaveType } from '../../core/models/leave-type.model';
import { EmployeeService } from '../../core/services/employee.service';
import { LeaveRequestService } from '../../core/services/leave-request.service';
import { LeaveTypeService } from '../../core/services/leave-type.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-leave-requests',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './leave-requests.component.html'
})
export class LeaveRequestsComponent implements OnInit {
  requests: LeaveRequest[] = [];
  employees: Employee[] = [];
  leaveTypes: LeaveType[] = [];
  loading = true;
  showForm = false;
  editingId: number | null = null;
  saving = false;

  filterEmployeeId: number | null = null;
  filterStatus: LeaveStatus | null = null;

  readonly statuses: LeaveStatus[] = ['PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'];
  private fb = inject(FormBuilder);

  form = this.fb.group({
    employeeId: [null as number | null, [Validators.required]],
    leaveTypeId: [null as number | null, [Validators.required]],
    startDate: ['', [Validators.required]],
    endDate: ['', [Validators.required]],
    reason: ['', [Validators.required, Validators.maxLength(255)]]
  });

  constructor(
    private leaveRequestService: LeaveRequestService,
    private employeeService: EmployeeService,
    private leaveTypeService: LeaveTypeService,
    private notifications: NotificationService
  ) {}

  ngOnInit(): void {
    this.employeeService.getAll().subscribe({
      next: (data) => (this.employees = data),
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
    this.leaveTypeService.getAll().subscribe({
      next: (data) => (this.leaveTypes = data),
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
    this.load();
  }

  load(): void {
    this.loading = true;
    this.leaveRequestService.getAll(this.filterEmployeeId ?? undefined, this.filterStatus ?? undefined).subscribe({
      next: (data) => {
        this.requests = data;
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
      leaveTypeId: this.leaveTypes[0]?.leaveTypeId ?? null,
      startDate: '',
      endDate: '',
      reason: ''
    });
    this.showForm = true;
  }

  openEdit(lr: LeaveRequest): void {
    if (lr.status !== 'PENDING') {
      this.notifications.info('Only PENDING requests can be edited.');
      return;
    }
    this.editingId = lr.leaveRequestId ?? null;
    this.form.reset({
      employeeId: lr.employeeId,
      leaveTypeId: lr.leaveTypeId,
      startDate: lr.startDate,
      endDate: lr.endDate,
      reason: lr.reason
    });
    this.showForm = true;
  }

  cancelForm(): void {
    this.showForm = false;
    this.editingId = null;
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const payload: LeaveRequest = {
      employeeId: raw.employeeId!,
      leaveTypeId: raw.leaveTypeId!,
      startDate: raw.startDate!,
      endDate: raw.endDate!,
      reason: raw.reason!
    };
    this.saving = true;

    const obs = this.editingId
      ? this.leaveRequestService.update(this.editingId, payload)
      : this.leaveRequestService.create(payload);

    obs.subscribe({
      next: () => {
        this.notifications.success(this.editingId ? 'Leave request updated.' : 'Leave request submitted.');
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

  setStatus(lr: LeaveRequest, status: LeaveStatus): void {
    if (!lr.leaveRequestId) {
      return;
    }
    const approver = status === 'APPROVED' || status === 'REJECTED' ? (prompt('Approver / reviewer name:') ?? '') : '';
    if ((status === 'APPROVED' || status === 'REJECTED') && !approver.trim()) {
      return;
    }
    const remarks = prompt('Remarks (optional):') ?? '';

    this.leaveRequestService.updateStatus(lr.leaveRequestId, { status, remarks, approvedBy: approver }).subscribe({
      next: () => {
        this.notifications.success(`Leave request ${status.toLowerCase()}.`);
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }

  remove(lr: LeaveRequest): void {
    if (!lr.leaveRequestId) {
      return;
    }
    if (!confirm('Delete this leave request?')) {
      return;
    }
    this.leaveRequestService.delete(lr.leaveRequestId).subscribe({
      next: () => {
        this.notifications.success('Leave request deleted.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }
}
