import { type SxProps } from "@mui/system";
import { Tooltip } from "@skapp/skapp-ui";
import { type FC } from "react";

import useIsTruncated from "~community/common/hooks/useIsTruncated";

import BasicChip from "../../atoms/Chips/BasicChip/BasicChip";

interface Props {
  label: string;
  chipStyles?: SxProps;
}

const TruncatableChip: FC<Props> = ({ label, chipStyles }) => {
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

export default TruncatableChip;
