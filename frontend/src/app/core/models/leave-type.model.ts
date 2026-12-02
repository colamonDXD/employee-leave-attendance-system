export interface LeaveType {
  leaveTypeId?: number;
  leaveTypeCode: string;
  leaveTypeName: string;
  maxDaysAllowed: number;
  active?: boolean;
}
