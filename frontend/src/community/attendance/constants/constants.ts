import { TimeOfDayType } from "~community/common/types/CommonTypes";

export const colorSelector: Record<string, string> = {
  WORK: "#D1FAE5",
  MANUAL: "#FEF3C7",
  BREAK: "#DBEAFE"
};

export const DAY_START_TIME = "12:00 AM";

export const DAY_END_TIME = "11:59 PM";

export const DAY_MONTH_YEAR_FORMAT = "dd MMM yyyy"; //eg: 05 Jan 2023

export const DAY_MONTH_FORMAT = "dd MMM"; //eg: 22 Oct

export const MONTH_YEAR_FORMAT = "MMM yyyy"; //eg: Oct 2024

export const WEEKDAY_DAY_MONTH_YEAR_FORMAT = "EEE, dd LLL yyyy"; //Thu, 05 Oct 2023

export const MONTH_YEAR_FULL = "LLLL yyyy"; //eg: June 2025

export const TIME_LENGTH = 8;

export const durationSelector: Record<string, string> = {
  FULLDAY: "Full Day",
  HALFDAY_EVENING: "Half Day - Evening",
  HALFDAY_MORNING: "Half Day - Morning"
};

export const TIME_FORMAT_AM_PM = "hh:mm a"; //eg: 12:00 AM

export const DEFAULT_TOTAL_HOURS = 8;

export const holidayDurationSelector: Record<string, string> = {
  FULL_DAY: "Full Day",
  HALF_DAY_EVENING: "Half Day - Evening",
  HALF_DAY_MORNING: "Half Day - Morning"
};

export const PRE_MIDNIGHT_ALERT_TIME: TimeOfDayType = {
  hour: 23,
  minute: 50,
  second: 0
};

export const AUTO_CLOCK_OUT_TIME: TimeOfDayType = {
  hour: 23,
  minute: 59,
  second: 58
};

export const MY_TIMESHEET_CSV_FILE_PREFIX = "MyTimesheet";

export const ALL_TIMESHEET_CSV_FILE_PREFIX = "AllTimesheet";

export const CSV_FILE_NAME_SEPARATOR = "_";

export const CSV_FILE_NAME_DATE_SEPARATOR = "-";
