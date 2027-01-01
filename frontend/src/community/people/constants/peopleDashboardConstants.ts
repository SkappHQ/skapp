import { theme } from "~community/common/theme/theme";

export const employmentBreakdownChartTypeLegendItems = [
  { color: theme.palette.graphColors.yellow, label: "Intern" },
  { color: theme.palette.graphColors.pink, label: "Contract" },
  { color: theme.palette.graphColors.green, label: "Permanent" }
];

export const employmentBreakdownChartAllocationLegendItems = [
  { color: theme.palette.graphColors.yellow, label: "Full Time" },
  { color: theme.palette.graphColors.pink, label: "Part Time" }
];

export const employmentBreakdownGraphTypes = {
  TYPE: { label: "Type", value: "TYPE" },
  ALLOCATION: { label: "Allocation", value: "ALLOCATION" }
};

export const employeeStatusTypes = {
  ACTIVE: { label: "Active", value: "ACTIVE" },
  PENDING: { label: "Pending", value: "PENDING" }
};

export const EMPLOYMENT_BREAKDOWN_SMALL_ORG_MAX_EMPLOYEES = 100;
export const EMPLOYMENT_BREAKDOWN_SMALL_ORG_AXIS_INTERVAL = 25;
export const EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_AXIS_INTERVAL = 50;
export const EMPLOYMENT_BREAKDOWN_MEDIUM_ORG_MAX_EMPLOYEES = 500;
export const EMPLOYMENT_BREAKDOWN_LARGE_ORG_MAX_EMPLOYEES = 1000;
export const EMPLOYMENT_BREAKDOWN_LARGE_ORG_AXIS_INTERVAL = 100;
export const EMPLOYMENT_BREAKDOWN_EXTRA_LARGE_ORG_AXIS_INTERVAL = 250;

export const JOB_FAMILY_CHART_PIE_CENTER_X_RATIO = 0.35;
export const JOB_FAMILY_CHART_PIE_RADIUS_RATIO = 0.75;
export const JOB_FAMILY_CHART_PIE_MIN_RADIUS_PX = 40;
export const JOB_FAMILY_CHART_PIE_TO_LEGEND_GAP_PX = 24;
export const JOB_FAMILY_CHART_LEGEND_RIGHT_PX = 30;
export const JOB_FAMILY_CHART_LEGEND_ICON_SIZE_PX = 10;
export const JOB_FAMILY_CHART_LEGEND_MIN_TEXT_WIDTH_PX = 80;
export const JOB_FAMILY_CHART_LEGEND_ITEM_GAP_PX = 24;
export const JOB_FAMILY_CHART_LEGEND_PAGE_ICON_SIZE_PX = 10;
export const ECHARTS_LEGEND_ICON_TEXT_GAP_PX = 5;
export const JOB_FAMILY_CHART_LEGEND_FIXED_WIDTH_PX =
  JOB_FAMILY_CHART_PIE_TO_LEGEND_GAP_PX +
  JOB_FAMILY_CHART_LEGEND_ICON_SIZE_PX +
  ECHARTS_LEGEND_ICON_TEXT_GAP_PX +
  JOB_FAMILY_CHART_LEGEND_RIGHT_PX;
export const JOB_FAMILY_CHART_TOOLTIP_MAX_WIDTH_FLOOR_PX = 200;
