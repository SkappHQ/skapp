import { FC } from "react";

import Table from "~community/common/components/molecules/HtmlTable/Table";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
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

  const getEffectiveDateCell = (row: BulkAssignPolicyPreviewRow) => {
    if (row.effectiveDate === null) {
      return (
        <span className="body2 text-secondary-text">
          {translateText(["previewHireDate"])}
        </span>
      );
    }
    if (row.isEffectiveDateInvalid) {
      return (
        <span className="body2 text-semantic-red-text">
          {translateText(["previewInvalidDate"], { date: row.effectiveDate })}
        </span>
      );
    }
    return <span className="body2 text-black">{row.effectiveDate}</span>;
  };

  const tableRows = rows.map((row, index) => ({
    id: index,
    employeeName: row.employeeName,
    policyName: row.policyName,
    effectiveDate: getEffectiveDateCell(row)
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
