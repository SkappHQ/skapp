import { BasicFilterStructure, SelectableItemList } from "@skapp/skapp-ui";
import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  FilterOption,
  LeaveReportStatusFilter
} from "~community/leave/types/LeaveReportTypes";

interface Props {
  leaveTypeButtons: FilterOption[];
  selectedLeaveTypes: string[];
  onLeaveTypeClick: (leaveType: FilterOption) => void;
  statusFilter?: LeaveReportStatusFilter;
  onApply: () => void;
  onReset: () => void;
  onClose: () => void;
}

const LeaveReportFilterBody: FC<Props> = ({
  leaveTypeButtons,
  selectedLeaveTypes,
  onLeaveTypeClick,
  statusFilter,
  onApply,
  onReset,
  onClose
}) => {
  const translateText = useTranslator("leaveModule", "leaveReports");
  const translateFilterText = useTranslator("commonComponents", "filterButton");

  const handleLeaveTypeChipClick = (leaveTypeText: string): void => {
    const leaveType = leaveTypeButtons.find(
      (button) => button.text === leaveTypeText
    );
    if (leaveType) {
      onLeaveTypeClick(leaveType);
    }
  };

  const handleStatusChipClick = (statusText: string): void => {
    if (!statusFilter) {
      return;
    }

    const status = statusFilter.buttons.find(
      (button) => button.text === statusText
    );
    if (status) {
      statusFilter.onClick(status);
    }
  };

  const handleApplyClick = (): void => {
    onApply();
    onClose();
  };

  const handleResetClick = (): void => {
    onReset();
    onClose();
  };

  return (
    <BasicFilterStructure
      title={translateFilterText(["title"])}
      resetButtonProps={{
        onClick: handleResetClick,
        disabled:
          selectedLeaveTypes.length === 0 &&
          !statusFilter?.selectedValues.length,
        children: translateFilterText(["resetBtn"])
      }}
      applyButtonProps={{
        onClick: handleApplyClick,
        children: translateFilterText(["applyBtn"])
      }}
    >
      {statusFilter && (
        <SelectableItemList
          title={translateText(["filterPopperLeaveStatusTitle"])}
          items={statusFilter.buttons.map((status) => ({
            label: status.text,
            value: status.text
          }))}
          selectedValues={statusFilter.selectedValues}
          onChipClick={handleStatusChipClick}
          className="max-h-full"
        />
      )}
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

export default LeaveReportFilterBody;
