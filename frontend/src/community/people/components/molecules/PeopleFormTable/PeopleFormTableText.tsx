import { Typography } from "@mui/material";
import { type Theme } from "@mui/material/styles";
import { type SxProps } from "@mui/system";
import { FC, MouseEvent, ReactNode, useState } from "react";

import StyledTooltip from "~community/common/components/atoms/Tooltip/StyledTooltip";
import { TooltipPlacement } from "~community/common/enums/ComponentEnums";

interface Props {
  children: ReactNode;
  sx: SxProps<Theme>;
}

const PeopleFormTableText: FC<Props> = ({ children, sx }) => {
  const [isTooltipOpen, setIsTooltipOpen] = useState(false);

  const handleMouseEnter = (event: MouseEvent<HTMLElement>) => {
    const { scrollWidth, clientWidth } = event.currentTarget;
    setIsTooltipOpen(scrollWidth > clientWidth);
  };

  const handleMouseLeave = () => {
    setIsTooltipOpen(false);
  };

  if (typeof children !== "string" && typeof children !== "number") {
    return <Typography sx={sx}>{children}</Typography>;
  }

  return (
    <StyledTooltip
      arrow
      open={isTooltipOpen}
      title={children}
      placement={TooltipPlacement.TOP}
      disableFocusListener
      disableHoverListener
      disableTouchListener
    >
      <Typography
        sx={sx}
        onMouseEnter={handleMouseEnter}
        onMouseLeave={handleMouseLeave}
      >
        {children}
      </Typography>
    </StyledTooltip>
  );
};

export default PeopleFormTableText;
