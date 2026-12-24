package com.skapp.community.peopleplanner.payload.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberResponseDto extends EmployeeTeamResponseDto {

	private EmployeeJobFamilyDto jobFamily;

	private EmployeeJobTitleDto jobTitle;

}
