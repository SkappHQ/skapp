import { Popper, type PopperOwnProps } from "@mui/base";
import { Box, Fade, Typography } from "@mui/material";
import { type Theme, useTheme } from "@mui/material/styles";
import { Stack, type SxProps, styled } from "@mui/system";
import { Tooltip } from "@skapp/skapp-ui";
import { type FC, useRef, useState } from "react";

import useIsTruncated from "~community/common/hooks/useIsTruncated";

import BasicChip from "../../atoms/Chips/BasicChip/BasicChip";

interface Props {
  values: string[];
  max: number;
  chipStyles?: SxProps;
  showHoverModal?: boolean;
  modalPosition?: PopperOwnProps["placement"];
  hoverStyles?: SxProps;
  isTooltipEnabled?: boolean;
}

const StyledPopper = styled(Popper)`
  z-index: 1301;
`;

interface TruncatableChipProps {
  label: string;
  chipStyles?: SxProps;
}

const TruncatableChip: FC<TruncatableChipProps> = ({ label, chipStyles }) => {
  const { isTruncated, setElement } = useIsTruncated(label);

  const handleChipRef = (chip: HTMLDivElement | null): void => {
    setElement(chip && chip.firstElementChild);
  };

  return (
    <Tooltip content={label} position="bottom" disabled={!isTruncated}>
      <BasicChip
        ref={handleChipRef}
        label={label}
        chipStyles={chipStyles}
        tabIndex={-1}
        ariaHidden={true}
        withTooltip={false}
      />
    </Tooltip>
  );
};

const BasicChipGroup: FC<Props> = ({
  values,
  max,
  chipStyles,
  showHoverModal,
  modalPosition,
  hoverStyles,
  isTooltipEnabled
}) => {
  const theme: Theme = useTheme();
  const anchorElement = useRef<HTMLDivElement>(null);

  const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null);

  const onMouseEnter = (): void => {
    setAnchorEl(anchorElement.current);
  };
  const onMouseLeave = (): void => {
    setAnchorEl(null);
  };

  return (
    <>
      <Stack direction={"row"} gap="0.25rem">
        {values?.map((item, index) => {
          if (index >= max) return null;

          if (isTooltipEnabled) {
            return (
              <TruncatableChip
                key={item}
                label={item}
                chipStyles={chipStyles}
              />
            );
          }

          return (
            <BasicChip
              key={index}
              label={item}
              chipStyles={chipStyles}
              tabIndex={-1}
              ariaHidden={true}
            />
          );
        })}
        {values?.length > max && (
          <Box
            ref={anchorElement}
            sx={{ cursor: showHoverModal ? "pointer" : "" }}
          >
            <BasicChip
              label={`+${values?.length - max}`}
              chipStyles={chipStyles}
              onMouseEnter={onMouseEnter}
              onMouseLeave={onMouseLeave}
              tabIndex={-1}
              ariaHidden={true}
            />
          </Box>
        )}
      </Stack>
      <StyledPopper
        open={showHoverModal && Boolean(anchorEl) ? true : false}
        anchorEl={anchorEl}
        placement={modalPosition ?? "bottom-start"}
        transition
      >
        {({ TransitionProps }) => (
          <Fade {...TransitionProps} timeout={0}>
            <Box
              sx={{
                backgroundColor: theme.palette.common.white,
                width: "auto",
                borderRadius: ".75rem",
                overflow: "hidden",
                boxShadow: `0rem .25rem 1.25rem 0rem ${theme.palette.grey.A100}`,
                p: ".75rem 1.75rem .75rem .75rem",
                ml: ".5rem",
                ...hoverStyles
              }}
            >
              <Stack direction={"column"} gap="0.5rem">
                {values?.map((item, index) =>
                  index >= max ? (
                    <Typography
                      key={index}
                      sx={{
                        color: theme.palette.text.primary,
                        fontSize: "0.75rem",
                        lineHeight: "1.125rem"
                      }}
                    >
                      {item}
                    </Typography>
                  ) : null
                )}
              </Stack>
            </Box>
          </Fade>
        )}
      </StyledPopper>
    </>
  );
};

export default BasicChipGroup;
