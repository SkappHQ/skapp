import {
  DailyLogType,
  TimeRecordDataResponseType
} from "~community/attendance/types/timeSheetTypes";
import {
  HYPHEN,
  UNDERSCORE
} from "~community/common/constants/stringConstants";
import { ManagerTeamType } from "~community/common/types/CommonTypes";
import { createCSV, toCsvRow } from "~community/common/utils/bulkUploadUtils";
import { concatStrings } from "~community/common/utils/commonUtil";
import {
  convertDateToFormat,
  getStartAndEndOfYear,
  isDateGraterThanToday
} from "~community/common/utils/dateTimeUtils";
import { TeamType } from "~community/people/types/TeamTypes";

import { convertTo24HourByDateString } from "./TimeUtils";

export const buildTimesheetCsvFileName = (
  prefix: string,
  startDate: string,
  endDate: string,
  teamName?: string
): string => {
  const dateRange = concatStrings([startDate, endDate], HYPHEN);
  const segments = teamName
    ? [prefix, teamName, dateRange]
    : [prefix, dateRange];
  return concatStrings(segments, UNDERSCORE);
};

export const getTeamNameById = (
  teamId: number | string,
  allTeams?: TeamType[],
  managerTeams?: ManagerTeamType[]
): string => {
  const teamIdValue = teamId.toString();
  return (
    allTeams?.find((team) => team.teamId.toString() === teamIdValue)
      ?.teamName ??
    managerTeams?.find((team) => team.teamId.toString() === teamIdValue)
      ?.teamName ??
    ""
  );
};

export const downloadManagerTimesheetCsv = (
  recordData: TimeRecordDataResponseType,
  fileNamePrefix: string,
  startTime: string,
  endTime: string,
  teamName?: string
) => {
  const { startDateOfYear, endDateOfYear } = getStartAndEndOfYear("yyyy-MM-dd");
  const periodStart = startTime || startDateOfYear;
  const periodEnd = endTime || endDateOfYear;
  const stream = new ReadableStream({
    start(controller) {
      if (teamName) {
        controller.enqueue(`Timesheet of ${teamName}\n`);
      } else {
        controller.enqueue(`Timesheet of all assigned employees \n`);
      }
      controller.enqueue(
        `For the period from ${convertDateToFormat(
          new Date(periodStart),
          "dd/MM/yyyy"
        )} to ${convertDateToFormat(new Date(periodEnd), "dd/MM/yyyy")}\n`
      );
      controller.enqueue("\n");
      controller.enqueue("\n");
      let headerDateString = "";
      recordData?.headerList?.forEach((header) => {
        const formattedDate = convertDateToFormat(
          new Date(header?.headerDateObject),
          "dd/MM/yyyy"
        );
        headerDateString = headerDateString + formattedDate + ",";
      });
      headerDateString = headerDateString.slice(0, -1);
      const headerString =
        "NAME,JOB FAMILY,JOB ROLE," + headerDateString + "\n";
      controller.enqueue(headerString);
      for (const item of recordData?.items || []) {
        const { employee, timeRecords } = item;
        const jobFamilyName = employee?.jobFamily?.name;
        const jobTitleName = employee?.jobTitle?.name;
        const jobFamilyCell = jobFamilyName
          ? toCsvRow([jobFamilyName])
          : HYPHEN;
        const jobTitleCell = jobTitleName ? toCsvRow([jobTitleName]) : HYPHEN;
        const employeeDetailsString = `${employee?.employee?.firstName} ${employee?.employee?.lastName},${jobFamilyCell},${jobTitleCell},`;
        let workedHoursString = "";
        timeRecords?.forEach((record) => {
          workedHoursString =
            workedHoursString +
            (isDateGraterThanToday(record?.date)
              ? "-,"
              : record?.workedHours.toFixed(2).toString() + ",");
        });
        workedHoursString = workedHoursString.slice(0, -1);
        const rowString = employeeDetailsString + workedHoursString + "\n";
        controller.enqueue(rowString);
      }
      controller.close();
    }
  });
  createCSV(
    stream,
    buildTimesheetCsvFileName(fileNamePrefix, periodStart, periodEnd, teamName)
  );
};

export const downloadEmployeeDailyLogCsv = (
  dailyLogData: DailyLogType[],
  employeeName: string,
  startTime: string,
  endTime: string,
  fileName: string
) => {
  const stream = new ReadableStream({
    start(controller) {
      controller.enqueue(`Timesheet of ${employeeName}\n`);
      controller.enqueue(
        `For the period from ${convertDateToFormat(
          new Date(startTime),
          "dd/MM/yyyy"
        )} to ${convertDateToFormat(new Date(endTime), "dd/MM/yyyy")}\n`
      );
      controller.enqueue("\n");
      controller.enqueue("\n");
      controller.enqueue("DATE,CLOCK IN,CLOCK OUT,WORKED HOURS,BREAK HOURS\n");
      for (const item of dailyLogData) {
        const { date, workedHours, breakHours, timeSlots } = item;

        const row = `${convertDateToFormat(new Date(date), "dd/MM/yyyy")},${
          timeSlots[0]?.startTime
            ? convertTo24HourByDateString(timeSlots[0]?.startTime)
            : "-"
        },${
          timeSlots[timeSlots?.length - 1]?.endTime
            ? convertTo24HourByDateString(
                timeSlots[timeSlots?.length - 1]?.endTime
              )
            : "-"
        },${workedHours === 0 ? "-" : workedHours.toFixed(2)},${breakHours === 0 ? "-" : breakHours?.toFixed(2)}\n`;
        controller.enqueue(row);
      }
      controller.close();
    }
  });
  createCSV(stream, fileName);
};
