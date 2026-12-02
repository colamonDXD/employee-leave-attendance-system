import { LeaveRequest } from './leave-request.model';

export interface DashboardSummary {
  totalDepartments: number;
  totalEmployees: number;
  activeEmployees: number;
  pendingLeaveRequests: number;
  approvedLeaveRequestsThisMonth: number;
  todayPresentCount: number;
  todayAbsentCount: number;
  todayOnLeaveCount: number;
  todayHalfDayCount: number;
  recentPendingLeaveRequests: LeaveRequest[];
}
