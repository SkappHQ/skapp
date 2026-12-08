import { EmployeeIdentificationContextType } from "~community/people/types/EmployeeTypes";

export enum characterLengths {
  TEAM_NAME_LENGTH = 50,
  LEAVE_TYPE_LENGTH = 50
}

export const EMAIL_MAX_LENGTH = 100;

export const BIRTHDAY_NOTIFICATION_VIEW_STATE_CACHE_KEY =
  "birthdayNotificationViewState";

export const CONFETTI_VISIBLE_DURATION_MS = 4000;
export const AVATAR_SKELETON_TIMEOUT_MS = 400;
export const BIRTHDAY_DISMISSED_ENTRIES_CACHE_KEY = "birthdayDismissedEntries";

export const PAYROLL_ID_LENGTH = 50;

export const TIN_LENGTH = 50;

export const PEOPLE_DIRECTORY_PAGE_SIZE = 8;

export const TIME_ZONE_LABEL_SEPARATOR = " - ";

export const NO_DUPLICATE_IDENTIFICATION_CONTEXT: EmployeeIdentificationContextType =
  { isPayrollIdExists: true, isTinExists: true };
