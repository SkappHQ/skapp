import { AxiosError } from "axios";

import {
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES
} from "~community/common/constants/errorMessageKeys";
import { ErrorResponse } from "~community/common/types/CommonTypes";
import {
  EmployeeLeavePolicyType,
  LeavePolicyType
} from "~community/leave/types/LeavePolicyTypes";

const EFFECTIVE_DATE_ERROR_KEYS: string[] = [
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
  LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES
];

export const getEffectiveDateErrorMessage = (error: AxiosError): string => {
  const errorData = error.response?.data as
    | ErrorResponse["response"]["data"]
    | undefined;
  const result = errorData?.results?.[0];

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
