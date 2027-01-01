import { Box, Stack, type Theme, Typography, useTheme } from "@mui/material";
import ReactECharts from "echarts-for-react";
import { JSX, useCallback, useLayoutEffect, useRef, useState } from "react";

import NoDataScreen from "~community/common/components/molecules/NoDataScreen/NoDataScreen";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  ChartSize,
  JobFamilyOutput
} from "~community/people/types/PeopleDashboardTypes";
import { useJobFamilyOverviewChartOptions } from "~community/people/utils/eChartOptions/jobFamilyOverviewChartOptions";

import JobFamilyChartSkeleton from "./Skeletons/JobFamilyChartSkeleton";
import styles from "./styles";

interface Props {
  error?: Error;
  chartData: JobFamilyOutput[];
  isDataLoading?: boolean;
}

const JobFamilyOverviewGraph = ({
  error,
  chartData,
  isDataLoading
}: Props): JSX.Element => {
  const translateText = useTranslator("peopleModule");
  const theme: Theme = useTheme();
  const classes = styles(theme);

  const chartContainerRef = useRef<HTMLDivElement>(null);
  const [chartSize, setChartSize] = useState<ChartSize>({
    width: 0,
    height: 0
  });
  const [legendFontFamily, setLegendFontFamily] = useState<string>("");

  const graphData = useJobFamilyOverviewChartOptions(
    chartData,
    chartSize,
    legendFontFamily
  );

  const isChartVisible = !error && !isDataLoading && chartData.length > 0;

  const updateChartMetrics = useCallback((node: HTMLElement) => {
    const width = node.clientWidth;
    const height = node.clientHeight;
    setLegendFontFamily(getComputedStyle(node).fontFamily);
    setChartSize((previous) =>
      previous.width === width && previous.height === height
        ? previous
        : { width, height }
    );
  }, []);

  useLayoutEffect(() => {
    const node = chartContainerRef.current;
    if (!node) return;

    updateChartMetrics(node);

    const observer = new ResizeObserver(() => updateChartMetrics(node));
    observer.observe(node);
    return () => observer.disconnect();
  }, [isChartVisible, updateChartMetrics]);

  return (
    <>
      <Box sx={classes.graphContainer}>
        {error ? (
          <Typography>{translateText(["error"])}</Typography>
        ) : (
          <>
            <Box sx={classes.graphPanel}>
              <Box sx={classes.graphHeader}>
                <Typography sx={classes.title}>
                  {translateText(["dashboard.jobFamilyChartTitle"])}
                </Typography>
              </Box>
              {isDataLoading && <JobFamilyChartSkeleton />}
              {!isDataLoading && chartData.length === 0 && (
                <Stack height="100%" justifyContent="center">
                  <NoDataScreen />
                </Stack>
              )}
              {isChartVisible && (
                <Box ref={chartContainerRef}>
                  <ReactECharts
                    option={graphData}
                    style={{ height: "16.5rem", margin: 0 }}
                    opts={{ renderer: "svg" }}
                  />
                </Box>
              )}
            </Box>
          </>
        )}
      </Box>
    </>
  );
};

export default JobFamilyOverviewGraph;
