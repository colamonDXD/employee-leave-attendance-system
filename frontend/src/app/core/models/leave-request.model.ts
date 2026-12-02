export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface LeaveRequest {
  leaveRequestId?: number;
  employeeId: number;
  employeeName?: string;
  employeeCode?: string;
  leaveTypeId: number;
  leaveTypeName?: string;
  startDate: string;
  endDate: string;
  reason: string;
  status?: LeaveStatus;
  appliedDate?: string;
  remarks?: string;
  approvedBy?: string;
  numberOfDays?: number;
}

export interface LeaveStatusUpdate {
  status: LeaveStatus;
  remarks?: string;
  approvedBy?: string;
}
