import { Box } from "@mui/material";
import { ButtonV2, CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { FC } from "react";

import { DAY_MONTH_YEAR_FORMAT } from "~community/attendance/constants/constants";
import Icon from "~community/common/components/atoms/Icon/Icon";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useDisplayZone } from "~community/common/hooks/useDisplayZone";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { IconName } from "~community/common/types/IconTypes";
import { formatInstant } from "~community/common/utils/dateTimeUtils";
import {
  useCheckPolicyLeaveAlreadyNudged,
  useNudgePolicyLeaveRequestManagers
} from "~community/leave/api/PolicyLeaveReviewApi";
import PolicyLeaveAttachmentRow from "~community/leave/components/molecules/PolicyLeaveAttachmentRow/PolicyLeaveAttachmentRow";
import PolicyLeaveRecipientRow from "~community/leave/components/molecules/PolicyLeaveRecipientRow/PolicyLeaveRecipientRow";
import StatusPopupColumn from "~community/leave/components/molecules/StatusPopupColumn/StatusPopupColumn";
import StatusPopupRow from "~community/leave/components/molecules/StatusPopupRow/StatusPopupRow";
import { PolicyLeaveReviewModalEnums } from "~community/leave/enums/PolicyLeaveReviewEnums";
import {
  PolicyLeavePopupType,
  PolicyLeaveRequestDetailType
} from "~community/leave/types/PolicyLeaveReviewTypes";
import {
  getStartEndDate,
  handleDurationDay,
  handleLeaveStatus,
  leaveStatusIconSelector
} from "~community/leave/utils/leaveRequest/LeaveRequestUtils";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  request: PolicyLeaveRequestDetailType;
  setPopupType: (popupType: PolicyLeavePopupType) => void;
}

const PolicyEmployeeRequestModal: FC<Props> = ({
  isOpen,
  onClose,
  request,
  setPopupType
}) => {
  const translateText = useTranslator("leaveModule", "myRequests");
  const translateAria = useTranslator("commonAria", "components", "modal");
  const modalTitle = translateText(["myLeaveRequests", "approvalPending"]);
  const displayZone = useDisplayZone();
  const { setToastMessage } = useToast();

  const { data: nudgeLog } = useCheckPolicyLeaveAlreadyNudged(
    request.leaveRequestId
  );

  const handleNudgeSuccess = (): void => {
    setPopupType(PolicyLeaveReviewModalEnums.SUPERVISOR_NUDGED);
    setToastMessage({
      open: true,
      title: translateText(["myLeaveRequests", "nudgeSuccessTitle"]),
      description: translateText([
        "myLeaveRequests",
        "nudgeSuccessDescription"
      ]),
      toastType: ToastType.SUCCESS
    });
  };

  const handleNudgeError = (): void => {
    setToastMessage({
      open: true,
      title: translateText(["myLeaveRequests", "nudgeErrorTitle"]),
      description: translateText(["myLeaveRequests", "nudgeErrorDescription"]),
      toastType: ToastType.ERROR
    });
  };

  const { mutate: nudgeManager, isPending: isNudgePending } =
    useNudgePolicyLeaveRequestManagers(handleNudgeSuccess, handleNudgeError);

  const handleNudgeButton = (leaveRequestId: number): void => {
    nudgeManager(leaveRequestId);
  };

  const handleCancelButton = (): void => {
    setPopupType(PolicyLeaveReviewModalEnums.CANCEL_REQUEST_POPUP);
  };

  return (
    <SmallModal
      isOpen={isOpen}
      onClose={onClose}
      modalHeader={modalTitle}
      closeButtonAriaLabel={translateAria(["closeIconBtn"], {
        title: modalTitle
      })}
      content={
        <Box
          sx={{
            display: "flex",
            flexDirection: "column",
            gap: "1.25rem"
          }}
        >
          <StatusPopupRow
            label={translateText(["myLeaveRequests", "type"])}
            iconName={request.leaveType.name}
            icon={request.leaveType.emojiCode}
          />
          <StatusPopupRow
            label={translateText(["myLeaveRequests", "status"])}
            iconName={handleLeaveStatus(request.status)}
            icon={leaveStatusIconSelector(request.status)}
          />
          <StatusPopupRow
            label={translateText(["myLeaveRequests", "duration"])}
            durationByDays={handleDurationDay(
              request.durationDays,
              request.leaveState,
              translateText
            )}
            durationDate={getStartEndDate(request.startDate, request.endDate)}
          />
          <StatusPopupRow
            label={translateText(["myLeaveRequests", "dateApplied"])}
            durationDate={formatInstant(
              request.createdDate,
              displayZone,
              DAY_MONTH_YEAR_FORMAT
            )}
          />
          <PolicyLeaveRecipientRow
            request={request}
            showMultiLevel={true}
            isTopAligned={true}
          />

          <StatusPopupColumn
            label={translateText(["myLeaveRequests", "reason"])}
            text={request.requestDesc ?? ""}
            isDisabled={true}
          />
          <PolicyLeaveAttachmentRow attachments={request.attachments} />
          <Box
            sx={{
              display: "flex",
              flexDirection: "column",
              gap: "1rem"
            }}
          >
            <ButtonV2
              variant={"secondary"}
              onClick={() => handleNudgeButton(request.leaveRequestId)}
              disabled={isNudgePending || nudgeLog?.isNudge === false}
              icon={
                <Icon name={IconName.NUDGE_BELL_ICON} fill="currentColor" />
              }
              iconPosition="end"
            >
              {translateText(["myLeaveRequests", "nudgeSupervisorBtn"])}
            </ButtonV2>

            <ButtonV2
              variant={"error"}
              onClick={handleCancelButton}
              icon={<CloseIcon />}
              iconPosition="end"
            >
              {translateText(["myLeaveRequests", "cancelLeaveRequestBtn"])}
            </ButtonV2>
          </Box>
        </Box>
      }
    />
  );
};

export default PolicyEmployeeRequestModal;
