import { SearchIcon } from "@skapp/skapp-ui";
import { FC } from "react";

import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  rows: GridRow[];
  searchTerm?: string;
}

const PendingLeaveRequestsTableView: FC<Props> = ({ rows, searchTerm }) => {
  const translateText = useTranslator("leaveModule", "pendingRequests");
  const translateAria = useTranslator(
    "leaveAria",
    "pendingRequests",
    "pendingLeaveRequestTable"
  );

  const tableHeaders: GridHeader[] = [
    {
      id: "employee",
      label: translateText(["employeeHeader"]),
      align: "left"
    },
    {
      id: "leaveDuration",
      label: translateText(["leaveDurationHeader"]),
      align: "left"
    },
    {
      id: "leaveType",
      label: translateText(["leaveTypeHeader"]),
      align: "left"
    },
    { id: "actions", label: "", align: "left" }
  ];

  return (
    <TableView
      tableName={TableNames.PENDING_LEAVE_REQUESTS}
      ariaLabel={{ regionAriaLabel: translateAria(["tableRegion"]) }}
      headers={tableHeaders}
      rows={rows}
      emptyState={{
        ...(searchTerm && {
          icon: <SearchIcon />,
          title: translateText(["noSearchResultsTitle"]),
          description: translateText(["noSearchResultsDescription"])
        })
      }}
    />
  );
};

export default PendingLeaveRequestsTableView;
