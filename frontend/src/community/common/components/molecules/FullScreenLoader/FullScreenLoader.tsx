import { Box, useTheme } from "@mui/material";
import { Spinner } from "@rootcodelabs/skapp-ui";

import { ZIndexEnums } from "~community/common/enums/CommonEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  fullPage?: boolean;
  zIndex?: number;
  isSpinnerHidden?: boolean;
}

const FullScreenLoader = ({
  fullPage = true,
  zIndex = ZIndexEnums.MAX,
  isSpinnerHidden
}: Props) => {
  const theme = useTheme();
  const translateAria = useTranslator(
    "commonAria",
    "components",
    "contentAreaLoader"
  );

  return (
    <Box
      sx={{
        position: fullPage ? "fixed" : "absolute",
        inset: 0,
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        backgroundColor: theme.palette.background.default,
        zIndex: zIndex
      }}
      role="status"
      aria-live="polite"
      aria-label={translateAria(["loading"])}
    >
      {!isSpinnerHidden && <Spinner size={40} />}
    </Box>
  );
};

export default FullScreenLoader;
