import { Theme } from "@mui/material/styles";

import { inter } from "~community/common/theme/fonts";

export const getCommonEChartOptions = (theme: Theme) => ({
  textStyle: {
    fontFamily: inter.style.fontFamily
  },
  grid: {
    top: "15%",
    bottom: "15%",
    right: "2%",
    left: "4%"
  },
  legend: {
    show: false,
    textStyle: {
      color: theme.palette.text.primary,
      fontFamily: inter.style.fontFamily
    }
  },
  xAxis: {
    type: "category",
    axisLine: { show: false },
    splitLine: { show: false },
    axisTick: { alignWithLabel: true, interval: 0 },
    axisLabel: {
      color: theme.palette.common.black,
      fontSize: 12,
      fontFamily: inter.style.fontFamily
    }
  },
  yAxis: {
    type: "value",
    minInterval: 1,
    axisLine: {
      lineStyle: { color: theme.palette.grey.A400, opacity: 0.5 }
    },
    splitLine: {
      lineStyle: { color: theme.palette.grey.A400, opacity: 0.5 }
    },
    axisLabel: {
      color: theme.palette.common.black,
      fontSize: 13,
      fontFamily: inter.style.fontFamily
    },
    scale: true
  },
  tooltip: {
    borderColor: "white"
  }
});
