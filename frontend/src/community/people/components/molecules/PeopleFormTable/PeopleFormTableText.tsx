import { Typography, type TypographyProps } from "@mui/material";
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
  variant?: TypographyProps["variant"];
}

const PeopleFormTableText: FC<Props> = ({
  children,
  sx,
  placement = TooltipPlacement.TOP,
  variant = "body1"
}) => {
  const { isTruncated, setElement } = useIsTruncated(String(children));

  if (typeof children !== "string" && typeof children !== "number") {
    return (
      <Typography variant={variant} sx={sx}>
        {children}
      </Typography>
    );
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
      <Typography variant={variant} sx={sx} ref={setElement}>
        {children}
      </Typography>
    </StyledTooltip>
  );
};

export default PeopleFormTableText;
