package com.skapp.community.common.mapper;

import com.skapp.community.common.model.Organization;
import com.skapp.community.common.model.User;
import com.skapp.community.common.payload.request.OrganizationDto;
import com.skapp.community.common.payload.request.SuperAdminSignUpRequestDto;
import com.skapp.community.common.payload.response.OrganizationResponseDto;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.model.Holiday;
import com.skapp.community.peopleplanner.payload.response.HolidayResponseDto;
import com.skapp.community.timeplanner.payload.response.EmployeeTimesheetResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommonMapper {

	Organization organizationDtoToOrganization(OrganizationDto organizationDto);

	User createSuperAdminRequestDtoToUser(SuperAdminSignUpRequestDto superAdminSignUpRequestDto);

	@Mapping(target = "employee", source = ".")
	EmployeeTimesheetResponseDto employeeToEmployeeTimesheetResponseDto(Employee employee);

	OrganizationResponseDto organizationToOrganizationResponseDto(Organization organization);

	HolidayResponseDto holidayToHolidayResponseDto(Holiday holiday);

}
