export const API_URL = 'http://localhost:8080';

// ---------- Incidents ----------
export type IncidentStatus = 'OPEN' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface Incident {
  id: number;
  departmentId: number;
  departmentName: string;
  reportedById: number;
  assignedToId: number | null;
  insuranceCompany: string;
  insuranceNumber: string | null;
  claimNumber: string | null;
  accidentDate: string;
  accidentLocation: string;
  damagedDescription: string;
  vehicleRegistration: string | null;
  vehicleManufacturer: string | null;
  vehicleModel: string | null;
  description: string | null;
  status: IncidentStatus;
  createdAt: string;
  completedAt: string | null;
}

export interface IncidentRequest {
  insuranceCompany: string;
  insuranceNumber: string;
  claimNumber: string;
  accidentDate: string;
  accidentLocation: string;
  damagedDescription: string;
  vehicleRegistration: string;
  vehicleManufacturer: string;
  vehicleModel: string;
  description: string;
  assignedToId: number | null;
}

export interface Colleague {
  id: number;
  name: string;
}

export interface AppNotification {
  id: number;
  incidentId: number;
  title: string;
  message: string;
  createdAt: string;
  readAt: string | null;
}

// ---------- Zeiterfassung ----------
export interface TimeRecord {
  id: number;
  employeeId: number;
  workDate: string;
  startTime: string;
  endTime: string | null;
  breakMinutes: number;
  workedMinutes: number;
  status: string;
}

// ---------- Urlaub ----------
export type LeaveStatus = 'WAITING_FOR_APPROVAL' | 'APPROVED' | 'REJECTED' | 'CANCELLED';

export interface LeaveRequest {
  id: number;
  employeeId: number;
  employeeName: string;
  startDate: string;
  endDate: string;
  leaveDays: number | null;
  status: LeaveStatus;
  comment: string | null;
}

export interface VacationBalance {
  employeeId: number;
  year: number;
  annualEntitlement: number;
  carriedOverDays: number;
  usedDays: number;
  reservedDays: number;
  availableDays: number;
}

// ---------- Krankheit ----------
export type SickStatus = 'REPORTED' | 'CONFIRMED' | 'CANCELLED';

export interface SickLeave {
  id: number;
  employeeId: number;
  employeeName: string;
  startDate: string;
  endDate: string;
  status: SickStatus;
  certificateRequired: boolean;
}

// ---------- Anwesenheit / Feiertage ----------
export type PresenceStatus = 'NOT_ARRIVED' | 'PRESENT' | 'LEFT' | 'VACATION' | 'SICK' | 'ABSENT';

export interface AttendanceRow {
  employeeId: number;
  name: string;
  status: PresenceStatus;
  clockIn: string | null;
  clockOut: string | null;
  workedMinutes: number;
}

export interface Holiday {
  id: number;
  date: string;
  name: string;
  federalState: string;
  holidayType: string;
}

// ---------- Benutzerverwaltung ----------
export interface UserAccount {
  id: number;
  employeeId: number;
  username: string;
  email: string;
  firstName: string | null;
  lastName: string | null;
  enabled: boolean;
  admin: boolean;
  manager: boolean;
  managerId: number | null;
  managerName: string | null;
  lastLoginAt: string | null;
}

// ---------- CSV-Import ----------
export type CsvOperation = 'import' | 'update' | 'delete';

export interface CsvJobStatus {
  id: string;
  operation: string;
  status: string;
  processed: number;
  errorMessage: string | null;
}

export interface CsvJobItem {
  id: number;
  employeeId: number | null;
  personalNumber: string | null;
  result: string | null;
  rowNumber: number | null;
  message: { exceptionName?: string; severityLevel?: string; field?: string; text?: string; reason?: string } | null;
}


export interface IncidentImportResult {
  total: number;
  imported: number;
  errors: { row: number; message: string }[];
}
