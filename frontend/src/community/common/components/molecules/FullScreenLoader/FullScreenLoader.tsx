import { Box, useTheme } from "@mui/material";
import { Spinner } from "@rootcodelabs/skapp-ui";

import { ZIndexEnums } from "~community/common/enums/CommonEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  fullPage?: boolean;
  zIndex?: number;
}

const FullScreenLoader = ({
  fullPage = true,
  zIndex = ZIndexEnums.MAX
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
      <Spinner size={40} color="text-[var(--color-blue-mid)]" />
    </Box>
  );
};

export default FullScreenLoader;
