import { Label, Tooltip } from "@skapp/skapp-ui";
import { type FC } from "react";

import useIsTruncated from "~community/common/hooks/useIsTruncated";

interface Props {
  label: string;
}

const TruncatableChip: FC<Props> = ({ label }) => {
  const { isTruncated, setElement } = useIsTruncated(label);

  return (
    <Tooltip content={label} position="bottom" disabled={!isTruncated}>
      <Label
        backgroundColor="bg-secondary-accent"
        textColor="text-secondary-text"
        className="max-w-32"
        aria-hidden={true}
      >
        <span ref={setElement} className="min-w-0 truncate">
          {label}
        </span>
      </Label>
    </Tooltip>
  );
};

export default TruncatableChip;
