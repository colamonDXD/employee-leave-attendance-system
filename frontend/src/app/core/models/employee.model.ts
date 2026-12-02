export interface Employee {
  employeeId?: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  fullName?: string;
  email: string;
  designation?: string;
  dateOfJoining: string;
  departmentId: number;
  departmentName?: string;
  active?: boolean;
}
