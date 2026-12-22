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
import { useLeaveStore } from "~community/leave/store/store";
import { carryForwardTableDataType } from "~community/leave/types/LeaveCarryForwardTypes";
import { downloadCarryForwardDataCSV } from "~community/leave/utils/CarryForwardUtils";

interface Props {
  isRecordLoading?: boolean;
  rows: carryForwardTableDataType[];
  exportRows: carryForwardTableDataType[];
  headers: { label: string; id: number }[];
  totalPage: number;
}

const CarryForwardTable: FC<Props> = ({
  isRecordLoading,
  rows,
  exportRows,
  headers,
  totalPage
}) => {
  const translateTexts = useTranslator("leaveModule", "leaveCarryForward");
  const translateAria = useTranslator("leaveAria");

  const { carryForwardPagination, setCarryForwardPagination } = useLeaveStore(
    (state) => state
  );

  const tableHeaders: GridHeader[] = [
    { id: "name", label: translateTexts(["name"]), align: "left" },
    ...headers.map((header) => ({
      id: header.id,
      label: header.label.toLocaleUpperCase()
    }))
  ];

  const tableRows: GridRow[] = rows.map((row) => ({
    ...row,
    id: row.employeeId
  }));

  const getPageAriaLabel = (page: number): string =>
    translateAria(["pagination", "page"], { page });

  const handleExport = (): void => {
    downloadCarryForwardDataCSV(exportRows, headers);
  };

  return (
    <TableView
      className="body2"
      tableName={TableNames.CARRY_FORWARD_BALANCES}
      ariaLabel={{
        regionAriaLabel: translateAria([
          "entitlement",
          "carryForwardTable",
          "tableRegion"
        ]),
        paginationAriaLabel: translateAria([
          "entitlement",
          "carryForwardTable",
          "pagination"
        ]),
        previousPageLabel: translateAria(["pagination", "previousPage"]),
        nextPageLabel: translateAria(["pagination", "nextPage"]),
        getPageAriaLabel
      }}
      headers={tableHeaders}
      rows={tableRows}
      isLoading={isRecordLoading}
      emptyState={{
        icon: <Icon name={IconName.MAGNIFYING_GLASS_ICON} />,
        title: translateTexts(["noTimeEntryTitle"]),
        description: translateTexts(["noTimeEntryDes"])
      }}
      pagination={{
        totalPages: totalPage,
        currentPage: carryForwardPagination.page,
        onPageChange: setCarryForwardPagination
      }}
      toolbar={{
        exportButton: {
          children: translateTexts(["exportBtnTxt"]),
          onClick: handleExport
        }
      }}
    />
  );
};

export default CarryForwardTable;
