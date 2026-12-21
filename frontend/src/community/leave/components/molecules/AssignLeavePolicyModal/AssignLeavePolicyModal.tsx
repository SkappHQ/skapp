import { SmallModal } from "@skapp/skapp-ui";
import { AxiosError } from "axios";
import { DateTime } from "luxon";
import { FC, useMemo, useState } from "react";

import { MEDIUM_DATE_FORMAT } from "~community/common/constants/timeConstants";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { ErrorResponse } from "~community/common/types/CommonTypes";
import { useGetLeavePoliciesInfinite } from "~community/leave/api/LeavePolicyApi";
import {
  useAssignLeavePolicy,
  useGetEmployeeLeavePolicies
} from "~community/leave/api/LeavePolicyAssignmentApi";
import AssignLeavePolicyForm, {
  PolicyOption
} from "~community/leave/components/molecules/AssignLeavePolicyModal/AssignLeavePolicyForm";
import ReplaceLeavePolicyModal from "~community/leave/components/molecules/ReplaceLeavePolicyModal/ReplaceLeavePolicyModal";
import SetJoinDateModal from "~community/leave/components/molecules/SetJoinDateModal/SetJoinDateModal";
import { UNPAGINATED_SIZE } from "~community/leave/constants/policyLeaveTypeConstants";
import useCanSetJoinDate from "~community/leave/hooks/useCanSetJoinDate";
import {
  EffectiveDateType,
  LeaveLawType,
  LeavePolicyStatus,
  LeavePolicyType,
  PolicyType
} from "~community/leave/types/LeavePolicyTypes";
import { buildAccrualPreview } from "~community/leave/utils/accrualPreviewUtils";
import {
  excludeAssignedPolicies,
  findSupersededAssignment,
  getEffectiveDateErrorMessage
} from "~community/leave/utils/leavePolicy/leavePolicyAssignmentUtils";
import { useGetEmployeeById } from "~community/people/api/PeopleApi";

interface Props {
  employeeId: number;
  employeeName: string;
  isOpen: boolean;
  onClose: () => void;
}

const AssignLeavePolicyModal: FC<Props> = ({
  employeeId,
  employeeName,
  isOpen,
  onClose
}) => {
  const translateText = useTranslator("leaveModule", "leavePolicyAssignment");
  const { setToastMessage } = useToast();
  const canSetJoinDate = useCanSetJoinDate();

  const [selectedPolicyId, setSelectedPolicyId] = useState<string>("");
  const [selectedEffectiveDateType, setSelectedEffectiveDateType] =
    useState<EffectiveDateType>();
  const [specificDate, setSpecificDate] = useState<string>("");
  const [specificDateError, setSpecificDateError] = useState<string>("");
  const [isSetJoinDateOpen, setIsSetJoinDateOpen] = useState<boolean>(false);
  const [isReplaceModalOpen, setIsReplaceModalOpen] = useState<boolean>(false);

  const { data: employee, isLoading: isEmployeeLoading } =
    useGetEmployeeById(employeeId);

  const joinedDate = employee?.employment?.employmentDetails?.joinedDate;

  const isJoinDateMissing = !!employee && !joinedDate;

  const isJoinDateBlocked = isJoinDateMissing && !canSetJoinDate;

  const defaultEffectiveDateType = isJoinDateBlocked
    ? EffectiveDateType.SPECIFIC
    : EffectiveDateType.JOIN_DATE;

  const effectiveDateType =
    selectedEffectiveDateType ??
    (isEmployeeLoading ? undefined : defaultEffectiveDateType);

  const isJoinDateSelected = effectiveDateType === EffectiveDateType.JOIN_DATE;

  const needsJoinDate =
    isJoinDateSelected && isJoinDateMissing && canSetJoinDate;

  const isJoinDateErrorVisible = isJoinDateSelected && isJoinDateBlocked;

  const { data: policyPages } = useGetLeavePoliciesInfinite({
    searchKeyword: "",
    leaveTypeId: "",
    size: UNPAGINATED_SIZE,
    enabled: isOpen
  });

  const {
    data: existingAssignmentsPage,
    isSuccess: isExistingAssignmentsLoaded
  } = useGetEmployeeLeavePolicies(employeeId, 0, UNPAGINATED_SIZE, isOpen);

  const assignablePolicies: LeavePolicyType[] = useMemo(
    () =>
      isExistingAssignmentsLoaded
        ? excludeAssignedPolicies(
            (
              policyPages?.pages?.flatMap((page) => page?.items ?? []) ?? []
            ).filter((policy) => policy.status === LeavePolicyStatus.ACTIVE),
            existingAssignmentsPage.items
          )
        : [],
    [policyPages, existingAssignmentsPage, isExistingAssignmentsLoaded]
  );

  const policyOptions: PolicyOption[] = useMemo(
    () =>
      assignablePolicies.map((policy) => ({
        id: String(policy.id),
        label: policy.name,
        value: String(policy.id)
      })),
    [assignablePolicies]
  );

  const resetForm = (): void => {
    setSelectedPolicyId("");
    setSelectedEffectiveDateType(undefined);
    setSpecificDate("");
    setSpecificDateError("");
    setIsReplaceModalOpen(false);
  };

  const handleClose = (): void => {
    resetForm();
    onClose();
  };

  const selectedPolicy = useMemo(
    () =>
      assignablePolicies.find(
        (policy) => String(policy.id) === selectedPolicyId
      ),
    [assignablePolicies, selectedPolicyId]
  );

  const isJoinDateOnly =
    selectedPolicy?.lawType ===
    LeaveLawType.SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT;

  const handlePolicyChange = (policyId: string): void => {
    setSelectedPolicyId(policyId);
    const policy = assignablePolicies.find(
      (assignablePolicy) => String(assignablePolicy.id) === policyId
    );
    if (
      policy?.lawType === LeaveLawType.SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT
    ) {
      setSelectedEffectiveDateType(EffectiveDateType.JOIN_DATE);
      setSpecificDate("");
      setSpecificDateError("");
    }
  };

  const effectiveSelectedPolicyId = selectedPolicy ? selectedPolicyId : "";

  const selectedPolicyName = selectedPolicy?.name ?? "";

  const previewStartISO = useMemo(
    () =>
      effectiveDateType === EffectiveDateType.SPECIFIC
        ? specificDate
        : joinedDate,
    [effectiveDateType, specificDate, joinedDate]
  );

  const effectiveDateLabel = previewStartISO
    ? DateTime.fromISO(previewStartISO).toFormat(MEDIUM_DATE_FORMAT)
    : "";

  const joinDateLabel = joinedDate
    ? DateTime.fromISO(joinedDate).toFormat(MEDIUM_DATE_FORMAT)
    : "";

  const accrualPreview = useMemo(
    () =>
      selectedPolicy?.policyType === PolicyType.ACCRUAL
        ? buildAccrualPreview(selectedPolicy, previewStartISO)
        : [],
    [selectedPolicy, previewStartISO]
  );

  const isFlexiblePolicy = selectedPolicy?.policyType === PolicyType.FLEXIBLE;

  const employeeSubject =
    employeeName || translateText(["employeeFallbackSubject"]);

  const supersededAssignment = useMemo(
    () =>
      selectedPolicy
        ? findSupersededAssignment(
            existingAssignmentsPage?.items ?? [],
            selectedPolicy
          )
        : undefined,
    [selectedPolicy, existingAssignmentsPage]
  );

  const isReplaceConfirmOpen = isReplaceModalOpen && !!supersededAssignment;

  const joinDateWarning = needsJoinDate
    ? translateText(["assignModal", "joinDateMissingLabel"], {
        employeeName: employeeSubject
      })
    : "";

  const handleEffectiveDateTypeChange = (type: EffectiveDateType): void => {
    setSelectedEffectiveDateType(type);
    setSpecificDateError("");
  };

  const handleSpecificDateChange = (isoDate: string): void => {
    setSpecificDate(isoDate);
    setSpecificDateError("");
  };

  const onAssignSuccess = (): void => {
    setToastMessage({
      open: true,
      toastType: ToastType.SUCCESS,
      title: translateText(["assignSuccessTitle"]),
      description: translateText(["assignSuccessDescription"], {
        policyName: selectedPolicyName,
        employeeName: employeeSubject,
        effectiveDate: effectiveDateLabel
      }),
      isIcon: true
    });
    handleClose();
  };

  const onAssignError = (
    error: AxiosError<ErrorResponse["response"]["data"]>
  ): void => {
    setIsReplaceModalOpen(false);

    const effectiveDateError = getEffectiveDateErrorMessage(error);
    if (effectiveDateError) {
      setSpecificDateError(effectiveDateError);
      return;
    }

    setToastMessage({
      open: true,
      toastType: ToastType.ERROR,
      title: translateText(["errorTitle"]),
      description: translateText(["assignErrorDescription"]),
      isIcon: true
    });
  };

  const { mutate: assignLeavePolicy, isPending } = useAssignLeavePolicy(
    onAssignSuccess,
    onAssignError
  );

  const handleSave = (): void => {
    if (!selectedPolicy || !effectiveDateType || isJoinDateErrorVisible) {
      return;
    }
    if (effectiveDateType === EffectiveDateType.SPECIFIC && !specificDate) {
      setSpecificDateError(
        translateText(["assignModal", "specificDateRequired"])
      );
      return;
    }
    if (supersededAssignment) {
      setIsReplaceModalOpen(true);
      return;
    }
    handleAssign();
  };

  const handleAssign = (): void => {
    if (!selectedPolicy || !effectiveDateType) {
      return;
    }
    assignLeavePolicy({
      employeeId,
      policyId: selectedPolicy.id,
      effectiveDateType,
      ...(effectiveDateType === EffectiveDateType.SPECIFIC
        ? { specificDate }
        : {})
    });
  };

  const handleReplaceModalClose = (): void => {
    setIsReplaceModalOpen(false);
  };

  const isSaveDisabled =
    !effectiveSelectedPolicyId || isPending || isEmployeeLoading;

  return (
    <>
      <SmallModal
        isOpen={isOpen && !isSetJoinDateOpen && !isReplaceConfirmOpen}
        onClose={handleClose}
        modalHeader={translateText(["assignModal", "title"])}
        content={
          <AssignLeavePolicyForm
            selectedPolicyId={effectiveSelectedPolicyId}
            policyOptions={policyOptions}
            onPolicyChange={handlePolicyChange}
            effectiveDateType={effectiveDateType}
            onEffectiveDateTypeChange={handleEffectiveDateTypeChange}
            joinDateLabel={joinDateLabel}
            specificDate={specificDate}
            specificDateError={specificDateError}
            onSpecificDateChange={handleSpecificDateChange}
            accrualPreview={accrualPreview}
            isFlexiblePolicy={isFlexiblePolicy}
            joinDateWarning={joinDateWarning}
            isJoinDateErrorVisible={isJoinDateErrorVisible}
            isJoinDateOnly={isJoinDateOnly}
          />
        }
        buttons={{
          buttonLeft: {
            variant: "tertiary",
            onClick: handleClose,
            disabled: isPending,
            children: translateText(["assignModal", "cancelBtnTxt"])
          },
          buttonRight: needsJoinDate
            ? {
                variant: "primary",
                onClick: () => setIsSetJoinDateOpen(true),
                disabled: isEmployeeLoading,
                children: translateText(["assignModal", "saveBtnTxt"])
              }
            : {
                variant: "primary",
                onClick: handleSave,
                disabled: isSaveDisabled,
                isLoading: isPending,
                children: translateText(["assignModal", "saveBtnTxt"])
              }
        }}
      />
      {supersededAssignment && (
        <ReplaceLeavePolicyModal
          isOpen={isOpen && isReplaceConfirmOpen}
          employeeName={employeeSubject}
          leaveType={supersededAssignment.leaveTypeName}
          isPending={isPending}
          onCancel={handleReplaceModalClose}
          onConfirm={handleAssign}
        />
      )}
      <SetJoinDateModal
        employeeId={employeeId}
        isOpen={isSetJoinDateOpen}
        onClose={() => setIsSetJoinDateOpen(false)}
      />
    </>
  );
};

export default AssignLeavePolicyModal;
