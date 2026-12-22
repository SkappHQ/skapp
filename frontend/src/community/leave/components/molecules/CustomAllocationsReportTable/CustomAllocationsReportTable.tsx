import { Box, Typography } from "@mui/material";
import { BasicFilterStructure, SelectableItemList } from "@skapp/skapp-ui";
import { FC, useCallback, useEffect, useMemo, useState } from "react";

import IconChip from "~community/common/components/atoms/Chips/IconChip.tsx/IconChip";
import Icon from "~community/common/components/atoms/Icon/Icon";
import AvatarChip from "~community/common/components/molecules/AvatarChip/AvatarChip";
import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow,
  TableViewFilterContentArgs
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import { getRecentYearsInStrings } from "~community/common/utils/dateTimeUtils";
import {
  useGetEmployeeCustomAllocationReport,
  useGetEmployeeLeaveReportCSV
} from "~community/leave/api/LeaveReportApi";
import { useGetLeaveTypes } from "~community/leave/api/LeaveTypesApi";
import { SheetType } from "~community/leave/enums/LeaveReportEnums";
import { useLeaveStore } from "~community/leave/store/store";
import { downloadDataAsCSV } from "~community/leave/utils/leaveReport/exportReportUtils";

const CustomAllocationsReportTable: FC = () => {
  const translateText = useTranslator("leaveModule", "leaveReports");
  const translateFilterText = useTranslator("commonComponents", "filterButton");
  const translateAria = useTranslator(
    "leaveAria",
    "reports",
    "customAllocationsReportTable"
  );

  const [selectedLeaveTypes, setSelectedLeaveTypes] = useState<string[]>([]);

  const {
    reportsParams,
    setReportsParams,
    setReportsFilter,
    setReportsFilterOrder,
    setReportsFilterOrderIds,
    setReportsPagination,
    resetReportsParams,
    resetReportsFilter,
    resetReportsFilterOrder,
    resetReportsFilterOrderIds
  } = useLeaveStore();

  const { data: customAllocations, isLoading } =
    useGetEmployeeCustomAllocationReport(
      reportsParams.year,
      reportsParams.teamId,
      reportsParams.page,
      reportsParams.size,
      reportsParams.sortKey,
      reportsParams.sortOrder,
      reportsParams.leaveTypeId,
      !!reportsParams.teamId
    );

  const headerLabels: string[] = [
    "Member",
    "Team",
    "Leave Type",
    "Days",
    "Start Date",
    "End Date"
  ];

  const reportData = useGetEmployeeLeaveReportCSV(
    reportsParams.year,
    reportsParams.leaveTypeId,
    reportsParams.teamId,
    headerLabels,
    [],
    !!reportsParams.teamId
  );

  const { data: leaveTypes } = useGetLeaveTypes();

  const years = getRecentYearsInStrings();

  const leaveTypeButtons = useMemo(() => {
    return Array.isArray(leaveTypes)
      ? leaveTypes
          .filter((leaveType) => leaveType?.isActive)
          .map((leaveType) => ({
            id: leaveType?.typeId?.toString(),
            text: leaveType?.name
          }))
      : [];
  }, [leaveTypes]);

  const handleLeaveTypeFilter = (leaveType: { id: string; text: string }) => {
    const updatedTypes = selectedLeaveTypes.includes(leaveType.text)
      ? selectedLeaveTypes.filter((type) => type !== leaveType.text)
      : [...selectedLeaveTypes, leaveType.text];

    setSelectedLeaveTypes(updatedTypes);

    const updatedTypeIds = leaveTypeButtons
      .filter((button) => updatedTypes.includes(button.text))
      .map((button) => button.id);

    setReportsFilter("leaveType", updatedTypeIds);
    setReportsFilterOrder(updatedTypes);
    setReportsFilterOrderIds(updatedTypeIds);
  };

  const handleApplyFilters = () => {
    if (selectedLeaveTypes.length === 1) {
      const selectedTypeId = leaveTypeButtons.find(
        (button) => button.text === selectedLeaveTypes[0]
      )?.id;
      setReportsParams("leaveTypeId", selectedTypeId || selectedLeaveTypes[0]);
    } else {
      const selectedTypeIds = selectedLeaveTypes
        .map(
          (type) => leaveTypeButtons.find((button) => button.text === type)?.id
        )
        .filter(Boolean);
      setReportsParams("leaveTypeId", selectedTypeIds);
    }

    setReportsParams("page", 0);
  };

  const handleResetFilters = (): void => {
    setSelectedLeaveTypes([]);
    resetReportsParams();
    resetReportsFilter();
    resetReportsFilterOrder();
    resetReportsFilterOrderIds();
  };

  useEffect(() => {
    return () => {
      resetReportsParams();
      resetReportsFilter();
      resetReportsFilterOrder();
      resetReportsFilterOrderIds();
    };
  }, [
    resetReportsFilter,
    resetReportsFilterOrder,
    resetReportsFilterOrderIds,
    resetReportsParams
  ]);

  const tableHeaders: GridHeader[] = [
    { id: "member", label: translateText(["memberColumn"]), align: "left" },
    { id: "team", label: translateText(["teamColumn"]), align: "left" },
    {
      id: "leaveType",
      label: translateText(["leaveTypeColumn"]),
      align: "left"
    },
    { id: "days", label: translateText(["daysColumn"]), align: "left" },
    { id: "startDate", label: translateText(["fromColumn"]), align: "left" },
    { id: "endDate", label: translateText(["toColumn"]), align: "left" }
  ];

  const handleYearChange = (year: string): void => {
    setReportsParams("year", year);
  };

  const transformToTableRows = useCallback((): GridRow[] => {
    return (
      customAllocations?.data?.results[0]?.items?.map(
        (leaveAllocation: any) => {
          return {
            id: `${leaveAllocation.employeeId}-${leaveAllocation.leaveType}-${leaveAllocation.startDate}`,
            member: (
              <Box width="100%">
                <AvatarChip
                  firstName={leaveAllocation?.firstName}
                  lastName={leaveAllocation?.lastName}
                  avatarUrl={leaveAllocation?.authPic}
                  chipStyles={{ maxWidth: "fit-content" }}
                />
              </Box>
            ),
            team: (
              <Typography variant="body1">
                {leaveAllocation?.teams || "-"}
              </Typography>
            ),
            leaveType: (
              <IconChip
                icon={leaveAllocation.leaveTypeEmoji}
                label={leaveAllocation.leaveType}
              />
            ),
            days: (
              <Typography variant="body1">{leaveAllocation.days}</Typography>
            ),
            startDate: (
              <Typography variant="body1">
                {leaveAllocation.startDate || "-"}
              </Typography>
            ),
            endDate: (
              <Typography variant="body1">
                {leaveAllocation.endDate || "-"}
              </Typography>
            )
          };
        }
      ) || []
    );
  }, [customAllocations?.data.results]);

  const handleLeaveTypeChipClick = (leaveTypeText: string): void => {
    const leaveType = leaveTypeButtons.find(
      (btn) => btn.text === leaveTypeText
    );
    if (leaveType) {
      handleLeaveTypeFilter(leaveType);
    }
  };

  const renderFilterContent = ({ onClose }: TableViewFilterContentArgs) => {
    const handleApplyClick = (): void => {
      handleApplyFilters();
      onClose();
    };

    const handleResetClick = (): void => {
      handleResetFilters();
      onClose();
    };

    return (
      <BasicFilterStructure
        title={translateFilterText(["title"])}
        resetButtonProps={{
          onClick: handleResetClick,
          disabled: selectedLeaveTypes.length === 0,
          children: translateFilterText(["resetBtn"])
        }}
        applyButtonProps={{
          onClick: handleApplyClick,
          children: translateFilterText(["applyBtn"])
        }}
      >
        <SelectableItemList
          title={translateText(["filterPopperLeaveTypeTitle"])}
          items={leaveTypeButtons.map((leaveType) => ({
            label: leaveType.text,
            value: leaveType.text
          }))}
          selectedValues={selectedLeaveTypes}
          onChipClick={handleLeaveTypeChipClick}
          className="max-h-full"
        />
      </BasicFilterStructure>
    );
  };

  const handleExport = (): void => {
    if (reportData) {
      downloadDataAsCSV(reportData, headerLabels, SheetType.CustomAllocation);
    }
  };

  const getPageAriaLabel = (page: number): string =>
    translateAria(["page"], { page });

  return (
    <TableView
      className="body2"
      tableName={TableNames.CUSTOM_ALLOCATIONS_REPORT}
      ariaLabel={{
        regionAriaLabel: translateAria(["tableRegion"]),
        paginationAriaLabel: translateAria(["pagination"]),
        previousPageLabel: translateAria(["previousPage"]),
        nextPageLabel: translateAria(["nextPage"]),
        getPageAriaLabel
      }}
      headers={tableHeaders}
      rows={transformToTableRows()}
      isLoading={isLoading}
      skeletonRows={5}
      emptyState={{
        icon: <Icon name={IconName.MAGNIFYING_GLASS_ICON} />,
        title: translateText(["emptyScreenTitle"]),
        description: translateText(["emptyScreenDescription"])
      }}
      pagination={{
        totalPages: customAllocations?.data?.results[0]?.totalPages,
        currentPage: reportsParams.page,
        onPageChange: setReportsPagination
      }}
      toolbar={{
        dropdown: {
          id: "custom-allocations-report-table-year-filter",
          options: years.map((year) => ({
            id: year.value,
            label: year.label,
            value: year.value
          })),
          value: reportsParams.year,
          onChange: handleYearChange,
          ariaLabel: translateAria(["selectYear"])
        },
        exportButton: {
          children: translateText(["exportBtnTxt"]),
          onClick: handleExport
        }
      }}
      filter={{
        filterCount: selectedLeaveTypes.length,
        filterButtonAriaLabel: translateAria(["filterButton"]),
        popoverId: "custom-allocations-report-filter",
        filterContent: renderFilterContent
      }}
    />
  );
};

export default CustomAllocationsReportTable;
