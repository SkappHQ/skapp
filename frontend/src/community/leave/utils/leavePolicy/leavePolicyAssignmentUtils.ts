import {
  EmployeeLeavePolicyType,
  LeavePolicyType
} from "~community/leave/types/LeavePolicyTypes";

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
