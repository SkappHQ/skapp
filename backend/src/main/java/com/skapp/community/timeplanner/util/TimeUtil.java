package com.skapp.community.timeplanner.util;

import com.skapp.community.common.util.CommonModuleUtils;
import com.skapp.community.timeplanner.model.TimeConfig;
import com.skapp.community.timeplanner.model.TimeRecord;
import com.skapp.community.timeplanner.model.TimeRequest;
import com.skapp.community.timeplanner.model.TimeSlot;
import com.skapp.community.timeplanner.type.SlotType;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeUtil {

	private TimeUtil() {
		throw new IllegalStateException("Illegal instantiate");
	}

	public static boolean isTeamSupervisorCountValid(List<Long> supervisorIds) {
		return supervisorIds.size() > 3;
	}

	public static Map<String, Float> extractHours(TimeConfig currentDayConfig) {
		Map<String, Float> hoursMap = new HashMap<>();
		hoursMap.put("MORNING_HOURS", 0.0f);
		hoursMap.put("EVENING_HOURS", 0.0f);

		JsonNode timeBlocksNode = currentDayConfig.getTimeBlocks();
		for (JsonNode block : timeBlocksNode) {
			String timeBlock = block.get("timeBlock").asString();
			float hours = block.get("hours").asFloat();

			hoursMap.computeIfPresent(timeBlock, (key, oldValue) -> hours);
		}
		return hoursMap;
	}

	public static boolean isCurrentTimeInEvening(TimeConfig currentDayConfig, float morningHours, float eveningHours,
			ZoneId zoneId) {
		LocalTime startTime = LocalTime.of(currentDayConfig.getStartHour(), currentDayConfig.getStartMinute());
		LocalTime morningEndTime = startTime.plusHours((long) morningHours);
		LocalTime eveningEndTime = morningEndTime.plusHours((long) eveningHours);
		LocalTime currentTime = LocalTime.now(zoneId);
		return currentTime.isAfter(morningEndTime) && currentTime.isBefore(eveningEndTime);
	}

	public static boolean isCurrentTimeInMorning(TimeConfig currentDayConfig, float morningHours, ZoneId zoneId) {
		LocalTime startTime = LocalTime.of(currentDayConfig.getStartHour(), currentDayConfig.getStartMinute());
		LocalTime endTime = startTime.plusHours((long) morningHours);
		LocalTime currentTime = LocalTime.now(zoneId);
		return currentTime.isAfter(startTime) && currentTime.isBefore(endTime);
	}

	public static String formatHoursAndMinutes(double hours) {
		int wholeHours = (int) hours;
		int minutes = (int) ((hours - wholeHours) * 60);
		return String.format("%dh %dm", wholeHours, minutes);
	}

	/**
	 * Checks if a given date is within a specified date range.
	 * @param startDate the start date of the range.
	 * @param endDate the end date of the range.
	 * @param currentDate the date to check.
	 * @return true if the currentDate falls within or on the start/end dates; false
	 * otherwise.
	 */
	public static boolean isDateWithinRange(LocalDate startDate, LocalDate endDate, LocalDate currentDate) {
		return (currentDate.isEqual(startDate) || currentDate.isAfter(startDate))
				&& (currentDate.isEqual(endDate) || currentDate.isBefore(endDate));
	}

	public static long calculateExponentialBackoffMillis(int attempt, int maxBackoffSeconds, int jitterBoundMs) {
		return (long) (Math.min(maxBackoffSeconds, Math.pow(2, attempt)) * 1000 + Math.random() * jitterBoundMs);
	}

	private static float sumClosedSlotHours(List<TimeSlot> slots, SlotType slotType) {
		return slots.stream()
			.filter(slot -> slot.getSlotType() == slotType && slot.getEndTime() != null)
			.map(slot -> CommonModuleUtils.calculateHoursBetweenEpochMillis(slot.getStartTime(), slot.getEndTime()))
			.reduce(0f, Float::sum);
	}

	public static void closeOpenSlots(List<TimeSlot> daySlots, long closingTime) {
		daySlots.stream().filter(slot -> slot.getEndTime() == null).forEach(slot -> {
			slot.setEndTime(closingTime);
			slot.setActiveRightNow(false);
		});
	}

	public static void applyDayBounds(TimeRecord timeRecord, List<TimeSlot> daySlots) {
		daySlots.stream()
			.map(TimeSlot::getStartTime)
			.min(Comparator.naturalOrder())
			.ifPresent(timeRecord::setClockInTime);
		if (daySlots.stream().noneMatch(slot -> slot.getEndTime() == null)) {
			daySlots.stream()
				.map(TimeSlot::getEndTime)
				.max(Comparator.naturalOrder())
				.ifPresent(timeRecord::setClockOutTime);
		}
	}

	public static void applySlotHoursToRecord(TimeRecord timeRecord, List<TimeSlot> daySlots) {
		timeRecord.setWorkedHours(sumClosedSlotHours(daySlots, SlotType.WORK));
		timeRecord.setBreakHours(sumClosedSlotHours(daySlots, SlotType.BREAK));
	}

	public static void applyRequestedHoursToRequest(TimeRequest timeRequest) {
		timeRequest.setWorkHours(CommonModuleUtils.calculateHoursBetweenEpochMillis(timeRequest.getRequestedStartTime(),
				timeRequest.getRequestedEndTime()));
		timeRequest.setBreakHours(0f);
	}

	public static void applySlotHoursToRequest(TimeRequest timeRequest, List<TimeSlot> daySlots) {
		timeRequest.setWorkHours(sumClosedSlotHours(daySlots, SlotType.WORK));
		timeRequest.setBreakHours(sumClosedSlotHours(daySlots, SlotType.BREAK));
	}

}
