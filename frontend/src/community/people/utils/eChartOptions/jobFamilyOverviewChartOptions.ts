import { type Theme, useTheme } from "@mui/material/styles";

import {
  MediaQueries,
  useMediaQuery
} from "~community/common/hooks/useMediaQuery";
import { SingleTooltipFormatterParams } from "~community/common/types/EchartTypes";
import { getCommonEChartOptions } from "~community/common/utils/eChartsCommonStyles";
import {
  JOB_FAMILY_CHART_LEGEND_GAP,
  JOB_FAMILY_CHART_LEGEND_ICON_SIZE,
  JOB_FAMILY_CHART_LEGEND_ICON_TEXT_GAP,
  JOB_FAMILY_CHART_LEGEND_RIGHT,
  JOB_FAMILY_CHART_PIE_CENTER_X_RATIO,
  JOB_FAMILY_CHART_PIE_RADIUS_RATIO
} from "~community/people/constants/peopleDashboardConstants";
import {
  ChartSize,
  JobFamilyBreakdownType
} from "~community/people/types/PeopleDashboardTypes";

import JobFamilyOverviewGraphTooltip from "./JobFamilyOverviewGraphTooltip";

const getLegendLayout = ({ width, height }: ChartSize) => {
  if (width <= 0 || height <= 0) {
    return { right: JOB_FAMILY_CHART_LEGEND_RIGHT };
  }

  const pieRadius =
    (Math.min(width, height) / 2) * JOB_FAMILY_CHART_PIE_RADIUS_RATIO;
  const legendLeft =
    width * JOB_FAMILY_CHART_PIE_CENTER_X_RATIO +
    pieRadius +
    JOB_FAMILY_CHART_LEGEND_GAP;
  const textWidth =
    width -
    legendLeft -
    JOB_FAMILY_CHART_LEGEND_RIGHT -
    JOB_FAMILY_CHART_LEGEND_ICON_SIZE -
    JOB_FAMILY_CHART_LEGEND_ICON_TEXT_GAP;

  return {
    left: Math.round(legendLeft),
    textWidth: Math.max(Math.floor(textWidth), 0)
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

  const { textWidth, ...legendPosition } = getLegendLayout(chartSize);

  return {
    ...commonOptions,
    tooltip: {
      trigger: "item",
      borderColor: "white",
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
      ...legendPosition,
      top: "middle",
      height: "90%",
      icon: "circle",
      itemWidth: JOB_FAMILY_CHART_LEGEND_ICON_SIZE,
      itemHeight: JOB_FAMILY_CHART_LEGEND_ICON_SIZE,
      itemGap: 24,
      pageButtonPosition: "end",
      pageIconSize: 10,
      pageIconColor: theme.palette.text.primary,
      pageIconInactiveColor: theme.palette.grey[300],
      pageTextStyle: {
        color: theme.palette.text.primary,
        fontSize: 14,
        fontFamily: theme.typography.fontFamily
      },
      textStyle: {
        color: theme.palette.text.primary,
        fontSize: 12,
        fontFamily: theme.typography.fontFamily,
        ...(textWidth !== undefined && {
          width: textWidth,
          overflow: "truncate"
        })
      },
      tooltip: {
        show: true
      }
    },
    series: [
      {
        type: "pie",
        radius: [`${JOB_FAMILY_CHART_PIE_RADIUS_RATIO * 100}%`],
        center: [`${JOB_FAMILY_CHART_PIE_CENTER_X_RATIO * 100}%`, "50%"],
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
