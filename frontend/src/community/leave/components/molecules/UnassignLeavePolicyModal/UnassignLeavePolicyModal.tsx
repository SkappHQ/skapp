import { CloseIcon, SmallModal, YellowWarningIcon } from "@skapp/skapp-ui";
import { FC } from "react";

import { ToastType } from "~community/common/enums/ComponentEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { useUnassignLeavePolicy } from "~community/leave/api/LeavePolicyAssignmentApi";
import { EmployeeLeavePolicyType } from "~community/leave/types/LeavePolicyTypes";

interface Props {
  employeeLeavePolicy: EmployeeLeavePolicyType | null;
  employeeName: string;
  isOpen: boolean;
  onClose: () => void;
}

const UnassignLeavePolicyModal: FC<Props> = ({
  employeeLeavePolicy,
  employeeName,
  isOpen,
  onClose
}) => {
  const translateText = useTranslator("leaveModule", "leavePolicyAssignment");
  const { setToastMessage } = useToast();

  const onUnassignSuccess = (): void => {
    setToastMessage({
      open: true,
      toastType: ToastType.SUCCESS,
      title: translateText(["unassignSuccessTitle"]),
      description: translateText(["unassignSuccessDescription"], {
        policyName: employeeLeavePolicy?.policyName ?? ""
      }),
      isIcon: true
    });
    onClose();
  };

  const onUnassignError = (): void => {
    setToastMessage({
      open: true,
      toastType: ToastType.ERROR,
      title: translateText(["errorTitle"]),
      description: translateText(["unassignErrorDescription"]),
      isIcon: true
    });
  };

  const { mutate: unassignLeavePolicy, isPending } = useUnassignLeavePolicy(
    onUnassignSuccess,
    onUnassignError
  );

  const handleUnassign = (): void => {
    if (!employeeLeavePolicy) {
      return;
    }
    unassignLeavePolicy({
      employeeId: employeeLeavePolicy.employeeId,
      policyId: employeeLeavePolicy.policyId
    });
  };

  if (!employeeLeavePolicy) {
    return null;
  }

  return (
    <SmallModal
      isOpen={isOpen}
      onClose={onClose}
      modalHeader={translateText(["unassignModal", "title"])}
      content={
        <div className="flex flex-col gap-4">
          <div
            role="note"
            className="flex items-center gap-3 rounded-lg bg-semantic-amber-background px-4 py-3"
          >
            <YellowWarningIcon aria-hidden="true" className="size-4 shrink-0" />
            <div>
              <p className="subtitle3 text-black">
                {translateText(["unassignModal", "irreversibleNotice"])}
              </p>
              <p className="body2 text-black">
                {translateText(["unassignModal", "recommendationNotice"])}
              </p>
            </div>
          </div>
          <div className="body1 text-black">
            <p>{translateText(["unassignModal", "descriptionIntro"])}</p>
            <ul className="list-disc pl-6">
              <li>
                {translateText(["unassignModal", "descriptionEntitlement"], {
                  employeeName,
                  leaveType: employeeLeavePolicy.leaveTypeName
                })}
              </li>
              <li>
                {translateText(["unassignModal", "descriptionCancelPending"])}
              </li>
              <li>
                {translateText(["unassignModal", "descriptionRevokeApproved"])}
              </li>
              <li>
                {translateText(["unassignModal", "descriptionRetainPast"])}
              </li>
            </ul>
          </div>
        </div>
      }
      buttons={{
        buttonLeft: {
          variant: "tertiary",
          onClick: onClose,
          disabled: isPending,
          icon: <CloseIcon />,
          iconPosition: "end",
          children: translateText(["unassignModal", "cancelBtnTxt"])
        },
        buttonRight: {
          variant: "error",
          onClick: handleUnassign,
          disabled: isPending,
          isLoading: isPending,
          children: translateText(["unassignModal", "unassignBtnTxt"])
        }
      }}
    />
  );
};

export default UnassignLeavePolicyModal;
