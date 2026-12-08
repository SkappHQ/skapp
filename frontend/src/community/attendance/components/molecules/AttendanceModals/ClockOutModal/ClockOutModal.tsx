import { Box, Stack, Typography, useTheme } from "@mui/material";
import { ButtonV2 } from "@skapp/skapp-ui";
import { FC, useMemo } from "react";

import { useRecordAttendance } from "~community/attendance/hooks/useRecordAttendance";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import { AttendanceSlotType } from "~community/attendance/types/attendanceTypes";
import {
  calculateWorkedDuration,
  calculateWorkedDurationInHoursAndMinutes
} from "~community/attendance/utils/CalculateWorkedDuration";
import Icon from "~community/common/components/atoms/Icon/Icon";
import { TIME_FORMAT_24_HOUR } from "~community/common/constants/timeConstants";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { IconName } from "~community/common/types/IconTypes";
import { nowInZone } from "~community/common/utils/dateTimeUtils";

import styles from "./styles";

interface Props {
  closeModal: () => void;
  organizationZone?: string;
}

const ClockOutModal: FC<Props> = ({ closeModal, organizationZone }) => {
  const theme = useTheme();

  const { setSlotType, attendanceParams } = useAttendanceStore(
    (state) => state
  );
  const classes = styles();
  const clockOutTime = useMemo(
    () => nowInZone(organizationZone).toFormat(TIME_FORMAT_24_HOUR),
    [organizationZone]
  );

  const { setToastMessage } = useToast();
  const translateText = useTranslator("attendanceModule", "timeWidget");

  const { recordAttendance, isPending } = useRecordAttendance(() => {
    setToastMessage({
      open: true,
      toastType: ToastType.ERROR,
      title: translateText(["clockInErrorTitle"]),
      description: translateText(["clockInErrorDescription"])
    });
  });

  const handleProceedHome = (): void => {
    const slotType = setSlotType(AttendanceSlotType.END);
    recordAttendance(slotType);
    closeModal();
  };

  const handleUndoClockOut = (): void => {
    closeModal();
  };

  const workedHours = calculateWorkedDurationInHoursAndMinutes(
    calculateWorkedDuration(attendanceParams)
  );

  return (
    <>
      <Box component="div">
        <Box sx={classes.mainContainer}>
          <Box sx={classes.headerContainer}>
            <Stack
              direction="row"
              justifyContent="flex-start"
              spacing={1}
              alignItems="center"
              component="div"
            >
              <Typography variant="body2" sx={classes.headerText}>
                {translateText(["clockOutTime"])}:
              </Typography>
              <div
                style={{
                  backgroundColor: theme.palette.grey[100],
                  borderRadius: "9.375rem",
                  padding: "0.5rem 1rem"
                }}
              >
                {clockOutTime}
              </div>
              <Typography variant="body2" sx={classes.headerText}>
                {translateText(["workedHours"])}:
              </Typography>
              <div
                style={{
                  backgroundColor: theme.palette.grey[100],
                  borderRadius: "9.375rem",
                  padding: "0.5rem 1rem"
                }}
              >
                {workedHours}
              </div>
            </Stack>
          </Box>
          <Typography variant="body2" sx={classes.messageText}>
            {translateText(["clockOutConfirmationMessage"])}
          </Typography>
          <div className="flex justify-end gap-2 mt-4">
            <ButtonV2
              variant={"tertiary"}
              onClick={handleUndoClockOut}
              aria-label={translateText(["cancel"])}
              icon={<Icon name={IconName.CLOSE_ICON} />}
              iconPosition="end"
            >
              {translateText(["cancel"])}
            </ButtonV2>
            <ButtonV2
              onClick={handleProceedHome}
              aria-label={translateText(["confirm"])}
              isLoading={isPending}
              variant={"primary"}
              icon={<Icon name={IconName.RIGHT_ARROW_ICON} />}
              iconPosition="end"
            >
              {translateText(["confirm"])}
            </ButtonV2>
          </div>
        </Box>
      </Box>
    </>
  );
};

export default ClockOutModal;
