import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LeaveType } from '../../core/models/leave-type.model';
import { LeaveTypeService } from '../../core/services/leave-type.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-leave-types',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './leave-types.component.html'
})
export class LeaveTypesComponent implements OnInit {
  leaveTypes: LeaveType[] = [];
  loading = true;
  showForm = false;
  editingId: number | null = null;
  saving = false;
  private fb = inject(FormBuilder);

  form = this.fb.group({
    leaveTypeCode: ['', [Validators.required, Validators.maxLength(20)]],
    leaveTypeName: ['', [Validators.required, Validators.maxLength(50)]],
    maxDaysAllowed: [1, [Validators.required, Validators.min(1)]],
    active: [true]
  });

  constructor(
    private leaveTypeService: LeaveTypeService,
    private notifications: NotificationService
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.leaveTypeService.getAll().subscribe({
      next: (data) => {
        this.leaveTypes = data;
        this.loading = false;
      },
      error: (err) => {
        this.notifications.error(this.notifications.extractErrorMessage(err));
        this.loading = false;
      }
    });
  }

  openCreate(): void {
    this.editingId = null;
    this.form.reset({ leaveTypeCode: '', leaveTypeName: '', maxDaysAllowed: 1, active: true });
    this.showForm = true;
  }

  openEdit(lt: LeaveType): void {
    this.editingId = lt.leaveTypeId ?? null;
    this.form.reset({
      leaveTypeCode: lt.leaveTypeCode,
      leaveTypeName: lt.leaveTypeName,
      maxDaysAllowed: lt.maxDaysAllowed,
      active: lt.active ?? true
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
    const payload = this.form.getRawValue() as LeaveType;
    this.saving = true;

    const obs = this.editingId
      ? this.leaveTypeService.update(this.editingId, payload)
      : this.leaveTypeService.create(payload);

    obs.subscribe({
      next: () => {
        this.notifications.success(this.editingId ? 'Leave type updated.' : 'Leave type created.');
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

  deactivate(lt: LeaveType): void {
    if (!lt.leaveTypeId) {
      return;
    }
    if (!confirm(`Deactivate leave type "${lt.leaveTypeName}"?`)) {
      return;
    }
    this.leaveTypeService.deactivate(lt.leaveTypeId).subscribe({
      next: () => {
        this.notifications.success('Leave type deactivated.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }
}
