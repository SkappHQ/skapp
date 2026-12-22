import { BulkStatusSummary } from "~community/common/types/BulkUploadTypes";

export enum PolicyType {
  ACCRUAL = "ACCRUAL",
  FLEXIBLE = "FLEXIBLE"
}

export interface BulkAssignPolicyRow {
  employeeEmail: string;
  policyName: string;
  effectiveDate: string;
}

export interface BulkAssignPolicyPayload {
  assignments: BulkAssignPolicyRow[];
}

export interface BulkAssignPolicyErrorLog extends BulkAssignPolicyRow {
  error: string;
}

export interface BulkAssignPolicyResponse {
  bulkStatusSummary: BulkStatusSummary;
  bulkRecordErrorLogs: BulkAssignPolicyErrorLog[];
}

export interface BulkAssignPolicyApiResponse {
  results: BulkAssignPolicyResponse[];
}

export type BulkAssignCsvHeaders = Record<keyof BulkAssignPolicyRow, string>;

export enum BulkAssignCsvError {
  MISSING_COLUMNS = "MISSING_COLUMNS",
  UNEXPECTED_COLUMNS = "UNEXPECTED_COLUMNS",
  MALFORMED_ROWS = "MALFORMED_ROWS",
  EMPTY_FILE = "EMPTY_FILE",
  TOO_MANY_ROWS = "TOO_MANY_ROWS"
}

export interface BulkAssignCsvValidation {
  error: BulkAssignCsvError | null;
  missingColumns: string[];
  unexpectedColumns: string[];
  payload: BulkAssignPolicyPayload | null;
}

export enum BulkAssignPolicySteps {
  INSTRUCTIONS = "INSTRUCTIONS",
  UPLOAD = "UPLOAD",
  SUMMARY = "SUMMARY"
}

export enum LeavePolicyStatus {
  ACTIVE = "ACTIVE",
  INACTIVE = "INACTIVE"
}

export enum LeavePolicyWizardSteps {
  BASIC_INFO = 0,
  ENTITLEMENT_SETUP = 1,
  SUMMARY = 2
}

export enum AccrualFrequency {
  DAILY = "DAILY",
  WEEKLY = "WEEKLY",
  EVERY_OTHER_WEEK = "EVERY_OTHER_WEEK",
  TWICE_A_MONTH = "TWICE_A_MONTH",
  MONTHLY = "MONTHLY",
  QUARTERLY = "QUARTERLY",
  TWICE_A_YEAR = "TWICE_A_YEAR",
  YEARLY = "YEARLY",
  ON_ANNIVERSARY = "ON_ANNIVERSARY"
}

export enum FirstAccrualType {
  PRORATED = "PRORATED",
  FULL = "FULL"
}

export enum AccrualTiming {
  PERIOD_START = "PERIOD_START",
  PERIOD_END = "PERIOD_END"
}

export enum LeaveLawType {
  NONE = "NONE",
  SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT = "SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT"
}

export interface LeaveLawOption {
  id: string;
  label: string;
  value: LeaveLawType;
}

export interface LeavePolicyType {
  id: number;
  name: string;
  leaveTypeId: number;
  leaveTypeName: string;
  leaveTypeEmoji: string | null;
  policyType: PolicyType;
  status: LeavePolicyStatus;
  assignedEmployeeCount: number;
  // Accrual configuration is returned by the list endpoint for ACCRUAL policies.
  accrualDays?: number | null;
  frequency?: AccrualFrequency | null;
  waitingPeriodDays?: number | null;
  accrualCapDays?: number | null;
  isCarryoverEnabled?: boolean | null;
  carryoverExpiryDate?: string | null;
  maxCarryoverDays?: number | null;
  firstAccrual?: FirstAccrualType | null;
  accrualTiming?: AccrualTiming | null;
  lawType?: LeaveLawType | null;
}

export type CalendarUnit = "day" | "week" | "month" | "quarter" | "year";

export interface AccrualPreviewRow {
  date: string;
  days: number;
  balance: number;
}

export interface LeavePoliciesPage {
  items: LeavePolicyType[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface GetLeavePoliciesInfiniteArgs {
  searchKeyword: string;
  leaveTypeId: string;
  size: number;
  enabled?: boolean;
}

export interface GetLeavePoliciesParams {
  searchKeyword?: string;
  leaveTypeId?: string;
  page: number;
  size: number;
}

export interface LeavePoliciesResponse {
  results: LeavePoliciesPage[];
}

export interface CheckLeavePolicyNameAvailabilityParams {
  name: string;
  leaveTypeId: string;
}

export interface LeavePolicyNameAvailabilityResult {
  isAvailable: boolean;
}

export interface LeavePolicyNameAvailabilityResponse {
  results: LeavePolicyNameAvailabilityResult[];
}

export interface LeavePolicyConfigResult {
  isEnabled: boolean;
}

export interface LeavePolicyConfigResponse {
  results: LeavePolicyConfigResult[];
}

export interface LeavePolicyFormData {
  policyType: PolicyType | null;
  policyName: string;
  leaveType: string;
  leaveTypeName: string;
  lawType: string;
  accrualDays: string;
  accrualFrequency: string;
  hasWaitingPeriod: boolean;
  waitingPeriodDays: string;
  hasAccrualCap: boolean;
  accrualCapDays: string;
  canCarryOver: boolean;
  carryoverExpiryDate: string;
  maxCarryOverDays: string;
  firstAccrual: string;
  receiveAccruedTime: string;
  isAnnualLeaveType: boolean;
}

export interface AddLeavePolicyAccrualPayload {
  accrualDays: number;
  frequency: string;
  waitingPeriodDays?: number;
  accrualCapDays?: number;
  isCarryoverEnabled: boolean;
  carryoverExpiryDate?: string;
  maxCarryoverDays?: number;
  firstAccrual: string;
  accrualTiming: string;
  lawType?: LeaveLawType;
}

export interface AddLeavePolicyPayload {
  name: string;
  leaveTypeId: number;
  policyType: PolicyType;
  accrual?: AddLeavePolicyAccrualPayload;
}

export interface UpdateLeavePolicyPayload {
  name: string;
}

export interface UpdateLeavePolicyVariables {
  id: number;
  payload: UpdateLeavePolicyPayload;
}

export interface LeavePolicyResponseDto {
  id: number;
  name: string;
  leaveTypeId: number;
  leaveTypeName: string;
  leaveTypeEmoji: string | null;
  policyType: PolicyType;
  status: LeavePolicyStatus;
  accrualDays: number | null;
  frequency: AccrualFrequency | null;
  waitingPeriodDays: number | null;
  accrualCapDays: number | null;
  isCarryoverEnabled: boolean | null;
  carryoverExpiryDate: string | null;
  maxCarryoverDays: number | null;
  firstAccrual: FirstAccrualType | null;
  accrualTiming: AccrualTiming | null;
  lawType: LeaveLawType | null;
}

export interface LeavePolicyMutationResponse {
  results: LeavePolicyResponseDto[];
}

export enum EffectiveDateType {
  JOIN_DATE = "JOIN_DATE",
  SPECIFIC = "SPECIFIC"
}

export enum EmployeeLeavePolicyStatus {
  ACTIVE = "ACTIVE",
  ENDED = "ENDED"
}

export interface EmployeeLeavePolicyType {
  id: number;
  employeeId: number;
  policyId: number;
  policyName: string;
  leaveTypeId: number;
  leaveTypeName: string;
  leaveTypeEmojiCode: string | null;
  policyType: PolicyType;
  effectiveDateType: EffectiveDateType;
  effectiveFrom: string;
  status: EmployeeLeavePolicyStatus;
  totalDaysAllocated: number;
  totalDaysUsed: number;
  balanceInDays: number;
  isUnlimited: boolean;
}

export interface EmployeeLeavePoliciesPage {
  items: EmployeeLeavePolicyType[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface EmployeeLeavePoliciesResponse {
  results: EmployeeLeavePoliciesPage[];
}

export interface AssignLeavePolicyPayload {
  employeeId: number;
  policyId: number;
  effectiveDateType: EffectiveDateType;
  specificDate?: string;
}

export interface UnassignLeavePolicyPayload {
  employeeId: number;
  policyId: number;
}
