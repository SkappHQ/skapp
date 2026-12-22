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
  onLeaveTypeChipClick: (leaveTypeText: string) => void;
  leaveStatusButtons?: FilterOption[];
  selectedStatuses?: string[];
  onStatusChipClick?: (statusText: string) => void;
  onApply: () => void;
  onReset: () => void;
  onClose: () => void;
}

const LeaveReportFilterBody: FC<Props> = ({
  leaveTypeButtons,
  selectedLeaveTypes,
  onLeaveTypeChipClick,
  leaveStatusButtons,
  selectedStatuses,
  onStatusChipClick,
  onApply,
  onReset,
  onClose
}) => {
  const translateText = useTranslator("leaveModule", "leaveReports");
  const translateFilterText = useTranslator("commonComponents", "filterButton");

  const hasStatusFilter =
    leaveStatusButtons && selectedStatuses && onStatusChipClick;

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
          onChipClick={onStatusChipClick}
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
        onChipClick={onLeaveTypeChipClick}
        className="max-h-full"
      />
    </BasicFilterStructure>
  );
};

export default LeaveReportFilterBody;
