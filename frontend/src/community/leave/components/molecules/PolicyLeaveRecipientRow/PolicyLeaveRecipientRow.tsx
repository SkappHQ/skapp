import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";
import PolicyMultiLevelRecipientsRow from "~community/leave/components/molecules/PolicyMultiLevelRecipientsRow/PolicyMultiLevelRecipientsRow";
import StatusPopupRow from "~community/leave/components/molecules/StatusPopupRow/StatusPopupRow";
import { PolicyLeaveRequestDetailType } from "~community/leave/types/PolicyLeaveReviewTypes";
import { toStatusPopupReviewer } from "~community/leave/utils/policyLeave/policyLeaveReviewUtils";

interface Props {
  request: PolicyLeaveRequestDetailType;
  showMultiLevel: boolean;
  isTopAligned: boolean;
}

const PolicyLeaveRecipientRow: FC<Props> = ({
  request,
  showMultiLevel,
  isTopAligned
}) => {
  const translateText = useTranslator(
    "leaveModule",
    "myRequests",
    "myLeaveRequests"
  );

  if (request.isMultiLevel === true && showMultiLevel) {
    return <PolicyMultiLevelRecipientsRow request={request} />;
  }

  return (
    <StatusPopupRow
      label={translateText(["recipient"])}
      isRecipient={true}
      styles={isTopAligned ? { alignItems: "flex-start" } : undefined}
      textStyles={isTopAligned ? { mt: "0.75rem" } : undefined}
      reviewer={toStatusPopupReviewer(request.reviewer)}
    />
  );
};

export default PolicyLeaveRecipientRow;
