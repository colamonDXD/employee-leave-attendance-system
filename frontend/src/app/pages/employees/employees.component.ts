import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Department } from '../../core/models/department.model';
import { Employee } from '../../core/models/employee.model';
import { DepartmentService } from '../../core/services/department.service';
import { EmployeeService } from '../../core/services/employee.service';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-employees',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './employees.component.html'
})
export class EmployeesComponent implements OnInit {
  employees: Employee[] = [];
  departments: Department[] = [];
  loading = true;
  showForm = false;
  editingId: number | null = null;
  saving = false;
  filterDepartmentId: number | null = null;
  private fb = inject(FormBuilder);

  form = this.fb.group({
    employeeCode: ['', [Validators.required, Validators.maxLength(20)]],
    firstName: ['', [Validators.required, Validators.maxLength(50)]],
    lastName: ['', [Validators.required, Validators.maxLength(50)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    designation: ['', [Validators.maxLength(50)]],
    dateOfJoining: ['', [Validators.required]],
    departmentId: [null as number | null, [Validators.required]],
    active: [true]
  });

  constructor(
    private employeeService: EmployeeService,
    private departmentService: DepartmentService,
    private notifications: NotificationService
  ) {}

  ngOnInit(): void {
    this.departmentService.getAll().subscribe({
      next: (depts) => (this.departments = depts),
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
    this.load();
  }

  load(): void {
    this.loading = true;
    this.employeeService.getAll(this.filterDepartmentId ?? undefined).subscribe({
      next: (data) => {
        this.employees = data;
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
      employeeCode: '',
      firstName: '',
      lastName: '',
      email: '',
      designation: '',
      dateOfJoining: '',
      departmentId: this.departments[0]?.departmentId ?? null,
      active: true
    });
    this.showForm = true;
  }

  openEdit(emp: Employee): void {
    this.editingId = emp.employeeId ?? null;
    this.form.reset({
      employeeCode: emp.employeeCode,
      firstName: emp.firstName,
      lastName: emp.lastName,
      email: emp.email,
      designation: emp.designation ?? '',
      dateOfJoining: emp.dateOfJoining,
      departmentId: emp.departmentId,
      active: emp.active ?? true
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
    const payload: Employee = {
      employeeCode: raw.employeeCode!,
      firstName: raw.firstName!,
      lastName: raw.lastName!,
      email: raw.email!,
      designation: raw.designation || undefined,
      dateOfJoining: raw.dateOfJoining!,
      departmentId: raw.departmentId!,
      active: raw.active ?? true
    };
    this.saving = true;

    const obs = this.editingId
      ? this.employeeService.update(this.editingId, payload)
      : this.employeeService.create(payload);

    obs.subscribe({
      next: () => {
        this.notifications.success(this.editingId ? 'Employee updated.' : 'Employee created.');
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

  deactivate(emp: Employee): void {
    if (!emp.employeeId) {
      return;
    }
    if (!confirm(`Deactivate employee "${emp.firstName} ${emp.lastName}"?`)) {
      return;
    }
    this.employeeService.deactivate(emp.employeeId).subscribe({
      next: () => {
        this.notifications.success('Employee deactivated.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }

  remove(emp: Employee): void {
    if (!emp.employeeId) {
      return;
    }
    if (!confirm(`Permanently delete employee "${emp.firstName} ${emp.lastName}"? This cannot be undone.`)) {
      return;
    }
    this.employeeService.delete(emp.employeeId).subscribe({
      next: () => {
        this.notifications.success('Employee deleted.');
        this.load();
      },
      error: (err) => this.notifications.error(this.notifications.extractErrorMessage(err))
    });
  }
}
