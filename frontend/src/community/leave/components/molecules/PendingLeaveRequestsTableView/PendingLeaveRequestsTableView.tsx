import { FC } from "react";

import Icon from "~community/common/components/atoms/Icon/Icon";
import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";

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
        icon: <Icon name={IconName.MAGNIFYING_GLASS_ICON} />,
        ...(searchTerm && {
          title: translateText(["noSearchResultsTitle"]),
          description: translateText(["noSearchResultsDescription"])
        })
      }}
    />
  );
};

export default PendingLeaveRequestsTableView;
