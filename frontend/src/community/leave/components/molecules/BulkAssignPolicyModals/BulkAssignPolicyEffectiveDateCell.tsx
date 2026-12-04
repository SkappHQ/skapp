import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  effectiveDate?: string;
  isEffectiveDateInvalid: boolean;
}

const BulkAssignPolicyEffectiveDateCell: FC<Props> = ({
  effectiveDate,
  isEffectiveDateInvalid
}) => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "bulkAssignModal"
  );

  if (effectiveDate === undefined) {
    return (
      <span className="body2 text-secondary-text">
        {translateText(["previewHireDate"])}
      </span>
    );
  }

  if (isEffectiveDateInvalid) {
    return (
      <span className="body2 text-semantic-red-text">
        {translateText(["previewInvalidDate"], { date: effectiveDate })}
      </span>
    );
  }

  return <span className="body2 text-black">{effectiveDate}</span>;
};

export default BulkAssignPolicyEffectiveDateCell;
