import { DateTime } from "luxon";
import { Dispatch, SetStateAction } from "react";

import {
  useAddManualTimeEntry,
  useEditClockInOut
} from "~community/attendance/api/AttendanceEmployeeApi";
import { TIME_FORMAT_AM_PM } from "~community/attendance/constants/constants";
import { EmployeeTimesheetModalTypes } from "~community/attendance/enums/timesheetEnums";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import {
  DirectManualTimeEntryVariablesType,
  TimeAvailabilityType,
  TimeEntryFormValueType,
  TimeEntryTimeErrorsType
} from "~community/attendance/types/timeSheetTypes";
import {
  convertTo12HourByDateString,
  convertToDateTime,
  convertToUtc,
  getDuration,
  isNonexistentWallClock
} from "~community/attendance/utils/TimeUtils";
import { getModalBeforeManualEntry } from "~community/attendance/utils/TimesheetModalUtils";
import {
  EP_TIME_ERROR_DIRECT_ENTRY_REQUEST_ALREADY_RESOLVED,
  PEOPLE_ERROR_NO_MANAGERS_FOUND,
  TIME_ERROR_MANUAL_ENTRY_RESTRICTED
} from "~community/common/constants/errorMessageKeys";
import { ToastType } from "~community/common/enums/ComponentEnums";
import {
  useDisplayZone,
  useOrganizationZone
} from "~community/common/hooks/useDisplayZone";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { ErrorResponse } from "~community/common/types/CommonTypes";
import { isValidZone } from "~community/common/utils/dateTimeUtils";
import {
  useAddDirectTimeEntry,
  useEditDirectTimeEntry
} from "~enterprise/attendance/api/AttendanceApi";

const EMPLOYEE_TIME_ENTRY_MODALS_RETAINING_AVAILABILITY =
  new Set<EmployeeTimesheetModalTypes>([
    EmployeeTimesheetModalTypes.CONFIRM_TIME_ENTRY,
    EmployeeTimesheetModalTypes.CONFIRM_HOLIDAY_TIME_ENTRY
  ]);

const EMPLOYEE_TIME_ENTRY_MODALS_CARRYING_ENTERED_TIMES =
  new Set<EmployeeTimesheetModalTypes>([
    EmployeeTimesheetModalTypes.TIME_ENTRY_EXISTS,
    EmployeeTimesheetModalTypes.CONFIRM_TIME_ENTRY,
    EmployeeTimesheetModalTypes.CONFIRM_HOLIDAY_TIME_ENTRY
  ]);

const useAddEntry = () => {
  const translateText = useTranslator("attendanceModule", "timesheet");
  const { setToastMessage } = useToast();
  const {
    attendanceParams,
    selectedDailyRecord,
    employeeTimesheetModalType,
    setIsEmployeeTimesheetModalOpen,
    setEmployeeTimesheetModalType,
    setTimeAvailabilityForPeriod,
    setCurrentAddTimeChanges,
    directManualTimeEntryEligibleEmployee
  } = useAttendanceStore((state) => state);
  const status = attendanceParams.slotType;
  const entryZone = useDisplayZone();
  const organizationZone = useOrganizationZone();

  const showErrorToast = (titleKey: string, descriptionKey: string) => {
    setToastMessage({
      open: true,
      title: translateText([titleKey]),
      description: translateText([descriptionKey]),
      toastType: ToastType.ERROR
    });
  };

  const onSuccessAddManualTimeEntry = () => {
    setToastMessage({
      open: true,
      title: translateText(["addTimeEntrySuccessTitle"]),
      description: translateText(["addTimeEntrySuccessDes"]),
      toastType: ToastType.SUCCESS
    });
  };

  const onSuccessEditManualTimeEntry = () => {
    setToastMessage({
      open: true,
      title: translateText(["addTimeEntrySuccessTitle"]),
      description: translateText(["editTimeEntrySuccessDes"]),
      toastType: ToastType.SUCCESS
    });
  };

  const onError = () => {
    setToastMessage({
      open: true,
      title: translateText(["addTimeEntryErrorTitle"]),
      description: translateText(["addTimeEntryErrorDes"]),
      toastType: ToastType.ERROR
    });
  };
  const enhancedOnError = (error: ErrorResponse) => {
    const messageKey = error?.response?.data?.results?.[0]?.messageKey;

    if (messageKey === TIME_ERROR_MANUAL_ENTRY_RESTRICTED) {
      showErrorToast("addTimeEntryErrorTitle", "manualEntryRestrictedErrorDes");
      return;
    }

    if (messageKey === PEOPLE_ERROR_NO_MANAGERS_FOUND) {
      showErrorToast(
        "addTimeEntryNoManagerErrorTitle",
        "managerMissingErrorDes"
      );
      return;
    }

    showErrorToast("addTimeEntryErrorTitle", "addTimeEntryErrorDes");
  };

  const onDirectManualTimeEntryAddSuccess = () => {
    setToastMessage({
      open: true,
      title: translateText(["directEntryAddedToastTitle"]),
      description: translateText(["directEntryAddedToastDes"]),
      toastType: ToastType.SUCCESS
    });
  };

  const onDirectManualTimeEntryEditSuccess = () => {
    setToastMessage({
      open: true,
      title: translateText(["directEntryUpdatedToastTitle"]),
      description: translateText(["directEntryUpdatedToastDes"]),
      toastType: ToastType.SUCCESS
    });
  };

  const onDirectManualTimeEntryError = (error: ErrorResponse) => {
    const isConflict =
      error?.response?.data?.results?.[0]?.messageKey ===
      EP_TIME_ERROR_DIRECT_ENTRY_REQUEST_ALREADY_RESOLVED;

    showErrorToast(
      "addTimeEntryErrorTitle",
      isConflict ? "directEntryConflictErrorDes" : "directEntrySaveErrorDes"
    );
  };

  const { mutate: addDirectManualTimeEntryMutate } = useAddDirectTimeEntry(
    onDirectManualTimeEntryAddSuccess,
    onDirectManualTimeEntryError
  );

  const { mutate: editDirectManualTimeEntryMutate } = useEditDirectTimeEntry(
    onDirectManualTimeEntryEditSuccess,
    onDirectManualTimeEntryError
  );

  const { mutate: manualEntryMutate } = useAddManualTimeEntry(
    onSuccessAddManualTimeEntry,
    enhancedOnError
  );

  const { mutate: editClockInOutMutate } = useEditClockInOut(
    onSuccessEditManualTimeEntry,
    onError
  );

  const isDurationValid = (fromTime: string, toTime: string): boolean => {
    const duration = getDuration(fromTime, toTime);
    return !duration?.includes("-");
  };

  const submitManualTimeEntry = (
    values: TimeEntryFormValueType,
    timeAvailability: TimeAvailabilityType,
    dateTimeFromTime: string,
    dateTimeToTime: string,
    setFromDateTime: Dispatch<SetStateAction<string>>,
    setToDateTime: Dispatch<SetStateAction<string>>
  ) => {
    const employeeConfirmationModalType = getModalBeforeManualEntry(
      dateTimeFromTime,
      timeAvailability,
      status,
      organizationZone
    );

    if (employeeConfirmationModalType === null) {
      manualEntryMutate({
        startTime: convertToUtc(dateTimeFromTime),
        endTime: convertToUtc(dateTimeToTime),
        zoneId: entryZone
      });
      setIsEmployeeTimesheetModalOpen(false);
      setCurrentAddTimeChanges(values);
      return;
    }

    if (
      EMPLOYEE_TIME_ENTRY_MODALS_RETAINING_AVAILABILITY.has(
        employeeConfirmationModalType
      )
    ) {
      setTimeAvailabilityForPeriod(timeAvailability);
    }

    if (
      EMPLOYEE_TIME_ENTRY_MODALS_CARRYING_ENTERED_TIMES.has(
        employeeConfirmationModalType
      )
    ) {
      setFromDateTime(dateTimeFromTime);
      setToDateTime(dateTimeToTime);
    }

    setIsEmployeeTimesheetModalOpen(true);
    setEmployeeTimesheetModalType(employeeConfirmationModalType);
    setCurrentAddTimeChanges(values);
  };

  const handleTimeEntrySubmit = (
    values: TimeEntryFormValueType,
    timeAvailability: TimeAvailabilityType,
    setFromDateTime: Dispatch<SetStateAction<string>>,
    setToDateTime: Dispatch<SetStateAction<string>>
  ) => {
    const dateTimeFromTime = convertToDateTime(
      values.timeEntryDate,
      values.fromTime,
      entryZone
    );
    const dateTimeToTime = convertToDateTime(
      values.timeEntryDate,
      values.toTime,
      entryZone
    );

    if (!isDurationValid(values.fromTime, values.toTime)) return;

    if (!dateTimeFromTime || !dateTimeToTime) return;

    if (directManualTimeEntryEligibleEmployee) {
      const existingRecordId =
        employeeTimesheetModalType !==
          EmployeeTimesheetModalTypes.ADD_TIME_ENTRY &&
        selectedDailyRecord?.timeRecordId;
      const directManualTimeEntryRequest: DirectManualTimeEntryVariablesType = {
        employeeId: directManualTimeEntryEligibleEmployee.employeeId,
        payload: {
          startTime: convertToUtc(dateTimeFromTime),
          endTime: convertToUtc(dateTimeToTime),
          ...(existingRecordId && { recordId: existingRecordId }),
          zoneId: entryZone
        }
      };

      if (existingRecordId) {
        editDirectManualTimeEntryMutate(directManualTimeEntryRequest);
      } else {
        addDirectManualTimeEntryMutate(directManualTimeEntryRequest);
      }
      setIsEmployeeTimesheetModalOpen(false);
      return;
    }

    if (
      employeeTimesheetModalType === EmployeeTimesheetModalTypes.ADD_TIME_ENTRY
    ) {
      submitManualTimeEntry(
        values,
        timeAvailability,
        dateTimeFromTime,
        dateTimeToTime,
        setFromDateTime,
        setToDateTime
      );
      return;
    }

    if (
      employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.ADD_LEAVE_TIME_ENTRY ||
      employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.ADD_TIME_ENTRY_BY_TABLE
    ) {
      manualEntryMutate({
        startTime: convertToUtc(dateTimeFromTime),
        endTime: convertToUtc(dateTimeToTime),
        zoneId: entryZone
      });
      setIsEmployeeTimesheetModalOpen(false);
      return;
    }

    if (
      employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.EDIT_AVAILABLE_TIME_ENTRY ||
      employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.EDIT_LEAVE_TIME_ENTRY
    ) {
      editClockInOutMutate({
        startTime: convertToUtc(dateTimeFromTime),
        endTime: convertToUtc(dateTimeToTime),
        recordId: selectedDailyRecord?.timeRecordId || undefined,
        zoneId: entryZone
      });
      setIsEmployeeTimesheetModalOpen(false);
    }
  };

  const isEditEntryUnchanged = (values: TimeEntryFormValueType): boolean => {
    const timeSlots = selectedDailyRecord?.timeSlots ?? [];

    const currentRecordStartTime = convertTo12HourByDateString(
      timeSlots[0]?.startTime ?? "",
      entryZone
    );
    const currentRecordEndTime = convertTo12HourByDateString(
      timeSlots.at(-1)?.endTime ?? "",
      entryZone
    );

    return (
      (employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.EDIT_AVAILABLE_TIME_ENTRY ||
        employeeTimesheetModalType ===
          EmployeeTimesheetModalTypes.EDIT_LEAVE_TIME_ENTRY) &&
      currentRecordStartTime === values?.fromTime &&
      currentRecordEndTime === values?.toTime
    );
  };

  const isSubmitDisabled = (
    values: TimeEntryFormValueType,
    isGetTimeAvailabilityLoading: boolean
  ) => {
    if (!isValidZone(entryZone)) {
      return true;
    }

    if (
      employeeTimesheetModalType ===
        EmployeeTimesheetModalTypes.ADD_TIME_ENTRY &&
      isGetTimeAvailabilityLoading
    ) {
      return true;
    }

    return isEditEntryUnchanged(values);
  };

  const clockInOutWithPrevTimeValidation = (
    fromTime: string,
    toTime: string,
    prevFromTime: string,
    prevToTime: string
  ): TimeEntryTimeErrorsType => {
    const prevStartTimeWithDate = DateTime.fromISO(prevFromTime, {
      zone: entryZone
    });
    const prevEndTimeWithDate = prevToTime
      ? DateTime.fromISO(prevToTime, { zone: entryZone })
      : null;
    const startTimeWithDate = DateTime.fromFormat(fromTime, TIME_FORMAT_AM_PM, {
      zone: entryZone
    }).set({
      day: prevStartTimeWithDate.day,
      month: prevStartTimeWithDate.month,
      year: prevStartTimeWithDate.year
    });

    const sameTimeErrors = clockInOutValidation(fromTime, toTime);

    if (sameTimeErrors.fromTime || sameTimeErrors.toTime) {
      return sameTimeErrors;
    }

    if (prevEndTimeWithDate === null) {
      return {};
    }

    const endTimeWithDate = DateTime.fromFormat(toTime, TIME_FORMAT_AM_PM, {
      zone: entryZone
    }).set({
      day: prevEndTimeWithDate.day,
      month: prevEndTimeWithDate.month,
      year: prevEndTimeWithDate.year
    });

    if (startTimeWithDate >= prevEndTimeWithDate) {
      return { fromTime: translateText(["invalidClockInDes"]) };
    }
    if (endTimeWithDate <= prevStartTimeWithDate) {
      return { toTime: translateText(["invalidClockOutDes"]) };
    }
    return {};
  };

  const getNonexistentTimeErrors = (
    values: TimeEntryFormValueType
  ): TimeEntryTimeErrorsType => {
    const errors: TimeEntryTimeErrorsType = {};
    if (
      isNonexistentWallClock(values.timeEntryDate, values.fromTime, entryZone)
    ) {
      errors.fromTime = translateText(["nonexistentTimeDes"]);
    }
    if (
      isNonexistentWallClock(values.timeEntryDate, values.toTime, entryZone)
    ) {
      errors.toTime = translateText(["nonexistentTimeDes"]);
    }
    return errors;
  };

  const clockInOutValidation = (
    fromTime: string,
    toTime: string
  ): TimeEntryTimeErrorsType => {
    if (!fromTime || !toTime) {
      return {};
    }

    if (fromTime === toTime) {
      return { fromTime: translateText(["invalidEntryDes"]) };
    }

    if (!isDurationValid(fromTime, toTime)) {
      return { fromTime: translateText(["invalidTimeDes"]) };
    }

    return {};
  };

  return {
    isDurationValid,
    handleTimeEntrySubmit,
    isSubmitDisabled,
    isEditEntryUnchanged,
    clockInOutWithPrevTimeValidation,
    clockInOutValidation,
    getNonexistentTimeErrors
  };
};

export default useAddEntry;
