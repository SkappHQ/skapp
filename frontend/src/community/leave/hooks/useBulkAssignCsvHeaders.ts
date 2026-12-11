import { useTranslator } from "~community/common/hooks/useTranslator";
import { BULK_ASSIGN_EFFECTIVE_DATE_FORMAT } from "~community/leave/constants/leavePolicyConstants";
import { BulkAssignCsvHeaders } from "~community/leave/types/LeavePolicyTypes";

const useBulkAssignCsvHeaders = (): BulkAssignCsvHeaders => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "bulkAssignModal"
  );

  return {
    employeeEmail: translateText(["employeeEmailHeader"]),
    policyName: translateText(["policyNameHeader"]),
    effectiveDate: translateText(["effectiveDateHeader"], {
      format: BULK_ASSIGN_EFFECTIVE_DATE_FORMAT
    })
  };
};

export default useBulkAssignCsvHeaders;
