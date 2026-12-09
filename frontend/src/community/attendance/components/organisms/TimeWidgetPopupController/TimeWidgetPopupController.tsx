import { DialogRole, SmallModal } from "@skapp/skapp-ui";
import { JSX, useEffect, useState } from "react";

import { useUpdateEmployeeStatus } from "~community/attendance/api/AttendanceApi";
import AutoClockOutMidnightModal from "~community/attendance/components/molecules/AttendanceModals/AutoClockoutMidnightModal/AutoClockOutMidnightModal";
import ClockOutModal from "~community/attendance/components/molecules/AttendanceModals/ClockOutModal/ClockOutModal";
import LeaveClockInModal from "~community/attendance/components/molecules/AttendanceModals/LeaveClockInModal/LeaveClockInModal";
import PreMidnightClockOutAlertModal from "~community/attendance/components/molecules/AttendanceModals/PreMidnightClockOutAlertModal/PreMidnightClockOutAlertModal";
import {
  AUTO_CLOCK_OUT_TIME,
  PRE_MIDNIGHT_ALERT_TIME
} from "~community/attendance/constants/constants";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import {
  AttendancePopupTypes,
  AttendanceSlotType
} from "~community/attendance/types/attendanceTypes";
import { calculateWorkedDurationCappedAtOrganizationDayEnd } from "~community/attendance/utils/CalculateWorkedDuration";
import { useOrganizationZone } from "~community/common/hooks/useDisplayZone";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { millisUntilTodayAt } from "~community/common/utils/dateTimeUtils";

const TimeWidgetPopupController = (): JSX.Element => {
  const [popupType, setPopupType] = useState<AttendancePopupTypes>(
    AttendancePopupTypes.CLOCK_OUT
  );
  const {
    isAttendanceModalOpen,
    setIsAttendanceModalOpen,
    attendanceParams,
    setSlotType,
    attendanceLeaveStatus,
    isPreMidnightClockOutAlertOpen,
    isAutoClockOutMidnightModalOpen,
    setIsPreMidnightClockOutAlertOpen,
    setIsAutoClockOutMidnightModalOpen,
    setAutoClockOutWorkedSeconds
  } = useAttendanceStore((state) => state);
  const organizationZone = useOrganizationZone();

  const { mutateAsync: updateEmployeeStatus } = useUpdateEmployeeStatus();

  const translateText = useTranslator("attendanceModule", "timeWidget");

  const { slotType: status } = attendanceParams;
  const { onLeave: isLeave } = attendanceLeaveStatus;

  const handleCloseAttendanceModal = (): void => {
    setIsAttendanceModalOpen(false);
  };

  const handleClosePreMidnightModal = (): void => {
    setIsPreMidnightClockOutAlertOpen(false);
  };

  const handleCloseMidnightModal = (): void => {
    setIsAutoClockOutMidnightModalOpen(false);
  };

  useEffect(() => {
    if (status === AttendanceSlotType.READY && isLeave) {
      setPopupType(AttendancePopupTypes.CLOCK_IN);
    } else {
      setPopupType(AttendancePopupTypes.CLOCK_OUT);
    }
  }, [status, isLeave]);

  useEffect(() => {
    if (!organizationZone) {
      return;
    }
    const timeUntilAlert = millisUntilTodayAt(
      PRE_MIDNIGHT_ALERT_TIME,
      organizationZone
    );
    if (timeUntilAlert === undefined) {
      return;
    }

    const timeoutId = setTimeout(() => {
      if (
        status === AttendanceSlotType.START ||
        status === AttendanceSlotType.RESUME
      ) {
        setIsPreMidnightClockOutAlertOpen(true);
      }
    }, timeUntilAlert);

    return () => clearTimeout(timeoutId);
  }, [status, organizationZone]);

  useEffect(() => {
    if (!organizationZone) {
      return;
    }
    const timeUntilAlert = millisUntilTodayAt(
      AUTO_CLOCK_OUT_TIME,
      organizationZone
    );
    if (timeUntilAlert === undefined) {
      return;
    }

    const timeoutId = setTimeout(async () => {
      if (
        status === AttendanceSlotType.START ||
        status === AttendanceSlotType.RESUME
      ) {
        setAutoClockOutWorkedSeconds(
          calculateWorkedDurationCappedAtOrganizationDayEnd(
            attendanceParams,
            organizationZone
          )
        );
        await updateEmployeeStatus(setSlotType(AttendanceSlotType.END));
        setIsAutoClockOutMidnightModalOpen(true);
      }
    }, timeUntilAlert);

    return () => clearTimeout(timeoutId);
  }, [status, organizationZone, attendanceParams]);

  const getModalTitle = (): string => {
    if (isAttendanceModalOpen && popupType === AttendancePopupTypes.CLOCK_OUT) {
      return translateText(["clockOutConfirmation"]);
    }
    if (isAttendanceModalOpen && popupType === AttendancePopupTypes.CLOCK_IN) {
      return translateText(["clockInConfirmation"]);
    }
    if (isPreMidnightClockOutAlertOpen) {
      return translateText(["clockOutAlert"]);
    }
    if (isAutoClockOutMidnightModalOpen) {
      return translateText(["clockedOut"]);
    }
    return "";
  };

  const getModalRole = (): DialogRole => {
    if (isPreMidnightClockOutAlertOpen || isAutoClockOutMidnightModalOpen) {
      return "alertdialog";
    }
    return "dialog";
  };

  const handleCloseModal = (): void => {
    if (isAttendanceModalOpen) {
      handleCloseAttendanceModal();
    } else if (isPreMidnightClockOutAlertOpen) {
      handleClosePreMidnightModal();
    } else if (isAutoClockOutMidnightModalOpen) {
      handleCloseMidnightModal();
    }
  };

  const modalContent = (): JSX.Element => (
    <>
      {isAttendanceModalOpen &&
        popupType === AttendancePopupTypes.CLOCK_OUT && (
          <ClockOutModal
            closeModal={handleCloseAttendanceModal}
            organizationZone={organizationZone}
          />
        )}

      {isAttendanceModalOpen && popupType === AttendancePopupTypes.CLOCK_IN && (
        <LeaveClockInModal closeModal={handleCloseAttendanceModal} />
      )}

      {isPreMidnightClockOutAlertOpen && (
        <PreMidnightClockOutAlertModal
          closeModal={handleClosePreMidnightModal}
        />
      )}

      {isAutoClockOutMidnightModalOpen && (
        <AutoClockOutMidnightModal
          closeModal={handleCloseMidnightModal}
          organizationZone={organizationZone}
        />
      )}
    </>
  );

  return (
    <SmallModal
      isOpen={
        isAttendanceModalOpen ||
        isPreMidnightClockOutAlertOpen ||
        isAutoClockOutMidnightModalOpen
      }
      onClose={handleCloseModal}
      modalHeader={getModalTitle()}
      role={getModalRole()}
      content={modalContent()}
    />
  );
};

export default TimeWidgetPopupController;
