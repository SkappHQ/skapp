package com.skapp.community.peopleplanner.payload.response;

import com.skapp.community.peopleplanner.payload.request.EmployeeBasicDetailsResponseDto;
import com.skapp.community.peopleplanner.payload.request.JobTitleDto;
import lombok.Data;

@Data
public class EmployeeTeamResponseDto {

	private EmployeeBasicDetailsResponseDto employee;

	private Boolean isSupervisor;

	private EmployeeJobFamilyDto jobFamily;

	private JobTitleDto jobTitle;

}
