import { AxiosError } from "axios";

import { ErrorResponse } from "~community/common/types/CommonTypes";
import { EFFECTIVE_DATE_ERROR_KEYS } from "~community/leave/constants/leavePolicyConstants";
import {
  EmployeeLeavePolicyType,
  LeavePolicyType
} from "~community/leave/types/LeavePolicyTypes";

export const getEffectiveDateErrorMessage = (
  error: AxiosError<ErrorResponse["response"]["data"]>
): string => {
  const result = error.response?.data?.results?.[0];

  return EFFECTIVE_DATE_ERROR_KEYS.includes(result?.messageKey ?? "")
    ? (result?.message ?? "")
    : "";
};

export const findSupersededAssignment = (
  assignments: EmployeeLeavePolicyType[],
  selectedPolicy: LeavePolicyType
): EmployeeLeavePolicyType | undefined =>
  assignments.find(
    (assignment) =>
      assignment.leaveTypeId === selectedPolicy.leaveTypeId &&
      assignment.policyId !== selectedPolicy.id
  );

export const excludeAssignedPolicies = (
  policies: LeavePolicyType[],
  assignments: EmployeeLeavePolicyType[]
): LeavePolicyType[] => {
  const assignedPolicyIds = new Set(
    assignments.map((assignment) => assignment.policyId)
  );
  return policies.filter((policy) => !assignedPolicyIds.has(policy.id));
};
