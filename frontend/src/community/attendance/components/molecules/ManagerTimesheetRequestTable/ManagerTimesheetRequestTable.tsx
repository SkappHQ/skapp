import { Box, CircularProgress, IconButton, Typography } from "@mui/material";
import { type Theme, useTheme } from "@mui/material/styles";
import { Badge, ButtonV2, Tooltip } from "@skapp/skapp-ui";
import { useRouter } from "next/navigation";
import { FC, JSX } from "react";

import { useCancelTimeRequest } from "~community/attendance/api/AttendanceEmployeeApi";
import { DEFAULT_TOTAL_HOURS } from "~community/attendance/constants/constants";
import {
  TimeSheetRequestStates,
  TimeSheetRequestTypes
} from "~community/attendance/enums/timesheetEnums";
import { useTimesheetRequestFilterState } from "~community/attendance/hooks/useTimesheetRequestFilterState";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import {
  TimeRequestDataResponseType,
  TimeRequestDataType
} from "~community/attendance/types/timeSheetTypes";
import { formatDuration } from "~community/attendance/utils/TimeUtils";
import CheckIcon from "~community/common/assets/Icons/CheckIcon";
import CloseIcon from "~community/common/assets/Icons/CloseIcon";
import RightArrowIcon from "~community/common/assets/Icons/RightArrowIcon";
import Icon from "~community/common/components/atoms/Icon/Icon";
import AvatarChip from "~community/common/components/molecules/AvatarChip/AvatarChip";
import KebabMenu from "~community/common/components/molecules/KebabMenu/KebabMenu";
import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow,
  TableViewFilterContentArgs
} from "~community/common/components/organisms/TableView/types";
import ROUTES from "~community/common/constants/routes";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { IconName } from "~community/common/types/IconTypes";
import { pascalCaseFormatter } from "~community/common/utils/commonUtil";
import { formatDateWithOrdinalIndicator } from "~community/common/utils/dateTimeUtils";

import TimesheetRequestFilterBody from "../TimesheetRequestFilterBody/TimesheetRequestFilterBody";
import styles from "./styles";

interface Props {
  requestData?: TimeRequestDataResponseType;
  isRequestLoading?: boolean;
  totalHours?: number;
  hasFullList?: boolean;
  approveTimesheetRequest: (timeRequestId: number) => void;
  declineTimesheetRequest: (timeRequestId: number) => void;
  isApproveDenyLoading?: boolean;
  pendingTimeRequestId?: number | null;
  pendingRequestAction?: TimeSheetRequestStates;
  tableName: TableNames;
}

const ManagerTimesheetRequestTable: FC<Props> = ({
  requestData,
  isRequestLoading,
  totalHours = DEFAULT_TOTAL_HOURS,
  hasFullList = false,
  approveTimesheetRequest,
  declineTimesheetRequest,
  isApproveDenyLoading,
  pendingTimeRequestId,
  pendingRequestAction,
  tableName
}) => {
  const theme: Theme = useTheme();
  const { setToastMessage } = useToast();
  const translateText = useTranslator("attendanceModule", "timesheet");
  const translateAria = useTranslator(
    "attendanceAria",
    "timesheet",
    "timeEntryRequestTable"
  );
  const classes = styles(theme);
  const router = useRouter();

  const {
    timesheetRequestParams,
    setTimesheetRequestPagination,
    resetTimesheetRequestParams
  } = useAttendanceStore((state) => state);

  const { filterCount } = useTimesheetRequestFilterState(true, hasFullList);

  const isRequestActionPending = (
    timeRequestId: number,
    action: TimeSheetRequestStates
  ): boolean =>
    Boolean(isApproveDenyLoading) &&
    pendingTimeRequestId === timeRequestId &&
    pendingRequestAction === action;

  const onSuccess = () => {
    setToastMessage({
      open: true,
      title: translateText(["cancelSuccessTitle"]),
      description: translateText(["cancelSuccessDes"]),
      toastType: ToastType.SUCCESS
    });
  };

  const tableData = hasFullList
    ? requestData?.items
    : requestData?.items.filter(
        (item) => item.status === TimeSheetRequestStates.PENDING
      );

  const onError = () => {
    setToastMessage({
      open: true,
      title: translateText(["cancelFailTitle"]),
      description: translateText(["cancelFailDes"]),
      toastType: ToastType.ERROR
    });
  };

  const handlePageChange = (page: number) => {
    setTimesheetRequestPagination(page + 1);
  };

  const renderFilterContent = ({ onClose }: TableViewFilterContentArgs) => (
    <TimesheetRequestFilterBody isManager onClose={onClose} />
  );

  const getKebabMenuOptions = (timeRequestId: number) => [
    {
      id: timeRequestId,
      text: translateText(["cancelBtnTxt"]),
      icon: <Icon name={IconName.CLOSE_ICON} />,
      onClickHandler: () => {
        cancelMutate({
          id: timeRequestId,
          status: TimeSheetRequestStates?.PENDING
        });
      },
      isDisabled: false
    }
  ];

  const { mutate: cancelMutate } = useCancelTimeRequest(onSuccess, onError);

  const requestTypeSelector = (status: string): JSX.Element => {
    switch (status) {
      case TimeSheetRequestStates.PENDING:
        return <Icon name={IconName.PENDING_STATUS_ICON} />;
      case TimeSheetRequestStates.APPROVED:
        return <Icon name={IconName.APPROVED_STATUS_ICON} />;
      case TimeSheetRequestStates.DENIED:
        return <Icon name={IconName.DENIED_STATUS_ICON} />;
      case TimeSheetRequestStates.CANCELLED:
        return <Icon name={IconName.CANCELLED_STATUS_ICON} />;
      default:
        return <></>;
    }
  };

  const columns = [
    { field: "name", headerName: translateText(["nameHeaderTxt"]) },
    { field: "date", headerName: translateText(["dateHeaderTxt"]) },
    { field: "from", headerName: translateText(["fromHeaderTxt"]) },
    { field: "to", headerName: translateText(["toHeaderTxt"]) },
    {
      field: "workedHours",
      headerName: translateText(["workedHourHeaderTxt"])
    },
    { field: "status", headerName: translateText(["actionHeaderTxt"]) }
  ];

  const tableHeaders: GridHeader[] = columns.map((col) => ({
    id: col.field,
    label: col.headerName,
    align: "left"
  }));

  const transformToTableRows = (): GridRow[] => {
    return (tableData ?? []).map((timesheetRequest: TimeRequestDataType) => {
      const isDeclinePending = isRequestActionPending(
        timesheetRequest?.timeRequestId,
        TimeSheetRequestStates.DENIED
      );
      const isApprovePending = isRequestActionPending(
        timesheetRequest?.timeRequestId,
        TimeSheetRequestStates.APPROVED
      );
      const isRowPending = isDeclinePending || isApprovePending;

      const requestStatusBadge = (
        <Badge
          backgroundColor="bg-tertiary-background"
          textColor="text-secondary-text"
        >
          <span role="img" aria-hidden="true">
            {requestTypeSelector(timesheetRequest?.status)}
          </span>
          {pascalCaseFormatter(timesheetRequest?.status)}
        </Badge>
      );

      const statusBadge =
        timesheetRequest?.status === TimeSheetRequestStates.CANCELLED ? (
          <Tooltip content={translateText(["cancelledStatusTooltip"])}>
            {requestStatusBadge}
          </Tooltip>
        ) : (
          requestStatusBadge
        );

      return {
        id: timesheetRequest.timeRequestId,
        name: (
          <AvatarChip
            firstName={timesheetRequest?.employee?.firstName ?? ""}
            lastName={timesheetRequest?.employee?.lastName ?? ""}
            avatarUrl={timesheetRequest?.employee?.authPic as string}
            isResponsiveLayout={true}
            chipStyles={{
              width: "fit-content",
              maxWidth: "100%",
              backgroundColor: "var(--color-tertiary-background)"
            }}
          />
        ),
        date: (
          <Box sx={classes.boxDateContainer}>
            <Typography variant="body2" sx={classes.textDateStyles}>
              {formatDateWithOrdinalIndicator(
                new Date(timesheetRequest?.date ?? "")
              ).slice(0, 8)}
            </Typography>
          </Box>
        ),
        from: (
          <Box sx={classes.outerBoxWrapper}>
            <Badge
              backgroundColor="bg-tertiary-background"
              textColor="text-secondary-text"
            >
              <Box sx={classes.timeBadgeContentStyles}>
                {timesheetRequest?.initialClockIn &&
                  timesheetRequest.requestType ===
                    TimeSheetRequestTypes.EDIT_RECORD_REQUEST && (
                    <Typography
                      variant="body2"
                      sx={classes.startTimeTextStyles(timesheetRequest)}
                    >
                      {timesheetRequest?.initialClockIn}
                    </Typography>
                  )}
                {timesheetRequest?.requestedStartTime &&
                  timesheetRequest?.requestedStartTime !==
                    timesheetRequest?.initialClockIn && (
                    <Typography variant="body2" sx={classes.errorTextStyles}>
                      {timesheetRequest?.requestedStartTime}
                    </Typography>
                  )}
              </Box>
            </Badge>
          </Box>
        ),
        to: (
          <Box sx={classes.outerBoxWrapper}>
            <Badge
              backgroundColor="bg-tertiary-background"
              textColor="text-secondary-text"
            >
              <Box sx={classes.timeBadgeContentStyles}>
                {timesheetRequest?.initialClockOut &&
                  timesheetRequest.requestType ===
                    TimeSheetRequestTypes.EDIT_RECORD_REQUEST && (
                    <Typography
                      variant="body2"
                      sx={classes.endTimeTextStyles(timesheetRequest)}
                    >
                      {timesheetRequest?.initialClockOut}
                    </Typography>
                  )}
                {timesheetRequest?.requestedEndTime &&
                  timesheetRequest?.requestedEndTime !==
                    timesheetRequest?.initialClockOut && (
                    <Typography variant="body2" sx={classes.errorTextStyles}>
                      {timesheetRequest?.requestedEndTime}
                    </Typography>
                  )}
              </Box>
            </Badge>
          </Box>
        ),
        workedHours: (
          <Box sx={classes.workHoursBoxStyle}>
            <Badge
              backgroundColor={
                timesheetRequest?.workHours >= totalHours
                  ? "bg-tertiary-background"
                  : "bg-semantic-red-background"
              }
              textColor="text-secondary-text"
            >
              {formatDuration(timesheetRequest?.workHours)}
            </Badge>
          </Box>
        ),
        status:
          timesheetRequest?.status === TimeSheetRequestStates.PENDING ? (
            <>
              <Tooltip content={translateText(["declineButton.tooltip"])}>
                <IconButton
                  sx={{
                    backgroundColor: theme.palette.grey[100],
                    margin: "0rem 0.75rem 0rem auto",
                    ...classes.actionButtonStateStyles(
                      isDeclinePending,
                      isRowPending,
                      theme.palette.grey[100]
                    )
                  }}
                  disabled={isApproveDenyLoading}
                  aria-busy={isDeclinePending}
                  aria-label={translateText(["declineButton.label"], {
                    recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                  })}
                  aria-description={translateText(
                    ["declineButton.description"],
                    {
                      recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                    }
                  )}
                  onClick={() => {
                    declineTimesheetRequest(timesheetRequest?.timeRequestId);
                  }}
                >
                  {isDeclinePending ? (
                    <CircularProgress size={20} />
                  ) : (
                    <CloseIcon fill="black" />
                  )}
                </IconButton>
              </Tooltip>
              <Tooltip content={translateText(["approveButton.tooltip"])}>
                <IconButton
                  sx={{
                    backgroundColor: theme.palette.secondary.light,
                    border: `0.0625rem solid ${theme.palette.secondary.dark}`,
                    margin: "0rem auto 0rem 0rem",
                    ...classes.actionButtonStateStyles(
                      isApprovePending,
                      isRowPending,
                      theme.palette.secondary.light
                    )
                  }}
                  disabled={isApproveDenyLoading}
                  aria-busy={isApprovePending}
                  aria-label={translateText(["approveButton.label"], {
                    recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                  })}
                  aria-description={translateText(
                    ["approveButton.description"],
                    {
                      recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                    }
                  )}
                  onClick={() => {
                    approveTimesheetRequest(timesheetRequest?.timeRequestId);
                  }}
                >
                  {isApprovePending ? (
                    <CircularProgress size={20} />
                  ) : (
                    <CheckIcon fill={theme.palette.primary.dark} />
                  )}
                </IconButton>
              </Tooltip>
            </>
          ) : (
            <>
              {statusBadge}
              {timesheetRequest?.status === TimeSheetRequestStates.PENDING && (
                <Box sx={classes.kebabMenuBoxStyle}>
                  <KebabMenu
                    ariaLabel={translateText(["kebabMenu.label"], {
                      recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                    })}
                    ariaDescription={translateText(["kebabMenu.description"], {
                      recordName: `${timesheetRequest?.employee?.firstName} ${timesheetRequest?.employee?.lastName}`
                    })}
                    id={timesheetRequest?.employee?.employeeId ?? 0}
                    menuItems={getKebabMenuOptions(
                      timesheetRequest.timeRequestId
                    )}
                  />
                </Box>
              )}
            </>
          )
      };
    });
  };

  return (
    <>
      <TableView
        heading={
          !hasFullList ? translateText(["requestTableManagerTitle"]) : undefined
        }
        tableName={tableName}
        headers={tableHeaders}
        rows={transformToTableRows()}
        isLoading={isRequestLoading}
        skeletonRows={5}
        minHeight="min-h-[390px]"
        emptyState={{
          title: translateText(["emptyRequestTitle"]),
          description: translateText(["emptyRequestDesEmployee"])
        }}
        pagination={
          hasFullList
            ? {
                totalPages: requestData?.totalPages,
                currentPage: timesheetRequestParams.page - 1,
                onPageChange: handlePageChange
              }
            : undefined
        }
        filter={
          hasFullList
            ? {
                filterCount,
                filterButtonAriaLabel: translateAria(["filterButton"]),
                popoverId: "manager-timesheet-request-filter",
                filterContent: renderFilterContent
              }
            : undefined
        }
      />
      {!hasFullList && (
        <Box sx={{ display: "flex", justifyContent: "flex-end", mt: 2 }}>
          <ButtonV2
            variant={"tertiary"}
            onClick={async () => {
              resetTimesheetRequestParams();
              await router.push(ROUTES.TIMESHEET.TIMESHEET_REQUESTS);
            }}
            icon={<RightArrowIcon />}
            iconPosition="end"
          >
            {translateText(["viewFullBtnTxt"])}
          </ButtonV2>
        </Box>
      )}
    </>
  );
};

export default ManagerTimesheetRequestTable;
