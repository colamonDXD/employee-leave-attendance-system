import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { DepartmentsComponent } from './pages/departments/departments.component';
import { EmployeesComponent } from './pages/employees/employees.component';
import { LeaveTypesComponent } from './pages/leave-types/leave-types.component';
import { LeaveRequestsComponent } from './pages/leave-requests/leave-requests.component';
import { AttendanceComponent } from './pages/attendance/attendance.component';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent, title: 'Dashboard' },
  { path: 'departments', component: DepartmentsComponent, title: 'Departments' },
  { path: 'employees', component: EmployeesComponent, title: 'Employees' },
  { path: 'leave-types', component: LeaveTypesComponent, title: 'Leave Types' },
  { path: 'leave-requests', component: LeaveRequestsComponent, title: 'Leave Requests' },
  { path: 'attendance', component: AttendanceComponent, title: 'Attendance' },
  { path: '**', redirectTo: 'dashboard' }
];
