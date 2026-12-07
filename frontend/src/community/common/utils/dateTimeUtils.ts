import { DateTime, IANAZone } from "luxon";
import type { DateRange } from "react-day-picker";

import {
  DATE_FORMAT,
  HALF_YEAR_IN_MONTHS,
  LONG_DATE_TIME_FORMAT,
  MEDIUM_DATE_TIME_FORMAT,
  monthAbbreviations
} from "~community/common/constants/timeConstants";
import {
  OptionType,
  TimeOfDayType,
  TimeZoneOption,
  TranslatorFunctionType
} from "~community/common/types/CommonTypes";

export const formatDateToISOString = (date: Date) => {
  return date.toISOString().split("T")[0];
};

export const formatDateToISO = (date: string): string => {
  const formattedDate = convertDateToFormat(
    new Date(date),
    LONG_DATE_TIME_FORMAT
  );
  return formattedDate.split("T")[0];
};

export const getDateFromTimeStamp = (timestamp: string): string => {
  return timestamp.split("T")[0];
};

export const getPreviousDayFormatted = (timestamp: string): string => {
  return DateTime.fromISO(getDateFromTimeStamp(timestamp))
    .minus({ days: 1 })
    .toFormat(LONG_DATE_TIME_FORMAT);
};

export const getOrdinalIndicator = (day: number) => {
  if (day === 1 || day === 21 || day === 31) {
    return "st";
  } else if (day === 2 || day === 22) {
    return "nd";
  } else if (day === 3 || day === 23) {
    return "rd";
  } else {
    return "th";
  }
};

export const formatDateWithOrdinalIndicator = (date: Date) => {
  const luxonDate = DateTime.fromJSDate(date);
  const day = luxonDate.day;
  const month = luxonDate.toFormat("LLL");
  const year = luxonDate.year;
  const ordinalIndicator = getOrdinalIndicator(day);

  return `${day}${ordinalIndicator} ${month} ${year}`;
};

export const formatDateTimeWithOrdinalIndicator = (dateTime: DateTime) => {
  const day = dateTime.day;
  const month = dateTime.toFormat("LLL");
  const year = dateTime.year;
  const ordinalIndicator = getOrdinalIndicator(day);

  return `${day}${ordinalIndicator} ${month} ${year}`;
};

export const formatDateTimeWithOrdinalIndicatorWithoutYear = (
  dateTime: DateTime
) => {
  const day = dateTime.day;
  const month = dateTime.toFormat("LLL");
  const ordinalIndicator = getOrdinalIndicator(day);

  return `${day}${ordinalIndicator} ${month}`;
};

export const formatDayWithOrdinalIndicator = (dateTime: DateTime) => {
  const day = dateTime.day;
  const ordinalIndicator = getOrdinalIndicator(day);

  return `${day}${ordinalIndicator}`;
};

export const formatDateWithOrdinalSuffix = (isoDateString: string): string => {
  const date = DateTime.fromISO(isoDateString);
  if (!date.isValid) return "Invalid date";

  const day = date.day;
  const monthAbbreviation = date.toFormat("MMM");
  const year = date.year;

  let ordinalSuffix = "th";
  if (day % 10 === 1 && day !== 11) ordinalSuffix = "st";
  else if (day % 10 === 2 && day !== 12) ordinalSuffix = "nd";
  else if (day % 10 === 3 && day !== 13) ordinalSuffix = "rd";

  return `${day}${ordinalSuffix} ${monthAbbreviation} ${year}`;
};

export const getLocalDate = (date: Date | string): string => {
  if (typeof date === "string")
    return DateTime.fromISO(date).toISODate() as string;
  return convertDateToFormat(date, DATE_FORMAT);
};

export const convertDateToFormat = (date: Date, format: string): string =>
  DateTime.fromJSDate(date).toFormat(format);

export const generateTimeArray = () => {
  const timeArray = [];
  let currentTime = new Date();
  currentTime.setHours(0, 0, 0, 0);

  const endTime = new Date();
  endTime.setHours(23, 45, 0, 0);

  while (currentTime <= endTime) {
    const label = currentTime.toLocaleTimeString("en-US", {
      hour: "2-digit",
      minute: "2-digit",
      hour12: true
    });
    const value = currentTime.toTimeString().split(" ")[0];
    timeArray.push({ label, value });

    currentTime = new Date(currentTime.getTime() + 15 * 60 * 1000);
  }

  return timeArray;
};

export const getAdjacentYearsWithCurrent = () => {
  const now = DateTime.now();
  const year = now.year - 1;
  return Array.from({ length: 3 }, (_, index) => {
    const value = (year + index).toString();
    return { label: value, value };
  });
};

export const currentYear = new Date().getFullYear();

export const nextYear = new Date().getFullYear() + 1;

export const options: OptionType[] = [
  { id: 1, name: currentYear.toString() },
  { id: 2, name: (currentYear + 1).toString() }
];

export const getStandardDate = (date: string): string | undefined => {
  if (date !== "" && date !== undefined)
    return `${getFormattedDate(date)} ${getFormattedMonth(
      date,
      "short"
    )} ${getFormattedYear(date)} `;
};

export const getFormattedDate = (date: string): string => {
  const dateIOS = DateTime.fromISO(date);
  const day = dateIOS.toLocaleString({ day: "numeric" });

  switch (Number(day)) {
    case 1:
    case 21:
    case 31:
      return `${day}st`;
    case 2:
    case 22:
      return `${day}nd`;
    case 3:
    case 23:
      return `${day}rd`;
    default:
      return `${day}th`;
  }
};

export const getFormattedMonth = (
  date: string,
  format: "short" | "long" = "short"
): string => {
  return DateTime.fromISO(date).toLocaleString({ month: format });
};

export const getFormattedYear = (date: string): string => {
  return DateTime.fromISO(date).toLocaleString({ year: "numeric" });
};

export const convertDateToUTC = (date: string) => {
  return DateTime.fromISO(date, { zone: "UTC" }).toISO();
};

// Treats the ISO string as UTC (even without Z) and converts it to the browser's local timezone.
// Use this when the backend stores UTC datetimes but strips the Z suffix.
export const convertUTCStringToLocalDateTime = (
  isoString: string
): DateTime => {
  return DateTime.fromISO(isoString, { zone: "UTC" }).setZone("local");
};

export const isValidZone = (zone: string | null | undefined): zone is string =>
  !!zone && IANAZone.isValidZone(zone);

export const parseInstant = (isoInstant: string): DateTime =>
  DateTime.fromISO(isoInstant, { zone: "utc" });

export const instantInZone = (
  isoInstant: string,
  zone: string | undefined
): DateTime => {
  const parsed = parseInstant(isoInstant);
  const zoned = zone ? parsed.setZone(zone) : parsed.toLocal();
  return zoned.isValid ? zoned : parsed.toLocal();
};

export const nowInZone = (zone: string | undefined): DateTime => {
  const zoned = zone ? DateTime.now().setZone(zone) : DateTime.local();
  return zoned.isValid ? zoned : DateTime.local();
};

export const isOverdue = (dueAt: string, zone?: string): boolean =>
  instantInZone(dueAt, zone).startOf("day") < nowInZone(zone).startOf("day");

export const isDueToday = (dueAt: string, zone?: string): boolean =>
  instantInZone(dueAt, zone).hasSame(nowInZone(zone), "day");

export const currentDateIn = (zone: string | undefined): string =>
  nowInZone(zone).toFormat(DATE_FORMAT);

export const pickedDayToInstant = (
  pickedDay: Date,
  zone: string | undefined
): string | null =>
  DateTime.fromObject(
    {
      year: pickedDay.getFullYear(),
      month: pickedDay.getMonth() + 1,
      day: pickedDay.getDate()
    },
    { zone: isValidZone(zone) ? zone : "local" }
  )
    .toUTC()
    .toISO();

export const instantToPickedDay = (
  isoInstant: string,
  zone: string | undefined
): Date => {
  const zoned = instantInZone(isoInstant, zone);
  return new Date(zoned.year, zoned.month - 1, zoned.day);
};

export const calendarDayStartMillis = (
  date: string,
  zone: string | undefined
): number =>
  DateTime.fromISO(date, { zone: isValidZone(zone) ? zone : "local" })
    .startOf("day")
    .toMillis();

export const calendarDayEndMillis = (date: string, zone?: string): number =>
  DateTime.fromISO(date, { zone: isValidZone(zone) ? zone : "local" })
    .endOf("day")
    .toMillis();

export const getDateRangeMillis = (
  startDate: string,
  endDate: string,
  zone?: string
): { startTime: number | null; endTime: number | null } => {
  if (!startDate && !endDate) return { startTime: null, endTime: null };
  const { startDateOfYear, endDateOfYear } = getStartAndEndOfYear(
    DATE_FORMAT,
    zone
  );
  return {
    startTime: calendarDayStartMillis(startDate || startDateOfYear, zone),
    endTime: calendarDayEndMillis(endDate || endDateOfYear, zone)
  };
};

export const readsSameWallClock = (
  zone: string,
  otherZone: string
): boolean => {
  const yearStart = DateTime.now().startOf("year");
  return [yearStart, yearStart.plus({ months: HALF_YEAR_IN_MONTHS })].every(
    (instant) =>
      instant.setZone(zone).offset === instant.setZone(otherZone).offset
  );
};

export const millisUntilTodayAt = (
  time: TimeOfDayType,
  zone: string | undefined
): number | undefined => {
  const now = nowInZone(zone);
  const target = now.set({ ...time, millisecond: 0 });
  const remaining = target.diff(now).toMillis();

  return remaining > 0 ? remaining : undefined;
};

export const formatInstant = (
  isoInstant: string | null | undefined,
  zone: string | undefined,
  format: string = MEDIUM_DATE_TIME_FORMAT
): string => {
  if (!isoInstant) return "";

  const zoned = instantInZone(isoInstant, zone);
  return zoned.isValid ? zoned.toFormat(format) : "";
};

export const parseTimestampToDate = (timestamp: string): Date => {
  return new Date(timestamp);
};

export function getStartAndEndOfYear(
  format: string,
  zone?: string
): {
  startDateOfYear: string;
  endDateOfYear: string;
};
export function getStartAndEndOfYear(): {
  startDateOfYear: DateTime;
  endDateOfYear: DateTime;
};
export function getStartAndEndOfYear(
  format?: string,
  zone?: string
): {
  startDateOfYear: string | DateTime;
  endDateOfYear: string | DateTime;
} {
  const now = nowInZone(zone);
  const startOfYear = now.startOf("year");
  const endOfYear = now.endOf("year");
  if (format) {
    return {
      startDateOfYear: startOfYear.toFormat(format),
      endDateOfYear: endOfYear.toFormat(format)
    };
  } else {
    return {
      startDateOfYear: startOfYear,
      endDateOfYear: endOfYear
    };
  }
}

export const getFirstDateOfYear = (year: number) => {
  return DateTime.fromObject({ year, month: 1, day: 1 }).startOf("day");
};

export const getStartAndEndOfCurrentWeek = () => {
  const startOfWeek = DateTime.local().startOf("week").toJSDate();
  const endOfWeek = DateTime.local()
    .endOf("week")
    .minus({ hours: 23, minutes: 59, seconds: 59, milliseconds: 999 })
    .toJSDate();
  return { startOfWeek, endOfWeek };
};

export const getStartAndEndOfCurrentMonth = () => {
  const currentMonth = DateTime.local();
  const startOfMonth = currentMonth.startOf("month").toJSDate();
  const endOfMonth = currentMonth
    .endOf("month")
    .minus({ hours: 23, minutes: 59, seconds: 59, milliseconds: 999 })
    .toJSDate();
  return { startOfMonth, endOfMonth };
};

export const isDateGraterThanToday = (date: string) => {
  const today = DateTime.local().startOf("day");
  const dateToCompare = DateTime.fromISO(date);
  return dateToCompare > today;
};

export const getMinDateOfYear = (year?: number) => {
  return DateTime.fromObject({
    year: year ?? DateTime.local().year,
    month: 1,
    day: 1
  });
};

export const getMaxDateOfYear = (year?: number) => {
  return DateTime.fromObject({
    year: year ?? DateTime.local().year,
    month: 12,
    day: 31
  });
};

export const getTimeElapsedSinceDate = (startDate: string) => {
  const starts = DateTime.fromISO(startDate);
  const ends = DateTime.now();

  if (ends < starts) {
    return "0y 0m 0d";
  }

  const diff = ends.diff(starts, ["years", "months", "days"]);
  return `${Math.round(diff.years)}y ${Math.round(diff.months)}m ${Math.round(diff.days)}d`;
};

export const convertDateToDateTime = (date: Date): DateTime => {
  return DateTime.fromJSDate(date);
};

export const convertDateTimeToDate = (dateTime: DateTime): Date => {
  return dateTime.toJSDate();
};

export const isDateTimeSimilar = (
  dateOne: DateTime,
  dateTwo: DateTime
): boolean => {
  return dateOne.hasSame(dateTwo, "day");
};

export const getTimeOffset = () => {
  const now = DateTime.now();
  const offsetMinutes = now.offset;
  const hours = Math.floor(Math.abs(offsetMinutes) / 60);
  const minutes = Math.abs(offsetMinutes) % 60;
  const sign = offsetMinutes < 0 ? "-" : "+";
  const offsetString = `${sign}${hours?.toString()?.padStart(2, "0")}:${minutes
    ?.toString()
    ?.padStart(2, "0")}`;
  return offsetString;
};

export const addHours = (
  initialTime: string,
  format: string,
  hours: number
) => {
  let dateTime = DateTime.fromFormat(initialTime, "HH:mm");
  dateTime = dateTime.plus({ hours });
  return dateTime.toFormat(format);
};

export const getCurrentMonth = (): number => {
  return DateTime.local().month;
};

export const getMonthName = (monthNumber: number) => {
  const dt = DateTime.local(2000, monthNumber, 1);
  const monthName = dt.toLocaleString({ month: "long" });
  return monthName;
};

export const getYearStartAndEndDates = (year: number) => {
  const startDate = DateTime.fromObject({ year, month: 1, day: 1 });
  const endDate = startDate.endOf("year");
  return {
    start: startDate.toISODate(),
    end: endDate.toISODate()
  };
};

export const convertToYYYYMMDDFromDate = (date: Date) => {
  if (date) {
    return DateTime.fromJSDate(new Date(date)).toFormat("yyyy-MM-dd");
  }
  return "";
};

export const convertToYYYYMMDDFromDateTime = (dateTime: DateTime) => {
  if (dateTime) {
    return dateTime.toFormat("yyyy-MM-dd");
  }
  return "";
};

export const convertYYYYMMDDToDateTime = (dateString: string): DateTime => {
  return DateTime.fromFormat(dateString, "yyyy-MM-dd");
};

export const getMonthStartAndEndDates = (month: number) => {
  const startDate = DateTime.local(DateTime.now().year, month, 1).startOf(
    "month"
  );

  const endDate = startDate.endOf("month");

  return {
    start: startDate.toFormat("yyyy-MM-dd"),
    end: endDate.toFormat("yyyy-MM-dd")
  };
};

export const getMonthAndSelectedDatesRange = (
  month: number,
  selectedDates: DateTime[]
) => {
  const { start, end } = getMonthStartAndEndDates(month);
  if (!selectedDates[0]) return { start, end };

  const monthStart = DateTime.fromISO(start);
  const monthEnd = DateTime.fromISO(end);

  return {
    start: DateTime.min(monthStart, ...selectedDates).toFormat("yyyy-MM-dd"),
    end: DateTime.max(monthEnd, ...selectedDates).toFormat("yyyy-MM-dd")
  };
};

export const getRelativeDates = () => {
  const now = DateTime.now();
  return {
    today: now.toFormat(DATE_FORMAT),
    yesterday: now.minus({ days: 1 }).toFormat(DATE_FORMAT),
    tomorrow: now.plus({ days: 1 }).toFormat(DATE_FORMAT)
  };
};

export const getDayDifference = (from: DateTime, to: DateTime): number => {
  return to.startOf("day").diff(from.startOf("day"), "days").days;
};

/**
 * Parses a date string with the current year and converts it to a DateTime object.
 * The input date string should contain a day and a month, separated by a space.
 * The month should be in a three-letter format (e.g., "Jan", "Feb").
 * The function normalizes the input string by removing non-alphanumeric characters
 * and converting it to uppercase.
 *
 * @param dateString - The date string to parse and convert.
 * @returns A DateTime object representing the parsed date with the current year,
 * or an invalid DateTime object if the input string is invalid.
 */
export function parseStringWithCurrentYearAndConvertToDateTime(
  dateString: string
): DateTime {
  if (!dateString) {
    return DateTime.invalid("Invalid date string");
  }

  const normalizedString = dateString
    .replace(/[^A-Za-z0-9\s]/g, "")
    .toUpperCase();

  const [day, month] = normalizedString.split(" ");

  if (!day || !month) {
    return DateTime.invalid("Invalid date string");
  }

  const parsedDay = parseInt(day, 10);
  const parsedMonth = DateTime.fromFormat(month, "LLL").month;

  if (isNaN(parsedDay) || parsedMonth === 0) {
    return DateTime.invalid("Invalid date string");
  }

  return DateTime.now().set({
    year: DateTime.now().year,
    month: parsedMonth,
    day: parsedDay,
    hour: 0,
    minute: 0,
    second: 0,
    millisecond: 0
  });
}

export const getStartAndEndDateOfTheMonth = () => {
  const startDate = DateTime.now().startOf("month").toFormat(DATE_FORMAT);
  const endDate = DateTime.now().endOf("month").toFormat(DATE_FORMAT);
  return {
    start: startDate,
    end: endDate
  };
};

export const getDateForPeriod = (
  periodType: "day" | "week" | "month" | "year",
  type: "start" | "end"
) => {
  if (type === "start") {
    return DateTime.now().startOf(periodType).toISODate() || "";
  } else {
    return DateTime.now().endOf(periodType).toISODate() || "";
  }
};

export const getAsDaysString = (input: string | number) => {
  const number = typeof input === "number" ? input : parseFloat(input);
  if (number <= 0 || Number.isNaN(number)) {
    throw new Error("Input is not a valid number greater than 0");
  }

  return `${number} ${number > 0 && number <= 1 ? "Day" : "Days"}`;
};

export const getRecentYearsInStrings = () => {
  const currentYear = DateTime.local().year;
  const nextYear = currentYear + 1;

  return [
    {
      label: currentYear.toString(),
      value: currentYear.toString()
    },
    {
      label: nextYear.toString(),
      value: nextYear.toString()
    }
  ];
};

export const getCurrentAndNextYear = () => {
  const now = DateTime.now();
  const year = now.year;
  return Array.from({ length: 2 }, (_, index) => {
    const value = (year + index).toString();
    return { label: value, value };
  });
};

export const calculateMinMonth = (
  isPhoneScreen: boolean,
  isTabScreen: boolean,
  min: number
) => {
  if (isPhoneScreen) {
    return min;
  } else if (isTabScreen) {
    return min - 3 < 0 ? 0 : min - 3;
  } else {
    return 0;
  }
};

export const calculateMaxMonth = (
  isPhoneScreen: boolean,
  isTabScreen: boolean,
  max: number
) => {
  if (isPhoneScreen) {
    return max;
  } else if (isTabScreen) {
    return max + 3 > monthAbbreviations?.length - 1
      ? monthAbbreviations?.length - 1
      : max + 3;
  } else {
    return monthAbbreviations?.length - 1;
  }
};

export const formatDateRange = (
  startDate: Date,
  endDate: Date,
  smallScreen: boolean,
  duration: number
): string => {
  const start = DateTime.fromJSDate(startDate);
  const end = DateTime.fromJSDate(endDate);

  if (duration <= 1) {
    return `${start.day}${getOrdinalIndicator(start.day)} ${start.toFormat("LLL")} ${start.year}`;
  }

  const startFormat = `${start.day}${getOrdinalIndicator(start.day)} ${start.toFormat("LLL")}`;
  const endFormat = `${end.day}${getOrdinalIndicator(end.day)} ${end.toFormat("LLL")}`;

  if (smallScreen) {
    return `${startFormat} to ${endFormat}`;
  }

  if (start.year === end.year) {
    return `${startFormat} to ${endFormat} ${start.year}`;
  }

  return `${startFormat} ${start.year} to ${endFormat} ${end.year}`;
};

export const generateTimezoneList = (): TimeZoneOption[] => {
  const date = new Date();

  const timezones = Intl.supportedValuesOf("timeZone");

  const options = timezones
    .map((timezone) => {
      try {
        const formatter = new Intl.DateTimeFormat("en-US", {
          timeZone: timezone,
          timeZoneName: "longOffset",
          hour12: false,
          hour: "numeric"
        });

        const formattedOffset =
          formatter
            .format(date)
            .split(" ")
            .pop()
            ?.replace("GMT", "")
            .replace(":00", "") || "+0";

        return {
          label: `(GMT${formattedOffset}) ${timezone}`,
          value: timezone
        };
      } catch (e) {
        return null;
      }
    })
    .filter(Boolean) as TimeZoneOption[];

  return options.sort((a, b) => {
    const offsetA = a.label.match(/GMT([+-]\d+)/)?.[1] || "0";
    const offsetB = b.label.match(/GMT([+-]\d+)/)?.[1] || "0";
    return parseInt(offsetA) - parseInt(offsetB);
  });
};

export const generateTimeZoneDictionary = (
  timeZones: TimeZoneOption[]
): Record<string, string> =>
  timeZones.reduce<Record<string, string>>((acc, timeZone) => {
    acc[timeZone.value] = timeZone.label;
    return acc;
  }, {});

export const getTimeZoneLabel = (
  dictionary: Record<string, string>,
  timeZone: string
): string =>
  Object.hasOwn(dictionary, timeZone) ? dictionary[timeZone] : timeZone;

// example: Input - 2024-12-02T14:10:00.036411
// example: Output - after Today at 2:10 PM
export const fromDateToRelativeTime = (
  date: string,
  translateText: TranslatorFunctionType,
  language: string,
  zone: string | undefined
): string => {
  const dateTime = instantInZone(date, zone).setLocale(language);
  const relativeCalendar = dateTime ? dateTime.toRelativeCalendar() : "";
  const str: string = `${relativeCalendar ? relativeCalendar.toString() : "Unknown date"} at ${dateTime.toFormat("h:mm a")}`;
  const strArray = str.split(" ");
  const firstWord = strArray[0].charAt(0).toUpperCase() + strArray[0].slice(1);
  strArray.shift();
  strArray.unshift(firstWord);
  return strArray.join(" ");
};

export const getCurrentWeekNumber = () => {
  return DateTime.now().weekNumber;
};

// Example: "2024-03-05" → "5th March 2024"
export const formatISODateWithSuffix = (isoString: string): string => {
  const date = DateTime.fromISO(isoString, { zone: "utc" });
  const day = date.day;
  const suffix = getDaySuffix(day);

  return `${day}${suffix} ${date.toFormat("MMMM yyyy")}`;
};

// Example (in a local timezone ahead of UTC): "2024-03-05T23:00:00Z" → "6th March 2024"
export const formatISODateWithSuffixLocal = (isoString: string): string => {
  const date = DateTime.fromISO(isoString, { zone: "utc" }).setZone("local");
  const day = date.day;
  const suffix = getDaySuffix(day);

  return `${day}${suffix} ${date.toFormat("MMMM yyyy")}`;
};

export const formatInstantWithSuffix = (
  isoInstant: string,
  zone: string | undefined
): string => {
  const date = instantInZone(isoInstant, zone);
  const day = date.day;

  return `${day}${getDaySuffix(day)} ${date.toFormat("MMMM yyyy")}`;
};

// Example: "2024-03-05" → "March 2024"
export const formatISODateToMonthYear = (
  isoString: string,
  zone: string | undefined
): string => {
  if (isoString !== "") {
    const date = instantInZone(isoString, zone);

    return `${date.toFormat("MMMM")} ${date.year}`;
  }

  return "";
};

const getDaySuffix = (day: number): string => {
  if (day > 3 && day < 21) return "th";
  switch (day % 10) {
    case 1:
      return "st";
    case 2:
      return "nd";
    case 3:
      return "rd";
    default:
      return "th";
  }
};

export const getAllMonthsAsString = (
  format: "short" | "long" = "short",
  language: string = "en"
): string[] => {
  const months = [];
  for (let i = 1; i <= 12; i++) {
    const dateTime = DateTime.fromObject({ month: i }).setLocale(language);
    months.push(dateTime.toFormat(format === "short" ? "LLL" : "MMMM"));
  }
  return months;
};

export const formatTimestampWithTime = (timestamp: string): string => {
  const dateTime = DateTime.fromISO(timestamp);
  if (!dateTime.isValid) return "Invalid date";

  const day = dateTime.day;
  let ordinalSuffix = "th";
  if (day % 10 === 1 && day !== 11) ordinalSuffix = "st";
  else if (day % 10 === 2 && day !== 12) ordinalSuffix = "nd";
  else if (day % 10 === 3 && day !== 13) ordinalSuffix = "rd";

  return `${day}${ordinalSuffix} ${dateTime.toFormat("MMM yyyy HH:mm a")}`;
};

export const formatDateByTemplate = (date: Date, rawFormat: string): string => {
  const format = rawFormat.replace(/_/g, "/");

  const yyyy = date.getFullYear().toString();
  const mm = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");

  return format.replace(/YYYY/g, yyyy).replace(/MM/g, mm).replace(/DD/g, dd);
};

export const isPastYear = (year: number): boolean => {
  return year < DateTime.local().year;
};

export const getLocaleDateString = (date: Date) => {
  return date.toLocaleDateString("en-US", {
    year: "numeric",
    month: "long",
    day: "numeric"
  });
};

export const convertDateRangeArrayToDateRange = (
  dates: string[]
): DateRange | undefined => {
  const [from, to] = dates;
  if (!(from || to)) return undefined;
  const toDate = (value: string) => {
    if (value) return convertYYYYMMDDToDateTime(value).toJSDate();
  };
  return { from: toDate(from), to: toDate(to) };
};

export const convertDateRangeToDateRangeArray = (
  range?: DateRange
): string[] => [
  range?.from ? convertDateToFormat(range.from, DATE_FORMAT) : "",
  range?.to ? convertDateToFormat(range.to, DATE_FORMAT) : ""
];

export const clampToCurrentYear = (
  range?: DateRange
): DateRange | undefined => {
  if (!range) return range;
  const yearStart = getFirstDateOfYear(new Date().getFullYear()).toJSDate();
  const clamp = (date?: Date) => (date && date < yearStart ? yearStart : date);
  return { from: clamp(range.from), to: clamp(range.to) };
};
