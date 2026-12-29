import { Chip, type SxProps } from "@mui/material";
import { useTheme } from "@mui/material/styles";
import { Tooltip as SkappTooltip } from "@skapp/skapp-ui";
import { FC, MouseEvent, useState } from "react";

import Icon from "~community/common/components/atoms/Icon/Icon";
import Tooltip from "~community/common/components/atoms/Tooltip/Tooltip";
import Avatar from "~community/common/components/molecules/Avatar/Avatar";
import { TooltipPlacement } from "~community/common/enums/ComponentEnums";
import useIsTruncated from "~community/common/hooks/useIsTruncated";
import { useMediaQuery } from "~community/common/hooks/useMediaQuery";
import { IconName } from "~community/common/types/IconTypes";
import { mergeSx } from "~community/common/utils/commonUtil";

import styles from "./styles";

interface Props {
  firstName: string;
  lastName: string;
  avatarUrl: string | undefined;
  chipStyles?: SxProps;
  isResponsiveLayout?: boolean;
  onClickChip?: () => void;
  onMouseEnterChip?: (e?: MouseEvent<HTMLElement>) => void;
  onMouseLeaveChip?: () => void;
  hasStyledBadge?: boolean;
  mediumScreenWidth?: number;
  smallScreenWidth?: number;
  isTooltipEnabled?: boolean;
  isDeleteAvailable?: boolean;
  onDeleteChip?: () => void;
  isNotEllipsis?: boolean;
  isDisabled?: boolean;
  tabIndex?: number;
  isTooltipOnTruncation?: boolean;
}

const AvatarChip: FC<Props> = ({
  firstName,
  lastName,
  avatarUrl,
  chipStyles = {},
  isResponsiveLayout = false,
  onClickChip,
  onMouseEnterChip,
  onMouseLeaveChip,
  hasStyledBadge = false,
  mediumScreenWidth = 1445,
  smallScreenWidth = 1150,
  isTooltipEnabled = false,
  isDeleteAvailable = false,
  onDeleteChip,
  isNotEllipsis = false,
  isDisabled = false,
  tabIndex,
  isTooltipOnTruncation = false
}) => {
  const theme = useTheme();
  const classes = styles(theme);

  const queryMatches = useMediaQuery();
  const isMediumScreen = queryMatches(`(max-width: ${mediumScreenWidth}px)`);
  const isSmallScreen = queryMatches(`(max-width: ${smallScreenWidth}px)`);

  const chipLabel =
    isMediumScreen && isResponsiveLayout
      ? firstName
      : `${firstName} ${lastName}`;

  const { isTruncated, setElement } = useIsTruncated(chipLabel);
  const [isTooltipOpen, setIsTooltipOpen] = useState(false);

  const handleTooltipOpen = (event: MouseEvent<HTMLElement>) => {
    if (isTooltipEnabled) {
      setIsTooltipOpen(true);
    }
    if (onMouseEnterChip) {
      onMouseEnterChip(event);
    }
  };

  const handleTooltipClose = () => {
    if (isTooltipEnabled) {
      setIsTooltipOpen(false);
    }
    if (onMouseLeaveChip) {
      onMouseLeaveChip();
    }
  };

  if (isSmallScreen && isResponsiveLayout) {
    return (
      <Avatar
        firstName={firstName}
        lastName={lastName}
        alt={`${firstName} ${lastName}`}
        src={avatarUrl as string}
        onClick={onClickChip}
        sx={classes.avatar}
      />
    );
  }

  const chipComponent = (
    <Chip
      onMouseEnter={handleTooltipOpen}
      onMouseLeave={handleTooltipClose}
      avatar={
        <Avatar
          firstName={firstName}
          lastName={lastName}
          alt={`${firstName} ${lastName}`}
          src={avatarUrl as string}
          onClick={onClickChip}
          sx={classes.avatar}
        />
      }
      label={
        isTooltipOnTruncation ? (
          <SkappTooltip
            content={chipLabel}
            position="bottom"
            disabled={!isTruncated}
            fullWidth
          >
            <span ref={setElement} className="block truncate">
              {chipLabel}
            </span>
          </SkappTooltip>
        ) : (
          chipLabel
        )
      }
      sx={mergeSx([
        classes.chip(isNotEllipsis),
        isTooltipOnTruncation ? classes.truncatableChip : {},
        hasStyledBadge ? classes.avatarImage : {},
        chipStyles
      ])}
      onClick={onClickChip}
      onDelete={isDeleteAvailable && onDeleteChip ? onDeleteChip : undefined}
      deleteIcon={
        isDeleteAvailable ? (
          <Icon name={IconName.CLOSE_ICON} width="10" height="10" />
        ) : undefined
      }
      disabled={isDisabled}
      tabIndex={tabIndex}
    />
  );

  if (onClickChip || isTooltipEnabled) {
    return (
      <Tooltip
        title={`${firstName} ${lastName}`}
        placement={TooltipPlacement.TOP}
        open={isTooltipOpen}
        ariaLabel={`${firstName} ${lastName}`}
        tabIndex={tabIndex}
      >
        {chipComponent}
      </Tooltip>
    );
  }

  return chipComponent;
};

export default AvatarChip;
