import {
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES
} from "~community/common/constants/errorMessageKeys";
import { DateFormatType } from "~community/common/constants/timeConstants";
import {
  AccrualFrequency,
  AccrualTiming,
  FirstAccrualType,
  LeaveLawType,
  LeavePolicyFormData
} from "~community/leave/types/LeavePolicyTypes";

export const MAX_POLICY_NAME_LENGTH = 100;

export const ACCRUAL_PREVIEW_ROW_LIMIT = 4;

export const LEAVE_POLICY_PAGE_SIZE = 10;

export const USER_ASSIGNED_LEAVE_TYPES_PAGE_SIZE = 8;

export const LEAVE_POLICY_SEARCH_DEBOUNCE_MS = 500;

export const LEAVE_POLICY_CONFIG_STALE_TIME_MS = 5 * 60 * 1000;

export const MAX_POLICY_DAYS = 365;

export const MIN_POLICY_DAYS = 0.5;

export const POLICY_DAYS_STEP = 0.5;

export const MIN_ACCRUAL_CAP_DAYS = 1;

export const MIN_WAITING_PERIOD_DAYS = 1;

export const MAX_BULK_ASSIGN_ROWS = 1000;

export const SRI_LANKA_ACCRUAL_DAYS = 14;

export const SRI_LANKA_JOIN_QUARTER_DAYS = [14, 10, 7, 4];

export const SRI_LANKA_JOIN_QUARTER_LABEL_KEYS = [
  "joinedJanMar",
  "joinedAprJun",
  "joinedJulSep",
  "joinedOctDec"
];

export const SRI_LANKA_LAW_APPLY_VALUES: Partial<LeavePolicyFormData> = {
  lawType: LeaveLawType.SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT,
  accrualDays: String(SRI_LANKA_ACCRUAL_DAYS),
  accrualFrequency: AccrualFrequency.YEARLY,
  hasWaitingPeriod: false,
  waitingPeriodDays: "",
  hasAccrualCap: false,
  accrualCapDays: "",
  canCarryOver: false,
  carryoverExpiryDate: "",
  maxCarryOverDays: "",
  receiveAccruedTime: AccrualTiming.PERIOD_START
};

export const SRI_LANKA_LAW_RESET_VALUES: Partial<LeavePolicyFormData> = {
  lawType: LeaveLawType.NONE,
  accrualDays: "",
  accrualFrequency: "",
  receiveAccruedTime: AccrualTiming.PERIOD_END
};

export const CARRYOVER_EXPIRY_DATE_FORMAT = "MM-dd";

export const CARRYOVER_EXPIRY_REFERENCE_YEAR = 2025;

export const JOIN_DATE_ERROR_ID = "assign-leave-policy-join-date-error";
export const EFFECTIVE_DATE_LABEL_ID =
  "assign-leave-policy-effective-date-label";

export const EFFECTIVE_DATE_ERROR_KEYS: string[] = [
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES
];

export const leavePolicyFormInitialValues: LeavePolicyFormData = {
  policyType: null,
  policyName: "",
  leaveType: "",
  leaveTypeName: "",
  lawType: LeaveLawType.NONE,
  accrualDays: "",
  accrualFrequency: "",
  hasWaitingPeriod: false,
  waitingPeriodDays: "",
  hasAccrualCap: false,
  accrualCapDays: "",
  canCarryOver: false,
  carryoverExpiryDate: "",
  maxCarryOverDays: "",
  firstAccrual: FirstAccrualType.PRORATED,
  receiveAccruedTime: AccrualTiming.PERIOD_END,
  isAnnualLeaveType: false
};

export const BULK_ASSIGN_EFFECTIVE_DATE_FORMAT: DateFormatType = "DD/MM/YYYY";
