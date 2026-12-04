import { FC } from "react";

import Table from "~community/common/components/molecules/HtmlTable/Table";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import BulkAssignPolicyEffectiveDateCell from "~community/leave/components/molecules/BulkAssignPolicyModals/BulkAssignPolicyEffectiveDateCell";
import { BulkAssignPolicyPreviewRow } from "~community/leave/types/LeavePolicyTypes";

interface Props {
  rows: BulkAssignPolicyPreviewRow[];
}

const BulkAssignPolicyPreviewTable: FC<Props> = ({ rows }) => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "bulkAssignModal"
  );

  const headers = [
    { id: "employeeName", label: translateText(["previewEmployeeColumn"]) },
    { id: "policyName", label: translateText(["previewPolicyColumn"]) },
    {
      id: "effectiveDate",
      label: translateText(["previewEffectiveDateColumn"])
    }
  ];

  const tableRows = rows.map((row, index) => ({
    id: index,
    employeeName: row.employeeName,
    policyName: row.policyName,
    effectiveDate: (
      <BulkAssignPolicyEffectiveDateCell
        effectiveDate={row.effectiveDate}
        isEffectiveDateInvalid={row.isEffectiveDateInvalid}
      />
    )
  }));

  return (
    <Table
      tableName={TableNames.BULK_ASSIGN_LEAVE_POLICIES}
      headers={headers}
      rows={tableRows}
      tableFoot={{ pagination: { isEnabled: false } }}
    />
  );
};

export default BulkAssignPolicyPreviewTable;
