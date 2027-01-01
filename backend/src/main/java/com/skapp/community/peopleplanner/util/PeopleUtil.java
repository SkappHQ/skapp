package com.skapp.community.peopleplanner.util;

import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.model.User;
import com.skapp.community.common.model.WorkLocation;
import com.skapp.community.common.type.Role;
import com.skapp.community.common.type.RoleLevel;
import com.skapp.community.common.util.AuthUtil;
import com.skapp.community.common.util.DateTimeUtils;
import com.skapp.community.peopleplanner.constant.PeopleConstants;
import com.skapp.community.peopleplanner.constant.PeopleMessageConstant;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.model.EmployeeEmergency;
import com.skapp.community.peopleplanner.model.EmployeeManager;
import com.skapp.community.peopleplanner.model.EmployeeProgression;
import com.skapp.community.peopleplanner.model.EmployeeRole;
import com.skapp.community.peopleplanner.model.EmployeeRole_;
import com.skapp.community.peopleplanner.model.Holiday;
import com.skapp.community.peopleplanner.model.Team;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkEmergencyDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkPersonalInfoDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkProbationPeriodDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkProgressionDto;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class PeopleUtil {

	private static final String RESTRICTION_SEPARATOR = ",";

	private PeopleUtil() {
		throw new IllegalStateException("Illegal instantiate");
	}

	/**
	 * return the given word with first letter uppercase
	 * @param word input word
	 * @return word
	 */
	public static String makeFirstLetterUpper(String word) {
		return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
	}

	public static String getSearchString(String keyword) {
		return keyword.toLowerCase() + "%";
	}

	public static Predicate notGuestEmployeePredicate(CriteriaBuilder criteriaBuilder,
			Join<Employee, EmployeeRole> roleJoin) {
		return criteriaBuilder.or(roleJoin.get(EmployeeRole_.pmRole).isNull(),
				criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.pmRole), Role.PM_GUEST_EMPLOYEE));
	}

	public static void updateCurrentProgression(Employee employee, Long jobFamilyId, Long jobTitleId) {
		if (employee.getEmployeeProgressions() == null) {
			return;
		}

		employee.getEmployeeProgressions()
			.stream()
			.filter(progression -> Boolean.TRUE.equals(progression.getIsCurrent()))
			.forEach(progression -> {
				progression.setJobFamilyId(jobFamilyId);
				progression.setJobTitleId(jobTitleId);
			});
	}

	public static void closeCurrentProgressionAndAddNew(Employee employee, Long jobFamilyId, Long jobTitleId) {
		if (employee.getEmployeeProgressions() == null) {
			return;
		}

		LocalDate today = DateTimeUtils.currentDateAt(ZoneOffset.UTC);
		List<EmployeeProgression> currentProgressions = employee.getEmployeeProgressions()
			.stream()
			.filter(progression -> Boolean.TRUE.equals(progression.getIsCurrent()))
			.toList();

		if (currentProgressions.isEmpty()) {
			return;
		}

		boolean allStartedBeforeToday = currentProgressions.stream()
			.allMatch(progression -> progression.getStartDate() != null && progression.getStartDate().isBefore(today));
		if (!allStartedBeforeToday) {
			updateCurrentProgression(employee, jobFamilyId, jobTitleId);
			return;
		}

		EmployeeProgression newProgression = new EmployeeProgression();
		newProgression.setEmployee(employee);
		newProgression.setEmploymentType(currentProgressions.get(0).getEmploymentType());
		newProgression.setStartDate(today);
		newProgression.setIsCurrent(true);
		newProgression.setJobFamilyId(jobFamilyId);
		newProgression.setJobTitleId(jobTitleId);

		currentProgressions.forEach(progression -> {
			progression.setIsCurrent(false);
			progression.setEndDate(today.minusDays(1));
		});
		employee.getEmployeeProgressions().add(newProgression);
	}

	public static void validateUserIsSupervisor(List<Team> teams, User user) {
		List<Long> notSupervisingTeams = teams.stream()
			.filter(team -> team.getEmployees()
				.stream()
				.noneMatch(emp -> emp.getEmployee().getEmployeeId().equals(user.getEmployee().getEmployeeId())
						&& emp.getIsSupervisor()))
			.map(Team::getTeamId)
			.toList();
		if (!notSupervisingTeams.isEmpty()) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_USER_IS_NOT_SUPERVISOR_FOR_SELECTED_TEAMS,
					new String[] { notSupervisingTeams.toString() });
		}
	}

	public static void validateTeamsExist(List<Long> teamIds, List<Team> teams) {
		List<Long> unavailableTeams = teamIds.stream()
			.filter(teamId -> teams.stream().noneMatch(t -> t.getTeamId().equals(teamId)))
			.toList();
		if (!unavailableTeams.isEmpty()) {
			throw new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_TEAM_NOT_FOUND,
					new String[] { unavailableTeams.toString() });
		}
	}

	public static List<EmployeeManager> filterManagersByRoles(List<EmployeeManager> managers, List<Role> roles) {
		if (roles == null || roles.isEmpty()) {
			return List.of();
		}
		return managers.stream().filter(manager -> {
			if (manager == null || manager.getManager() == null || manager.getManager().getEmployeeRole() == null) {
				return false;
			}
			var employeeRole = manager.getManager().getEmployeeRole();
			return (employeeRole.getPeopleRole() != null && roles.contains(employeeRole.getPeopleRole()))
					|| (employeeRole.getAttendanceRole() != null && roles.contains(employeeRole.getAttendanceRole()))
					|| (employeeRole.getLeaveRole() != null && roles.contains(employeeRole.getLeaveRole()))
					|| (employeeRole.getEsignRole() != null && roles.contains(employeeRole.getEsignRole()))
					|| (employeeRole.getOkrRole() != null && roles.contains(employeeRole.getOkrRole()));
		}).toList();
	}

	public static List<EmployeeManager> filterManagersByLeaveRoles(List<EmployeeManager> managers) {
		return filterManagersByRoles(managers, List.of(Role.LEAVE_ADMIN, Role.LEAVE_MANAGER));
	}

	public static List<EmployeeManager> filterManagersByAttendanceRoles(List<EmployeeManager> managers) {
		return filterManagersByRoles(managers, List.of(Role.ATTENDANCE_ADMIN, Role.ATTENDANCE_MANAGER));
	}

	public static Set<RoleLevel> parseRestrictions(String restrictions) {
		Set<RoleLevel> roleLevels = EnumSet.noneOf(RoleLevel.class);
		if (restrictions == null || restrictions.isBlank()) {
			return roleLevels;
		}

		for (String restriction : restrictions.split(RESTRICTION_SEPARATOR)) {
			String roleLevel = restriction.trim();
			if (roleLevel.isEmpty()) {
				continue;
			}
			roleLevels.add(RoleLevel.valueOf(roleLevel));
		}

		return roleLevels;
	}

	public static String toRestrictionsString(Set<RoleLevel> roleLevels) {
		if (roleLevels == null || roleLevels.isEmpty()) {
			return null;
		}

		return roleLevels.stream().map(RoleLevel::name).collect(Collectors.joining(RESTRICTION_SEPARATOR));
	}

	public static boolean isPermissionsChanged(EmployeeRole oldRole, EmployeeRole newRole) {
		if (oldRole == null || newRole == null) {
			return false;
		}
		return !Objects.equals(oldRole.getPeopleRole(), newRole.getPeopleRole())
				|| !Objects.equals(oldRole.getLeaveRole(), newRole.getLeaveRole())
				|| !Objects.equals(oldRole.getAttendanceRole(), newRole.getAttendanceRole())
				|| !Objects.equals(oldRole.getEsignRole(), newRole.getEsignRole())
				|| !Objects.equals(oldRole.getPmRole(), newRole.getPmRole())
				|| !Objects.equals(oldRole.getOkrRole(), newRole.getOkrRole())
				|| !Objects.equals(oldRole.getInvoiceRole(), newRole.getInvoiceRole())
				|| !Objects.equals(oldRole.getCrmRole(), newRole.getCrmRole())
				|| !Objects.equals(oldRole.getIsSuperAdmin(), newRole.getIsSuperAdmin());
	}

	public static void validateBillableRate(Double billableRate) {
		if (billableRate == null) {
			return;
		}

		if (!Double.isFinite(billableRate) || billableRate <= 0) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_INVALID_BILLABLE_RATE);
		}

		if (BigDecimal.valueOf(billableRate).scale() > PeopleConstants.MAX_BILLABLE_RATE_DECIMAL_PLACES) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_INVALID_BILLABLE_RATE_DECIMAL_PLACES,
					new Object[] { PeopleConstants.MAX_BILLABLE_RATE_DECIMAL_PLACES });
		}
	}

	public static List<Holiday> getHolidaysForWorkLocation(List<Holiday> holidays, WorkLocation workLocation) {
		return getHolidaysForWorkLocation(holidays, workLocation != null ? workLocation.getWorkLocationId() : null);
	}

	public static List<Holiday> getHolidaysForWorkLocation(List<Holiday> holidays, Long workLocationId) {
		return holidays.stream()
			.filter(holiday -> holiday.getWorkLocations().isEmpty()
					|| (workLocationId != null && holiday.getWorkLocations()
						.stream()
						.anyMatch(workLocation -> workLocationId.equals(workLocation.getWorkLocationId()))))
			.toList();
	}

	public static boolean isSuperAdminOrPeopleAdmin(Set<String> userRoles) {
		return userRoles.contains(AuthUtil.withRolePrefix(Role.SUPER_ADMIN))
				|| userRoles.contains(AuthUtil.withRolePrefix(Role.PEOPLE_ADMIN));
	}

	public static void normalizeBulkValues(EmployeeBulkDto employeeBulkDto) {
		employeeBulkDto.setTitle(toBulkEnumValue(employeeBulkDto.getTitle()));
		employeeBulkDto.setGender(toBulkEnumValue(employeeBulkDto.getGender()));
		employeeBulkDto.setEmployeeType(toBulkEnumValue(employeeBulkDto.getEmployeeType()));
		employeeBulkDto.setJobFamily(StringUtils.defaultIfBlank(employeeBulkDto.getJobFamily(), null));
		employeeBulkDto.setJobTitle(StringUtils.defaultIfBlank(employeeBulkDto.getJobTitle(), null));
		employeeBulkDto.setJoinedDate(StringUtils.defaultIfBlank(employeeBulkDto.getJoinedDate(), null));

		if (employeeBulkDto.getEmployeePersonalInfo() == null) {
			employeeBulkDto.setEmployeePersonalInfo(new EmployeeBulkPersonalInfoDto());
		}
		EmployeeBulkPersonalInfoDto personalInfo = employeeBulkDto.getEmployeePersonalInfo();
		personalInfo.setBirthDate(StringUtils.defaultIfBlank(personalInfo.getBirthDate(), null));
		personalInfo.setMaritalStatus(toBulkEnumValue(personalInfo.getMaritalStatus()));

		EmployeeBulkProgressionDto progression = employeeBulkDto.getEmployeeProgression();
		if (progression != null) {
			progression.setStartDate(StringUtils.defaultIfBlank(progression.getStartDate(), null));
		}

		EmployeeBulkProbationPeriodDto probationPeriod = employeeBulkDto.getEmployeePeriod();
		if (probationPeriod != null) {
			probationPeriod.setStartDate(StringUtils.defaultIfBlank(probationPeriod.getStartDate(), null));
			probationPeriod.setEndDate(StringUtils.defaultIfBlank(probationPeriod.getEndDate(), null));
		}

		EmployeeBulkEmergencyDto emergency = employeeBulkDto.getEmployeeEmergency();
		if (emergency != null) {
			emergency.setEmergencyRelationship(toBulkEnumValue(emergency.getEmergencyRelationship()));
		}
	}

	public static boolean isPrimaryContact(EmployeeEmergency emergencyContact) {
		return !Boolean.FALSE.equals(emergencyContact.getIsPrimary());
	}

	public static LocalDate toBulkDate(String yearMonthDay) {
		return yearMonthDay == null ? null : LocalDate.parse(yearMonthDay);
	}

	public static String joinEnumNames(Enum<?>[] values) {
		return Arrays.stream(values).map(Enum::name).collect(Collectors.joining(", "));
	}

	private static String toBulkEnumValue(String value) {
		return StringUtils.isBlank(value) ? null : value.toUpperCase();
	}

}
