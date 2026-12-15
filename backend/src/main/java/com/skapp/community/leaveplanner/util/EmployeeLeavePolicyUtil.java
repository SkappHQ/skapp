package com.skapp.community.leaveplanner.util;

import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.type.EmailBodyTemplates;
import com.skapp.community.common.util.DateTimeUtils;
import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import com.skapp.community.leaveplanner.model.EmployeeLeavePolicy;
import com.skapp.community.leaveplanner.model.LeavePolicy;
import com.skapp.community.leaveplanner.payload.PolicyLeaveDateWindowDto;
import com.skapp.community.leaveplanner.payload.request.AssignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.UnassignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.type.EffectiveDateType;
import com.skapp.community.leaveplanner.type.PolicyType;
import com.skapp.community.peopleplanner.model.Employee;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;

@UtilityClass
public class EmployeeLeavePolicyUtil {

	public static void validateRequiredFields(AssignLeavePolicyRequestDto dto) {
		if (dto.getEmployeeId() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EMPLOYEE_ID_REQUIRED);
		}
		if (dto.getPolicyId() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_POLICY_ID_REQUIRED);
		}
		if (dto.getEffectiveDateType() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_TYPE_REQUIRED);
		}
	}

	public static void validateRequiredFields(UnassignLeavePolicyRequestDto dto) {
		if (dto.getEmployeeId() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EMPLOYEE_ID_REQUIRED);
		}
		if (dto.getPolicyId() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_POLICY_ID_REQUIRED);
		}
	}

	public static LocalDate resolveEffectiveFrom(AssignLeavePolicyRequestDto dto, Employee employee) {
		if (dto.getEffectiveDateType() == EffectiveDateType.SPECIFIC) {
			if (dto.getSpecificDate() == null) {
				throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_SPECIFIC_DATE_REQUIRED);
			}
			return dto.getSpecificDate();
		}

		if (employee.getJoinDate() == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_JOIN_DATE_UNAVAILABLE);
		}
		return employee.getJoinDate();
	}

	public static boolean isPolicyAlreadyAssigned(EmployeeLeavePolicy currentActiveAssignment, LeavePolicy policy) {
		return currentActiveAssignment != null && currentActiveAssignment.getPolicy().getId().equals(policy.getId());
	}

	public static boolean isBeforeJoinDate(LocalDate effectiveFrom, Employee employee) {
		return employee.getJoinDate() != null && effectiveFrom.isBefore(employee.getJoinDate());
	}

	public static String[] getJoinDateMessageArgs(Employee employee) {
		return new String[] { DateTimeUtils.formatDayMonthYearDate(employee.getJoinDate()) };
	}

	public static boolean isOutsideWindow(LocalDate effectiveFrom, PolicyLeaveDateWindowDto allowedWindow) {
		return effectiveFrom.isBefore(allowedWindow.getStartDate())
				|| effectiveFrom.isAfter(allowedWindow.getEndDate());
	}

	public static String[] getWindowMessageArgs(PolicyLeaveDateWindowDto allowedWindow) {
		return new String[] { DateTimeUtils.formatDayMonthYearDate(allowedWindow.getStartDate()),
				DateTimeUtils.formatDayMonthYearDate(allowedWindow.getEndDate()) };
	}

	public static EmailBodyTemplates getPolicyAssignedTemplate(PolicyType policyType) {
		return policyType == PolicyType.FLEXIBLE ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_FLEXIBLE_POLICY_ASSIGNED
				: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_ACCRUAL_POLICY_ASSIGNED;
	}

}
