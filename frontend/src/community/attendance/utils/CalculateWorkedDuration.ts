import { AUTO_CLOCK_OUT_TIME } from "~community/attendance/constants/constants";
import {
  AttendanceSlotType,
  attendanceStatusTypes
} from "~community/attendance/types/attendanceTypes";
import { instantInZone } from "~community/common/utils/dateTimeUtils";

export const calculateWorkedDuration = (
  attendanceParams: attendanceStatusTypes
): number => {
  const { slotType, slotStartTime, workHours } = attendanceParams;

  if (
    (slotType === AttendanceSlotType.START ||
      slotType === AttendanceSlotType.RESUME ||
      slotType === AttendanceSlotType.END) &&
    slotStartTime
  ) {
    const startTime = new Date(slotStartTime);
    const currentTime = new Date();
    const diff = currentTime.getTime() - startTime.getTime();
    const workHoursInMilliseconds =
      workHours !== null ? workHours * 60 * 60 * 1000 : 0;
    const totalWorkedMilliseconds = workHoursInMilliseconds + diff;

    return Math.floor(totalWorkedMilliseconds / 1000);
  } else if (slotType === AttendanceSlotType.PAUSE) {
    const workHoursInMilliseconds =
      workHours !== null ? workHours * 60 * 60 * 1000 : 0;

    return Math.floor(workHoursInMilliseconds / 1000);
  } else {
    return 0;
  }
};

export const calculateWorkedDurationCappedAtOrganizationDayEnd = (
  attendanceParams: attendanceStatusTypes,
  organizationZone: string | undefined
): number => {
  const { slotStartTime } = attendanceParams;
  const workedSeconds = calculateWorkedDuration(attendanceParams);

  if (!slotStartTime) {
    return workedSeconds;
  }

  const cutOff = instantInZone(slotStartTime, organizationZone).set(
    AUTO_CLOCK_OUT_TIME
  );
  const secondsPastCutOff = Math.floor((Date.now() - cutOff.toMillis()) / 1000);

  return workedSeconds - Math.max(0, secondsPastCutOff);
};

export const calculateWorkedDurationInHoursAndMinutes = (
  durationInSeconds: number
): string => {
  const hours = Math.floor(durationInSeconds / 3600);
  const minutes = Math.floor((durationInSeconds % 3600) / 60);

  return `${hours}h ${minutes}m`;
};
