import { CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { FC } from "react";

import { ToastType } from "~community/common/enums/ComponentEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { useReviewPolicyLeaveRequest } from "~community/leave/api/PolicyLeaveReviewApi";
import { PolicyLeaveReviewModalEnums } from "~community/leave/enums/PolicyLeaveReviewEnums";
import {
  PolicyLeavePopupType,
  PolicyLeaveRequestDetailType
} from "~community/leave/types/PolicyLeaveReviewTypes";
import { PolicyLeaveRequestStatus } from "~community/leave/types/PolicyLeaveTypes";
import useGoogleAnalyticsEvent from "~enterprise/common/hooks/useGoogleAnalyticsEvent";
import { GoogleAnalyticsTypes } from "~enterprise/common/types/GoogleAnalyticsTypes";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  request: PolicyLeaveRequestDetailType;
  setPopupType: (popupType: PolicyLeavePopupType) => void;
}

const PolicyCancelLeaveModal: FC<Props> = ({
  isOpen,
  onClose,
  request,
  setPopupType
}) => {
  const { setToastMessage } = useToast();
  const translateText = useTranslator("leaveModule", "myRequests");

  const { sendEvent } = useGoogleAnalyticsEvent();

  const { mutate: cancelLeaveRequest, isPending } = useReviewPolicyLeaveRequest(
    () => {
      setPopupType(PolicyLeaveReviewModalEnums.CANCELLED_SUMMARY);
      setToastMessage({
        open: true,
        title: translateText(["myLeaveRequests", "leaveCancelSuccessTitle"]),
        description: translateText([
          "myLeaveRequests",
          "leaveCancelSuccessDescription"
        ]),
        toastType: ToastType.SUCCESS
      });
      sendEvent(GoogleAnalyticsTypes.GA4_LEAVE_REQUEST_CANCELLED);
    },
    () => {
      setToastMessage({
        open: true,
        title: translateText(["myLeaveRequests", "leaveCancelErrorTitle"]),
        description: translateText([
          "myLeaveRequests",
          "leaveCancelErrorDescription"
        ]),
        toastType: ToastType.ERROR
      });
    }
  );

  const handleCancelLeave = (): void => {
    cancelLeaveRequest({
      leaveRequestId: request.leaveRequestId,
      status: PolicyLeaveRequestStatus.CANCELLED
    });
  };

  return (
    <SmallModal
      isOpen={isOpen}
      onClose={onClose}
      modalHeader={translateText(["myLeaveRequests", "confirmCancellation"])}
      content={
        <p className="body1 text-black">
          {translateText(["myLeaveRequests", "confirmCancelDescription"])}
        </p>
      }
      buttons={{
        buttonRight: {
          variant: "error",
          onClick: handleCancelLeave,
          isLoading: isPending,
          icon: <CloseIcon />,
          iconPosition: "end",
          children: translateText([
            "myLeaveRequests",
            "confirmAndCancelRequestBtn"
          ])
        }
      }}
    />
  );
};

export default PolicyCancelLeaveModal;
