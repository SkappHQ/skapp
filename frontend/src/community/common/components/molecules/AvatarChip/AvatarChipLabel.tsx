import { Tooltip } from "@skapp/skapp-ui";
import { type FC } from "react";

import useIsTruncated from "~community/common/hooks/useIsTruncated";

interface Props {
  label: string;
}

const AvatarChipLabel: FC<Props> = ({ label }) => {
  const { isTruncated, setElement } = useIsTruncated(label);

  return (
    <Tooltip
      content={label}
      position="bottom"
      disabled={!isTruncated}
      fullWidth
    >
      <span ref={setElement} className="block truncate">
        {label}
      </span>
    </Tooltip>
  );
};

export default AvatarChipLabel;
