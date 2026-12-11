package com.skapp.community.peopleplanner.payload.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeBulkEmergencyDto {

	private String name;

	private String emergencyRelationship;

	private String contactNo;

	private Boolean isPrimary;

}
