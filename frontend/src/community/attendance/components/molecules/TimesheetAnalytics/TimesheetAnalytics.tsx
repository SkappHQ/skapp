import { Stack } from "@mui/material";
import { type Theme, useTheme } from "@mui/material/styles";
import { LeaveIcon, TimesheetIcon } from "@skapp/skapp-ui";
import { JSX, useState } from "react";

import { TimesheetAnalyticsTabTypes } from "~community/attendance/enums/timesheetEnums";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import { TimeRecordDataResponseType } from "~community/attendance/types/timeSheetTypes";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  useGetAllManagerTeams,
  useGetAllTeams
} from "~community/people/api/TeamApi";

import EmployeeTimeRecordsTable from "../EmployeeTimeRecordsTable/EmployeeTimeRecordsTable";
import TimeSheetFilters from "../TimeSheetFilters/TimeSheetFilters";
import TimesheetStatCard from "../TimesheetStatCard/TimesheetStatCard";

interface Props {
  recordData: TimeRecordDataResponseType;
  workSummaryData?: Record<string, string>;
  isManager?: boolean;
  isRecordLoading?: boolean;
  isTeamSelectionAvailable?: boolean;
  selectedTeamName?: string;
}

const TimesheetAnalytics = ({
  recordData,
  workSummaryData,
  isManager,
  isRecordLoading,
  isTeamSelectionAvailable,
  selectedTeamName
}: Props): JSX.Element => {
  const translateText = useTranslator("attendanceModule", "timesheet");
  const theme: Theme = useTheme();
  const selectedTeamId = useAttendanceStore(
    (state) => state.timesheetAnalyticsParams.teamId
  );
  const { data: allTeams } = useGetAllTeams();
  const { data: managerTeamsData } = useGetAllManagerTeams();

  const selectedTeamIdValue = selectedTeamId.toString();
  const filteredTeamName =
    allTeams?.find((team) => team.teamId.toString() === selectedTeamIdValue)
      ?.teamName ??
    managerTeamsData?.managerTeams?.find(
      (team) => team.teamId.toString() === selectedTeamIdValue
    )?.teamName;

  const [selectedTab, setSelectedTab] = useState(
    TimesheetAnalyticsTabTypes.WEEK
  );

  return (
    <>
      <TimeSheetFilters
        selectedTab={selectedTab}
        setSelectedTab={setSelectedTab}
        isTeamSelectionAvailable={isManager && isTeamSelectionAvailable}
        containerStyles={{
          marginBottom: isManager ? "" : "1.5rem"
        }}
      />
      {isManager && (
        <Stack
          flexDirection={"row"}
          justifyContent={"space-between"}
          alignItems={"center"}
          gap={"1.5rem"}
          paddingY={"1.5rem"}
        >
          <TimesheetStatCard
            title={translateText(["workedHoursKpiLabel"])}
            time={workSummaryData?.workedHours as string}
            icon={<TimesheetIcon color={theme.palette.secondary.dark} />}
          />
          <TimesheetStatCard
            title={translateText(["breakHoursKpiLabel"])}
            time={workSummaryData?.breakHours as string}
            icon={
              <LeaveIcon
                width={16}
                height={16}
                color={theme.palette.secondary.dark}
              />
            }
          />
        </Stack>
      )}
      <EmployeeTimeRecordsTable
        recordData={recordData}
        isRecordLoading={isRecordLoading}
        teamName={filteredTeamName ?? selectedTeamName}
      />
    </>
  );
};

export default TimesheetAnalytics;
