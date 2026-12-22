import { BasicFilterStructure, SelectableItemList } from "@skapp/skapp-ui";
import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";

interface FilterOption {
  id: string;
  text: string;
}

interface Props {
  leaveTypeButtons: FilterOption[];
  selectedLeaveTypes: string[];
  onLeaveTypeClick: (leaveType: FilterOption) => void;
  leaveStatusButtons?: FilterOption[];
  selectedStatuses?: string[];
  onStatusClick?: (status: FilterOption) => void;
  onApply: () => void;
  onReset: () => void;
  onClose: () => void;
}

const LeaveReportFilterBody: FC<Props> = ({
  leaveTypeButtons,
  selectedLeaveTypes,
  onLeaveTypeClick,
  leaveStatusButtons,
  selectedStatuses,
  onStatusClick,
  onApply,
  onReset,
  onClose
}) => {
  const translateText = useTranslator("leaveModule", "leaveReports");
  const translateFilterText = useTranslator("commonComponents", "filterButton");

  const hasStatusFilter =
    leaveStatusButtons && selectedStatuses && onStatusClick;

  const handleLeaveTypeChipClick = (leaveTypeText: string): void => {
    const leaveType = leaveTypeButtons.find(
      (button) => button.text === leaveTypeText
    );
    if (leaveType) {
      onLeaveTypeClick(leaveType);
    }
  };

  const handleStatusChipClick = (statusText: string): void => {
    const status = leaveStatusButtons?.find(
      (button) => button.text === statusText
    );
    if (status && onStatusClick) {
      onStatusClick(status);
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
          (!selectedStatuses || selectedStatuses.length === 0),
        children: translateFilterText(["resetBtn"])
      }}
      applyButtonProps={{
        onClick: handleApplyClick,
        children: translateFilterText(["applyBtn"])
      }}
    >
      {hasStatusFilter && (
        <SelectableItemList
          title={translateText(["filterPopperLeaveStatusTitle"])}
          items={leaveStatusButtons.map((status) => ({
            label: status.text,
            value: status.text
          }))}
          selectedValues={selectedStatuses}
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
