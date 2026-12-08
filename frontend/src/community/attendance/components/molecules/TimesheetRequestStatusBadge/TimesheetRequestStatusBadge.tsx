import { Badge, Tooltip } from "@skapp/skapp-ui";
import { FC } from "react";

import { TimeSheetRequestStates } from "~community/attendance/enums/timesheetEnums";
import Icon from "~community/common/components/atoms/Icon/Icon";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import { pascalCaseFormatter } from "~community/common/utils/commonUtil";

interface Props {
  status: string;
}

const TimesheetRequestStatusBadge: FC<Props> = ({ status }) => {
  const translateText = useTranslator("attendanceModule", "timesheet");

  const getStatusIconName = (): IconName | undefined => {
    switch (status) {
      case TimeSheetRequestStates.PENDING:
        return IconName.PENDING_STATUS_ICON;
      case TimeSheetRequestStates.APPROVED:
        return IconName.APPROVED_STATUS_ICON;
      case TimeSheetRequestStates.DENIED:
        return IconName.DENIED_STATUS_ICON;
      case TimeSheetRequestStates.CANCELLED:
        return IconName.CANCELLED_STATUS_ICON;
      default:
        return undefined;
    }
  };

  const iconName = getStatusIconName();

  const badge = (
    <Badge
      backgroundColor="bg-tertiary-background"
      textColor="text-secondary-text"
    >
      <span role="img" aria-hidden="true">
        {iconName && <Icon name={iconName} />}
      </span>
      {pascalCaseFormatter(status)}
    </Badge>
  );

  if (status === TimeSheetRequestStates.CANCELLED) {
    return (
      <Tooltip content={translateText(["cancelledStatusTooltip"])}>
        {badge}
      </Tooltip>
    );
  }

  return badge;
};

export default TimesheetRequestStatusBadge;
