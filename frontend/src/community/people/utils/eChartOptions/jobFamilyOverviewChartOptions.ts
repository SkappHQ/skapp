import { type Theme, useTheme } from "@mui/material/styles";

import {
  MediaQueries,
  useMediaQuery
} from "~community/common/hooks/useMediaQuery";
import { inter } from "~community/common/theme/fonts";
import { SingleTooltipFormatterParams } from "~community/common/types/EchartTypes";
import { getCommonEChartOptions } from "~community/common/utils/eChartsCommonStyles";
import {
  JOB_FAMILY_CHART_LEGEND_FIXED_WIDTH_PX,
  JOB_FAMILY_CHART_LEGEND_ICON_SIZE_PX,
  JOB_FAMILY_CHART_LEGEND_ITEM_GAP_PX,
  JOB_FAMILY_CHART_LEGEND_MIN_TEXT_WIDTH_PX,
  JOB_FAMILY_CHART_LEGEND_PAGE_ICON_SIZE_PX,
  JOB_FAMILY_CHART_LEGEND_RIGHT_PX,
  JOB_FAMILY_CHART_PIE_CENTER_X_RATIO,
  JOB_FAMILY_CHART_PIE_MIN_RADIUS_PX,
  JOB_FAMILY_CHART_PIE_RADIUS_RATIO,
  JOB_FAMILY_CHART_PIE_TO_LEGEND_GAP_PX,
  JOB_FAMILY_CHART_TOOLTIP_MAX_WIDTH_FLOOR_PX
} from "~community/people/constants/peopleDashboardConstants";
import {
  ChartSize,
  JobFamilyBreakdownType,
  JobFamilyChartLayout
} from "~community/people/types/PeopleDashboardTypes";

import JobFamilyOverviewGraphTooltip from "./JobFamilyOverviewGraphTooltip";

const getChartLayout = ({ width, height }: ChartSize): JobFamilyChartLayout => {
  if (width <= 0 || height <= 0) {
    return {
      pieRadius: `${JOB_FAMILY_CHART_PIE_RADIUS_RATIO * 100}%`,
      pieCenterX: `${JOB_FAMILY_CHART_PIE_CENTER_X_RATIO * 100}%`,
      legendPosition: { right: JOB_FAMILY_CHART_LEGEND_RIGHT_PX },
      legendTextStyle: {},
      tooltipMaxWidth: "100%"
    };
  }

  const defaultCenterX = width * JOB_FAMILY_CHART_PIE_CENTER_X_RATIO;
  const defaultRadius =
    (Math.min(width, height) / 2) * JOB_FAMILY_CHART_PIE_RADIUS_RATIO;
  const maxPieRight =
    width -
    JOB_FAMILY_CHART_LEGEND_FIXED_WIDTH_PX -
    JOB_FAMILY_CHART_LEGEND_MIN_TEXT_WIDTH_PX;
  const pieRight = Math.min(defaultCenterX + defaultRadius, maxPieRight);
  const pieRadius = Math.min(
    defaultRadius,
    Math.max(pieRight / 2, JOB_FAMILY_CHART_PIE_MIN_RADIUS_PX)
  );
  const pieCenterX = Math.min(
    defaultCenterX,
    Math.max(pieRight - pieRadius, pieRadius)
  );
  const legendLeft =
    pieCenterX + pieRadius + JOB_FAMILY_CHART_PIE_TO_LEGEND_GAP_PX;
  const textWidth =
    width - pieCenterX - pieRadius - JOB_FAMILY_CHART_LEGEND_FIXED_WIDTH_PX;

  return {
    pieRadius: Math.floor(pieRadius),
    pieCenterX: Math.round(pieCenterX),
    legendPosition: { left: Math.round(legendLeft) },
    legendTextStyle: {
      width: Math.max(Math.floor(textWidth), 0),
      overflow: "break"
    },
    tooltipMaxWidth: `${Math.max(Math.floor(width - legendLeft), JOB_FAMILY_CHART_TOOLTIP_MAX_WIDTH_FLOOR_PX)}px`
  };
};

export const useJobFamilyOverviewChartOptions = (
  data: JobFamilyBreakdownType[],
  chartSize: ChartSize
) => {
  const theme: Theme = useTheme();
  const commonOptions = getCommonEChartOptions(theme);
  const isTabScreen = useMediaQuery()(MediaQueries.BELOW_1024);
  const isLaptopScreen = useMediaQuery()(MediaQueries.BELOW_1440);

  const chartLayout = getChartLayout(chartSize);

  return {
    ...commonOptions,
    tooltip: {
      trigger: "item",
      borderColor: "white",
      position: { top: 0, right: 0 },
      extraCssText: `white-space: normal; max-width: ${chartLayout.tooltipMaxWidth};`,
      formatter: (params: SingleTooltipFormatterParams) =>
        JobFamilyOverviewGraphTooltip(
          params.value as number,
          params.name,
          params?.data?.jobTitles
        )
    },
    grid: {
      top: "-10%",
      left: "0%",
      right: "1%"
    },
    legend: {
      type: "scroll",
      show: !(isLaptopScreen && !isTabScreen),
      orient: "vertical",
      ...chartLayout.legendPosition,
      top: "middle",
      height: "90%",
      icon: "circle",
      itemWidth: JOB_FAMILY_CHART_LEGEND_ICON_SIZE_PX,
      itemHeight: JOB_FAMILY_CHART_LEGEND_ICON_SIZE_PX,
      itemGap: JOB_FAMILY_CHART_LEGEND_ITEM_GAP_PX,
      pageButtonPosition: "end",
      pageIconSize: JOB_FAMILY_CHART_LEGEND_PAGE_ICON_SIZE_PX,
      pageIconColor: theme.palette.text.primary,
      pageIconInactiveColor: theme.palette.grey[300],
      pageTextStyle: {
        color: theme.palette.text.primary,
        fontSize: 14,
        fontFamily: inter.style.fontFamily
      },
      textStyle: {
        color: theme.palette.text.primary,
        fontSize: 12,
        fontFamily: inter.style.fontFamily,
        ...chartLayout.legendTextStyle
      }
    },
    series: [
      {
        type: "pie",
        radius: chartLayout.pieRadius,
        center: [chartLayout.pieCenterX, "50%"],
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: "rgba(0, 0, 0, 0.5)",
            label: "none"
          }
        },
        label: {
          show: false
        }
      }
    ]
  };
};
