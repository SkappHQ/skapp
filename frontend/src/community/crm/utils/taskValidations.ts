import {
  instantInZone,
  nowInZone
} from "~community/common/utils/dateTimeUtils";

export const isOverdue = (dueAt: string, zone: string | undefined): boolean =>
  instantInZone(dueAt, zone).startOf("day") < nowInZone(zone).startOf("day");

export const isDueToday = (dueAt: string, zone: string | undefined): boolean =>
  instantInZone(dueAt, zone).hasSame(nowInZone(zone), "day");
