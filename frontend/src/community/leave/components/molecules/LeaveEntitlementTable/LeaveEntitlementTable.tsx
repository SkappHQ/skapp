import { type JSX, useMemo } from "react";
import { useShallow } from "zustand/react/shallow";

import Icon from "~community/common/components/atoms/Icon/Icon";
import AvatarChip from "~community/common/components/molecules/AvatarChip/AvatarChip";
import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  TableViewProps
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import {
  getAdjacentYearsWithCurrent,
  getYearDropdownOptions,
  isPastYear
} from "~community/common/utils/dateTimeUtils";
import { useGetAllLeaveEntitlements } from "~community/leave/api/LeaveEntitlementApi";
import { useGetLeaveTypes } from "~community/leave/api/LeaveTypesApi";
import { LeaveEntitlementModelTypes } from "~community/leave/enums/LeaveEntitlementEnums";
import { useLeaveStore } from "~community/leave/store/store";
import { LeaveEntitlementResponseType } from "~community/leave/types/LeaveEntitlementTypes";
import { exportLeaveBulkList } from "~community/leave/utils/leaveEntitlement/leaveEntitlementUtils";

interface Props {
  tableData: LeaveEntitlementResponseType | undefined;
  isFetching: boolean;
  searchTerm: string;
}

const LeaveEntitlementTable = ({
  tableData,
  isFetching,
  searchTerm
}: Props) => {
  const translateText = useTranslator("leaveModule", "leaveEntitlements");
  const translateAria = useTranslator("leaveAria");

  const {
    leaveEntitlementTableSelectedYear,
    setLeaveEntitlementTableSelectedYear,
    page,
    setPage,
    setLeaveEntitlementModalType
  } = useLeaveStore(
    useShallow((state) => ({
      leaveEntitlementTableSelectedYear:
        state.leaveEntitlementTableSelectedYear,
      setLeaveEntitlementTableSelectedYear:
        state.setLeaveEntitlementTableSelectedYear,
      page: state.page - 1,
      setPage: state.setPage,
      setLeaveEntitlementModalType: state.setLeaveEntitlementModalType
    }))
  );
  const { data: leaveTypes } = useGetLeaveTypes();

  const {
    data: allLeaveEntitlements,
    isPending: isAllLeaveEntitlementsPending
  } = useGetAllLeaveEntitlements(leaveEntitlementTableSelectedYear);

  const activeLeaveTypes = useMemo(() => {
    if (!leaveTypes) return [];

    return leaveTypes?.filter((type) => type.isActive);
  }, [leaveTypes]);

  const headers = useMemo(() => {
    const baseColumns: GridHeader[] = [
      { id: "name", label: translateText(["name"]), align: "left" }
    ];

    if (activeLeaveTypes === undefined || activeLeaveTypes.length === 0) {
      return baseColumns;
    }

    const columns = activeLeaveTypes?.map((leaveType) => ({
      id: leaveType?.name?.toLowerCase(),
      label: leaveType?.name?.toUpperCase()
    }));

    return [...baseColumns, ...columns];
  }, [activeLeaveTypes, translateText]);

  const rows = useMemo(() => {
    if (!tableData || !activeLeaveTypes) return [];

    return tableData.items.map((entitlement) => {
      const row: {
        id: number;
        name: JSX.Element;
        [key: string]: number | JSX.Element | string;
      } = {
        id: entitlement.employeeId,
        name: (
          <AvatarChip
            firstName={entitlement?.firstName}
            lastName={entitlement?.lastName}
            avatarUrl={entitlement?.authPic}
            isResponsiveLayout={true}
            chipStyles={{
              maxWidth: "100%",
              justifyContent: "flex-start"
            }}
            mediumScreenWidth={1024}
            smallScreenWidth={0}
          />
        )
      };

      activeLeaveTypes.forEach((leaveType) => {
        const columnKey = leaveType.name.toLowerCase();
        row[columnKey] = (
          <span aria-label="empty">
            <span aria-hidden={true}>-</span>
          </span>
        );
      });

      entitlement.entitlements.forEach((ent) => {
        const days = parseFloat(ent.totalDaysAllocated) || 0;
        const columnKey = ent.name.toLowerCase();

        if (Object.hasOwn(row, columnKey)) {
          row[columnKey] = (
            <span aria-label={`${days}`}>
              <span aria-hidden={true}>{days}</span>
            </span>
          );
        }
      });

      return row;
    });
  }, [tableData, activeLeaveTypes]);

  const isSearching = searchTerm.length !== 0;
  const hasRows = rows.length !== 0;
  const isAddEntitlementsVisible = !isPastYear(
    Number(leaveEntitlementTableSelectedYear)
  );

  const handleAddEntitlements = (): void => {
    setLeaveEntitlementModalType(LeaveEntitlementModelTypes.DOWNLOAD_CSV);
  };

  const handleExport = (): void => {
    exportLeaveBulkList(
      allLeaveEntitlements ?? [],
      leaveEntitlementTableSelectedYear
    );
  };

  const handlePageChange = (newPage: number): void => {
    setPage(newPage + 1);
  };

  const getPageAriaLabel = (pageNumber: number): string =>
    translateAria(["pagination", "page"], { page: pageNumber });

  const noDataEmptyState: TableViewProps["emptyState"] = {
    icon: <Icon name={IconName.MAGNIFYING_GLASS_ICON} />,
    title: translateText(["emptyScreen", "title"], {
      selectedYear: leaveEntitlementTableSelectedYear
    }),
    description: translateText(["emptyScreen", "description"]),
    ...(isAddEntitlementsVisible && {
      actions: [
        {
          label: translateText(["emptyScreen", "buttonText"]),
          onClick: handleAddEntitlements,
          variant: "primary"
        }
      ]
    })
  };

  const noSearchResultsEmptyState: TableViewProps["emptyState"] = {
    icon: <Icon name={IconName.MAGNIFYING_GLASS_ICON} />,
    title: translateText(["emptySearchResult", "title"]),
    description: translateText(["emptySearchResult", "description"])
  };

  return (
    <TableView
      className="body2"
      tableName={`${TableNames.LEAVE_ENTITLEMENTS} ${leaveEntitlementTableSelectedYear}`}
      ariaLabel={{
        regionAriaLabel: translateAria([
          "entitlement",
          "leaveEntitlementTable",
          "tableRegion"
        ]),
        paginationAriaLabel: translateAria([
          "entitlement",
          "leaveEntitlementTable",
          "pagination"
        ]),
        previousPageLabel: translateAria(["pagination", "previousPage"]),
        nextPageLabel: translateAria(["pagination", "nextPage"]),
        getPageAriaLabel
      }}
      headers={headers}
      rows={rows}
      isLoading={isFetching}
      skeletonRows={5}
      emptyState={isSearching ? noSearchResultsEmptyState : noDataEmptyState}
      pagination={{
        totalPages: tableData?.totalPages,
        currentPage: page,
        onPageChange: handlePageChange
      }}
      toolbar={{
        dropdown: {
          id: "leave-entitlement-table-year-dropdown",
          options: getYearDropdownOptions(getAdjacentYearsWithCurrent()),
          value: leaveEntitlementTableSelectedYear,
          onChange: setLeaveEntitlementTableSelectedYear,
          ariaLabel: translateAria([
            "entitlement",
            "leaveEntitlementTable",
            "select"
          ])
        },
        ...(hasRows && {
          exportButton: {
            children: translateText(["exportBtnTxt"]),
            isLoading: isAllLeaveEntitlementsPending,
            onClick: handleExport
          }
        })
      }}
    />
  );
};

export default LeaveEntitlementTable;
