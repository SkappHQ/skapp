import { CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { FC, useEffect } from "react";

import { ToastType } from "~community/common/enums/ComponentEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { useCancelLeaveRequest } from "~community/leave/api/MyRequestApi";
import { useLeaveStore } from "~community/leave/store/store";
import { EmployeeLeaveStatusPopupTypes } from "~community/leave/types/EmployeeLeaveRequestTypes";
import useGoogleAnalyticsEvent from "~enterprise/common/hooks/useGoogleAnalyticsEvent";
import { GoogleAnalyticsTypes } from "~enterprise/common/types/GoogleAnalyticsTypes";

interface Props {
  isOpen: boolean;
  onClose: () => void;
  setPopupType: (type: EmployeeLeaveStatusPopupTypes) => void;
}

const EmployeeConfirmCancelLeavePopup: FC<Props> = ({
  isOpen,
  onClose,
  setPopupType
}) => {
  const { employeeLeaveRequestData, selectedYear } = useLeaveStore(
    (state) => state
  );
  const { setToastMessage } = useToast();
  const translateText = useTranslator("leaveModule", "myRequests");
  const {
    mutate: employeeCancelLeaveRequest,
    isSuccess: isCancellationSuccess,
    isError: isCancellationError,
    isPending: isCancellationPending
  } = useCancelLeaveRequest(selectedYear);

  const { sendEvent } = useGoogleAnalyticsEvent();

  useEffect(() => {
    if (isCancellationSuccess) {
      setPopupType(EmployeeLeaveStatusPopupTypes.CANCELLED_SUMMARY);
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
    }
    if (isCancellationError) {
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
  }, [isCancellationSuccess, isCancellationError]);

  const handleCancelLeave = (): void => {
    const data = { id: employeeLeaveRequestData?.leaveRequestId };
    employeeCancelLeaveRequest(data);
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
          isLoading: isCancellationPending,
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

export default EmployeeConfirmCancelLeavePopup;
