import { FC } from "react";

import StyledTooltip from "~community/common/components/atoms/Tooltip/StyledTooltip";
import { TooltipPlacement } from "~community/common/enums/ComponentEnums";
import useIsTruncated from "~community/common/hooks/useIsTruncated";

interface Props {
  teamName: string;
}

const SupervisorReassignmentTeamName: FC<Props> = ({ teamName }) => {
  const { isTruncated, setElement } = useIsTruncated(teamName);

  return (
    <StyledTooltip
      arrow
      title={teamName}
      placement={TooltipPlacement.TOP}
      disableHoverListener={!isTruncated}
      disableFocusListener={!isTruncated}
      disableTouchListener={!isTruncated}
    >
      <p
        ref={setElement}
        className="body2 truncate"
        {...(isTruncated && { tabIndex: 0 })}
      >
        {teamName}
      </p>
    </StyledTooltip>
  );
};

export default SupervisorReassignmentTeamName;
