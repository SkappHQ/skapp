import { Typography } from "@mui/material";
import { type Theme } from "@mui/material/styles";
import { type SxProps } from "@mui/system";
import { FC, ReactNode } from "react";

import StyledTooltip from "~community/common/components/atoms/Tooltip/StyledTooltip";
import { TooltipPlacement } from "~community/common/enums/ComponentEnums";
import useIsTruncated from "~community/common/hooks/useIsTruncated";

interface Props {
  children: ReactNode;
  sx: SxProps<Theme>;
  placement?: TooltipPlacement;
}

const PeopleFormTableText: FC<Props> = ({
  children,
  sx,
  placement = TooltipPlacement.TOP
}) => {
  const { isTruncated, setElement } = useIsTruncated(String(children));

  if (typeof children !== "string" && typeof children !== "number") {
    return <Typography sx={sx}>{children}</Typography>;
  }

  return (
    <StyledTooltip
      arrow
      title={children}
      placement={placement}
      disableFocusListener
      disableHoverListener={!isTruncated}
      disableTouchListener
    >
      <Typography sx={sx} ref={setElement}>
        {children}
      </Typography>
    </StyledTooltip>
  );
};

export default PeopleFormTableText;
