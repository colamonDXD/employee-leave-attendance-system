import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Department } from '../../core/models/department.model';
import { DepartmentService } from '../../core/services/department.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-departments',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './departments.component.html'
})
export class DepartmentsComponent implements OnInit {
  departments: Department[] = [];
  loading = true;
  showForm = false;
  editingId: number | null = null;
  saving = false;
  private fb = inject(FormBuilder);

  form = this.fb.group({
    departmentCode: ['', [Validators.required, Validators.maxLength(20)]],
    departmentName: ['', [Validators.required, Validators.maxLength(100)]],
    location: ['', [Validators.maxLength(100)]],
    active: [true]
  });

  constructor(
    private departmentService: DepartmentService,
    private notifications: NotificationService
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.departmentService.getAll().subscribe({
      next: (data) => {
        this.departments = data;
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
    this.form.reset({ departmentCode: '', departmentName: '', location: '', active: true });
    this.showForm = true;
  }

  openEdit(dept: Department): void {
    this.editingId = dept.departmentId ?? null;
    this.form.reset({
      departmentCode: dept.departmentCode,
      departmentName: dept.departmentName,
      location: dept.location ?? '',
      active: dept.active ?? true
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
    const payload = this.form.getRawValue() as Department;
    this.saving = true;

    const obs = this.editingId
      ? this.departmentService.update(this.editingId, payload)
      : this.departmentService.create(payload);

    obs.subscribe({
      next: () => {
        this.notifications.success(this.editingId ? 'Department updated.' : 'Department created.');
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

  deactivate(dept: Department): void {
    if (!dept.departmentId) {
      return;
    }
    if (!confirm(`Deactivate department "${dept.departmentName}"?`)) {
      return;
    }
    this.departmentService.deactivate(dept.departmentId).subscribe({
      next: () => {
        this.notifications.success('Department deactivated.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }

  remove(dept: Department): void {
    if (!dept.departmentId) {
      return;
    }
    if (!confirm(`Permanently delete department "${dept.departmentName}"? This cannot be undone.`)) {
      return;
    }
    this.departmentService.delete(dept.departmentId).subscribe({
      next: () => {
        this.notifications.success('Department deleted.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }
}
