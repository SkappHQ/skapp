import { Box, Stack, Typography } from "@mui/material";
import { ButtonV2 } from "@skapp/skapp-ui";
import { JSX, useMemo } from "react";

import { useUpdateEmployeeStatus } from "~community/attendance/api/AttendanceApi";
import { useAttendanceStore } from "~community/attendance/store/attendanceStore";
import { AttendanceSlotType } from "~community/attendance/types/attendanceTypes";
import {
  calculateWorkedDuration,
  calculateWorkedDurationInHoursAndMinutes
} from "~community/attendance/utils/CalculateWorkedDuration";
import BasicChip from "~community/common/components/atoms/Chips/BasicChip/BasicChip";
import IconChip from "~community/common/components/atoms/Chips/IconChip.tsx/IconChip";
import Icon from "~community/common/components/atoms/Icon/Icon";
import { TIME_FORMAT_24_HOUR } from "~community/common/constants/timeConstants";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import { nowInZone } from "~community/common/utils/dateTimeUtils";

import styles from "./styles";

interface Props {
  closeModal: () => void;
  organizationZone?: string;
}

const AutoClockOutMidnightModal = ({
  closeModal,
  organizationZone
}: Props): JSX.Element => {
  const { setSlotType, attendanceParams } = useAttendanceStore(
    (state) => state
  );
  const classes = styles();
  const clockOutTime = useMemo(
    () => nowInZone(organizationZone).toFormat(TIME_FORMAT_24_HOUR),
    [organizationZone]
  );
  const translateText = useTranslator("attendanceModule", "timeWidget");

  const { isPending, mutate } = useUpdateEmployeeStatus();

  const handleClockinAgain = (): void => {
    mutate(setSlotType(AttendanceSlotType.START));
    closeModal();
  };

  const handleCancel = (): void => {
    closeModal();
  };

  const workedHours = calculateWorkedDurationInHoursAndMinutes(
    calculateWorkedDuration(attendanceParams)
  );

  return (
    <>
      <Box component="div">
        <Box sx={classes.container}>
          <Typography variant="body2" sx={classes.headerText}>
            {translateText(["autoClockedOutMessage"])}
          </Typography>
          <Box sx={classes.bodyContainer}>
            <Stack
              direction="row"
              justifyContent="flex-start"
              spacing={1}
              alignItems="center"
              component="div"
              tabIndex={0}
            >
              <Typography variant="body2" sx={{ fontSize: ".875rem" }}>
                {translateText(["clockOutTime"])}:
              </Typography>
              <Stack direction="row" spacing={1}>
                <IconChip
                  icon={<Icon name={IconName.CLOCK_ICON} />}
                  label={clockOutTime}
                  chipStyles={classes.iconChipStyles}
                />
              </Stack>
              <Typography variant="body2" sx={classes.workHourStyles}>
                {translateText(["workedHours"])}:
              </Typography>
              <Stack direction="row" spacing={1}>
                <BasicChip
                  label={workedHours}
                  chipStyles={classes.basicChipStyles}
                />
              </Stack>
            </Stack>
          </Box>
          <Stack spacing={2}>
            <ButtonV2
              onClick={handleClockinAgain}
              aria-label={translateText(["clockInAgain"])}
              isLoading={isPending}
              icon={<Icon name={IconName.RIGHT_ARROW_ICON} />}
              iconPosition="end"
            >
              {translateText(["clockInAgain"])}
            </ButtonV2>
            <ButtonV2
              variant={"tertiary"}
              onClick={handleCancel}
              aria-label={translateText(["cancel"])}
              icon={<Icon name={IconName.CLOSE_ICON} />}
              iconPosition="end"
            >
              {translateText(["cancel"])}
            </ButtonV2>
          </Stack>
        </Box>
      </Box>
    </>
  );
};

export default AutoClockOutMidnightModal;
