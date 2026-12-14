package com.skapp.community.timeplanner.payload.response;

import com.skapp.community.peopleplanner.payload.response.EmployeeJobFamilyDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeJobTitleDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeTeamResponseDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeTimesheetResponseDto extends EmployeeTeamResponseDto {

	private EmployeeJobFamilyDto jobFamily;

	private EmployeeJobTitleDto jobTitle;

}
