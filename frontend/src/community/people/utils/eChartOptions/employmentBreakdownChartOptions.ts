import { inter } from "~community/common/theme/fonts";
import { SingleTooltipFormatterParams } from "~community/common/types/EchartTypes";
import {
  EMPLOYMENT_BREAKDOWN_EXTRA_LARGE_ORG_AXIS_INTERVAL,
  EMPLOYMENT_BREAKDOWN_LARGE_ORG_AXIS_INTERVAL,
  EMPLOYMENT_BREAKDOWN_LARGE_ORG_MAX_EMPLOYEES,
  EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_AXIS_INTERVAL,
  EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_MAX_EMPLOYEES,
  EMPLOYMENT_BREAKDOWN_SMALL_ORG_AXIS_INTERVAL,
  EMPLOYMENT_BREAKDOWN_SMALL_ORG_MAX_EMPLOYEES
} from "~community/people/constants/peopleDashboardConstants";
import { EmploymentBreakdownType } from "~community/people/types/PeopleDashboardTypes";

import GraphTooltip from "./GraphTooltip";

export const useEmploymentBreakdownChartOptions = (
  data: EmploymentBreakdownType
) => {
  const totalEmployees = data.values.reduce((sum, value) => sum + value, 0);
  let axisInterval = EMPLOYMENT_BREAKDOWN_EXTRA_LARGE_ORG_AXIS_INTERVAL;
  if (totalEmployees <= EMPLOYMENT_BREAKDOWN_SMALL_ORG_MAX_EMPLOYEES) {
    axisInterval = EMPLOYMENT_BREAKDOWN_SMALL_ORG_AXIS_INTERVAL;
  } else if (totalEmployees <= EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_MAX_EMPLOYEES) {
    axisInterval = EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_AXIS_INTERVAL;
  } else if (totalEmployees <= EMPLOYMENT_BREAKDOWN_LARGE_ORG_MAX_EMPLOYEES) {
    axisInterval = EMPLOYMENT_BREAKDOWN_LARGE_ORG_AXIS_INTERVAL;
  }
  const axisMax =
    (Math.floor(Math.max(...data.values) / axisInterval) + 1) * axisInterval;

  return {
    textStyle: {
      fontFamily: inter.style.fontFamily
    },
    tooltip: {
      trigger: "axis",
      axisPointer: {
        type: "shadow"
      },
      formatter: (params: SingleTooltipFormatterParams[]) =>
        GraphTooltip(params[0]?.value as number, params[0].name)
    },
    grid: {
      top: "15%",
      left: "1%",
      right: "5%"
    },
    xAxis: {
      boundaryGap: [0, 0.01],
      axisLine: { show: true },
      axisTick: { show: false },
      splitLine: { show: false },
      type: "value",
      interval: axisInterval,
      max: axisMax
    },
    yAxis: {
      data: data?.labels,
      axisLine: { show: false },
      axisTick: { show: false },
      type: "category"
    },
    series: [
      {
        type: "bar",
        data: data?.values,
        itemStyle: {
          borderRadius: [5],
          color: (params: any) => {
            // Color based on data index
            return data?.colors[params.dataIndex];
          }
        },
        barWidth: "100%"
      }
    ]
  };
};
