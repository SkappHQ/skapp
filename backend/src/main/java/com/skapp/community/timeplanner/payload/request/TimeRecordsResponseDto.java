package com.skapp.community.timeplanner.payload.request;

import com.skapp.community.peopleplanner.payload.response.HolidayResponseDto;
import com.skapp.community.timeplanner.payload.response.EmployeeTimesheetResponseDto;
import com.skapp.community.timeplanner.payload.response.TimeRecordChipResponseDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TimeRecordsResponseDto {

	private EmployeeTimesheetResponseDto employee;

	private List<TimeRecordChipResponseDto> timeRecords;

	private List<HolidayResponseDto> holidays;

}
