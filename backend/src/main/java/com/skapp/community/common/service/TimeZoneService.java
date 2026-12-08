package com.skapp.community.common.service;

import com.skapp.community.peopleplanner.model.Employee;

import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;

public interface TimeZoneService {

	ZoneId organizationTimezone();

	LocalDate currentOrganizationDate();

	int currentOrganizationYear();

	ZoneId requestTimezone();

	Instant currentRequestDayStart();

	ZoneId employeeProfileZone(Employee employee);

}
