package com.skapp.community.leaveplanner.service.impl;

import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.payload.response.BulkStatusSummaryDto;
import com.skapp.community.common.payload.response.PageDto;
import com.skapp.community.common.payload.response.ResponseEntityDto;
import com.skapp.community.common.util.CommonModuleUtils;
import com.skapp.community.common.util.DateTimeUtils;
import com.skapp.community.common.util.MessageUtil;
import com.skapp.community.common.util.StringUtils;
import com.skapp.community.common.util.Validation;
import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import com.skapp.community.leaveplanner.constant.LeavePolicyConstant;
import com.skapp.community.leaveplanner.mapper.LeaveMapper;
import com.skapp.community.leaveplanner.model.EmployeeLeavePolicy;
import com.skapp.community.leaveplanner.model.LeavePolicy;
import com.skapp.community.leaveplanner.payload.PolicyLeaveBalanceDto;
import com.skapp.community.leaveplanner.payload.PolicyLeaveDateWindowDto;
import com.skapp.community.leaveplanner.payload.request.AssignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.BulkAssignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.BulkAssignPolicyRowDto;
import com.skapp.community.leaveplanner.payload.request.EmployeeLeavePolicyFilterDto;
import com.skapp.community.leaveplanner.payload.request.UnassignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.response.BulkAssignErrorLogDto;
import com.skapp.community.leaveplanner.payload.response.BulkAssignResponseDto;
import com.skapp.community.leaveplanner.payload.response.EmployeeLeavePolicyResponseDto;
import com.skapp.community.leaveplanner.repository.EmployeeLeavePolicyDao;
import com.skapp.community.leaveplanner.repository.LeavePolicyDao;
import com.skapp.community.leaveplanner.service.EmployeeLeavePolicyService;
import com.skapp.community.leaveplanner.service.LeaveEmailService;
import com.skapp.community.leaveplanner.service.LeaveNotificationService;
import com.skapp.community.leaveplanner.service.LeavePolicyService;
import com.skapp.community.leaveplanner.service.PolicyLeaveService;
import com.skapp.community.leaveplanner.type.EffectiveDateType;
import com.skapp.community.leaveplanner.util.EmployeeLeavePolicyUtil;
import com.skapp.community.leaveplanner.util.PolicyLeaveAccrualUtil;
import com.skapp.community.leaveplanner.type.EmployeeLeavePolicyStatus;
import com.skapp.community.leaveplanner.type.LeavePolicyStatus;
import com.skapp.community.peopleplanner.constant.PeopleConstants;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.repository.EmployeeDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeLeavePolicyServiceImpl implements EmployeeLeavePolicyService {

	private final EmployeeLeavePolicyDao employeeLeavePolicyDao;

	private final LeavePolicyDao leavePolicyDao;

	private final EmployeeDao employeeDao;

	private final LeaveMapper leaveMapper;

	private final PolicyLeaveService policyLeaveService;

	private final LeavePolicyService leavePolicyService;

	private final MessageUtil messageUtil;

	private final PlatformTransactionManager transactionManager;

	private final LeaveEmailService leaveEmailService;

	private final LeaveNotificationService leaveNotificationService;

	@Override
	@Transactional
	public ResponseEntityDto assignLeavePolicy(AssignLeavePolicyRequestDto assignLeavePolicyRequestDto) {
		log.info("assignLeavePolicy: execution started");

		EmployeeLeavePolicyUtil.validateRequiredFields(assignLeavePolicyRequestDto);

		Employee employee = employeeDao.findByEmployeeId(assignLeavePolicyRequestDto.getEmployeeId())
			.orElseThrow(() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_EMPLOYEE_NOT_FOUND));

		if (!CommonModuleUtils.isAssignableMember(employee)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_EMPLOYEE_NOT_ELIGIBLE_FOR_POLICY);
		}

		LeavePolicy policy = leavePolicyDao.findById(assignLeavePolicyRequestDto.getPolicyId())
			.orElseThrow(() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_NOT_FOUND));

		if (policy.getStatus() != LeavePolicyStatus.ACTIVE) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_NOT_ACTIVE);
		}

		if (PolicyLeaveAccrualUtil.isSriLankaLaw(policy)
				&& assignLeavePolicyRequestDto.getEffectiveDateType() == EffectiveDateType.SPECIFIC) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_JOIN_DATE_REQUIRED_FOR_LAW);
		}

		LocalDate effectiveFrom = EmployeeLeavePolicyUtil.resolveEffectiveFrom(assignLeavePolicyRequestDto, employee);
		EmployeeLeavePolicy currentActiveAssignment = employeeLeavePolicyDao
			.findByEmployeeIdAndLeaveTypeIdAndStatus(employee.getEmployeeId(), policy.getLeaveType().getId(),
					EmployeeLeavePolicyStatus.ACTIVE)
			.orElse(null);

		if (EmployeeLeavePolicyUtil.isPolicyAlreadyAssigned(currentActiveAssignment, policy)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_ASSIGNED);
		}

		if (assignLeavePolicyRequestDto.getEffectiveDateType() == EffectiveDateType.SPECIFIC) {
			validateSpecificEffectiveDate(effectiveFrom, employee);
		}

		EmployeeLeavePolicy employeeLeavePolicy = assignPolicyToEmployee(employee, policy, effectiveFrom,
				assignLeavePolicyRequestDto.getEffectiveDateType(), currentActiveAssignment);

		log.info("assignLeavePolicy: execution ended");
		return new ResponseEntityDto(false,
				leaveMapper.employeeLeavePolicyToEmployeeLeavePolicyResponseDto(employeeLeavePolicy));
	}

	@Override
	public ResponseEntityDto bulkAssignLeavePolicies(BulkAssignLeavePolicyRequestDto bulkAssignLeavePolicyRequestDto) {
		log.info("bulkAssignLeavePolicies: execution started");

		List<BulkAssignPolicyRowDto> assignmentRows = bulkAssignLeavePolicyRequestDto.getAssignments() != null
				? bulkAssignLeavePolicyRequestDto.getAssignments() : List.of();
		if (assignmentRows.size() > LeavePolicyConstant.MAX_BULK_ASSIGN_ROWS) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_BULK_ROW_LIMIT_EXCEEDED,
					new String[] { String.valueOf(LeavePolicyConstant.MAX_BULK_ASSIGN_ROWS) });
		}
		if (assignmentRows.isEmpty()) {
			log.info("bulkAssignLeavePolicies: execution ended");
			return new ResponseEntityDto(false, buildBulkAssignResponse(List.of(), new BulkStatusSummaryDto()));
		}

		Set<String> employeeEmails = assignmentRows.stream()
			.map(row -> StringUtils.normalizeEmail(row.getEmployeeEmail()))
			.collect(Collectors.toSet());
		Set<String> policyNames = assignmentRows.stream()
			.map(row -> StringUtils.normalizeName(row.getPolicyName()))
			.collect(Collectors.toSet());

		Map<String, Employee> employeesByEmail = employeeDao.findEmployeesByEmailsIgnoreCase(employeeEmails)
			.stream()
			.collect(Collectors.toMap(employee -> StringUtils.normalizeEmail(employee.getUser().getEmail()),
					Function.identity()));

		Map<String, List<LeavePolicy>> policiesByName = leavePolicyDao
			.findByNamesIgnoreCaseAndStatus(policyNames, LeavePolicyStatus.ACTIVE)
			.stream()
			.collect(Collectors.groupingBy(policy -> StringUtils.normalizeName(policy.getName())));

		List<Long> employeeIds = employeesByEmail.values()
			.stream()
			.filter(CommonModuleUtils::isAssignableMember)
			.map(Employee::getEmployeeId)
			.toList();
		List<EmployeeLeavePolicy> currentActiveAssignments = employeeIds.isEmpty() ? List.of()
				: employeeLeavePolicyDao.findByEmployeeIdsAndStatus(employeeIds, EmployeeLeavePolicyStatus.ACTIVE);
		Map<EmployeeLeaveTypeKey, EmployeeLeavePolicy> activeAssignments = currentActiveAssignments.stream()
			.collect(Collectors.toMap(assignment -> new EmployeeLeaveTypeKey(assignment.getEmployee().getEmployeeId(),
					assignment.getPolicy().getLeaveType().getId()), assignment -> assignment));

		List<BulkAssignErrorLogDto> errorLogs = new ArrayList<>();
		BulkStatusSummaryDto summary = new BulkStatusSummaryDto();
		Set<EmployeeLeaveTypeKey> processedEmployeeLeaveTypes = new HashSet<>();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		PolicyLeaveDateWindowDto allowedWindow = policyLeaveService.getAllowedEffectiveDateWindow();

		for (int rowIndex = 0; rowIndex < assignmentRows.size(); rowIndex++) {
			BulkAssignPolicyRowDto row = assignmentRows.get(rowIndex);
			String error;
			try {
				error = transactionTemplate.execute(status -> validateAndAssignRow(row, employeesByEmail,
						policiesByName, activeAssignments, processedEmployeeLeaveTypes, allowedWindow));
			}
			catch (Exception exception) {
				log.error("bulkAssignLeavePolicies: unexpected failure for row {}", rowIndex, exception);
				error = messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_ROW_FAILED);
			}

			if (error != null) {
				BulkAssignErrorLogDto errorLog = new BulkAssignErrorLogDto();
				errorLog.setEmployeeEmail(row.getEmployeeEmail());
				errorLog.setPolicyName(row.getPolicyName());
				errorLog.setEffectiveDate(row.getEffectiveDate());
				errorLog.setError(error);
				errorLogs.add(errorLog);
				summary.incrementFailedCount();
			}
			else {
				summary.incrementSuccessCount();
			}
		}

		log.info("bulkAssignLeavePolicies: execution ended");
		return new ResponseEntityDto(false, buildBulkAssignResponse(errorLogs, summary));
	}

	@Override
	@Transactional
	public ResponseEntityDto unassignLeavePolicy(UnassignLeavePolicyRequestDto unassignLeavePolicyRequestDto) {
		log.info("unassignLeavePolicy: execution started");

		EmployeeLeavePolicyUtil.validateRequiredFields(unassignLeavePolicyRequestDto);

		EmployeeLeavePolicy activeEmployeeLeavePolicy = employeeLeavePolicyDao
			.findByEmployeeIdAndPolicyIdAndStatus(unassignLeavePolicyRequestDto.getEmployeeId(),
					unassignLeavePolicyRequestDto.getPolicyId(), EmployeeLeavePolicyStatus.ACTIVE)
			.orElseThrow(() -> new ModuleException(LeaveMessageConstant.LEAVE_ERROR_EMPLOYEE_LEAVE_POLICY_NOT_FOUND));

		markEmployeeLeavePolicyEnded(activeEmployeeLeavePolicy);
		leavePolicyService.voidEmployeePolicyLeaveRequests(activeEmployeeLeavePolicy.getEmployee().getEmployeeId(),
				activeEmployeeLeavePolicy.getPolicy().getId());
		addLeavePolicyRemovedTimelineRecord(activeEmployeeLeavePolicy.getEmployee(),
				activeEmployeeLeavePolicy.getPolicy());

		log.info("unassignLeavePolicy: execution ended");
		return new ResponseEntityDto(false,
				leaveMapper.employeeLeavePolicyToEmployeeLeavePolicyResponseDto(activeEmployeeLeavePolicy));
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getEmployeeLeavePolicies(Long employeeId, EmployeeLeavePolicyFilterDto filterDto) {
		log.info("getEmployeeLeavePolicies: execution started");

		Pageable pageable = filterDto.getSize() < 0 ? Pageable.unpaged()
				: PageRequest.of(filterDto.getPage(), filterDto.getSize());
		Page<EmployeeLeavePolicy> activeEmployeeLeavePolicies = employeeLeavePolicyDao
			.findByEmployeeIdAndStatusOrderByEffectiveFromDescIdDesc(employeeId, EmployeeLeavePolicyStatus.ACTIVE,
					pageable);

		List<EmployeeLeavePolicy> assignments = activeEmployeeLeavePolicies.getContent();
		Map<Long, PolicyLeaveBalanceDto> balancesByAssignment = policyLeaveService.calculateBalancesForYear(employeeId,
				assignments, null);
		List<EmployeeLeavePolicyResponseDto> items = assignments.stream()
			.map(assignment -> toEmployeeLeavePolicyWithBalance(assignment,
					balancesByAssignment.get(assignment.getId())))
			.toList();

		PageDto pageDto = new PageDto();
		pageDto.setItems(items);
		pageDto.setCurrentPage(activeEmployeeLeavePolicies.getNumber());
		pageDto.setTotalItems(activeEmployeeLeavePolicies.getTotalElements());
		pageDto.setTotalPages(activeEmployeeLeavePolicies.getTotalPages());

		log.info("getEmployeeLeavePolicies: execution ended");
		return new ResponseEntityDto(false, pageDto);
	}

	private EmployeeLeavePolicyResponseDto toEmployeeLeavePolicyWithBalance(EmployeeLeavePolicy assignment,
			PolicyLeaveBalanceDto balance) {
		EmployeeLeavePolicyResponseDto responseDto = leaveMapper
			.employeeLeavePolicyToEmployeeLeavePolicyResponseDto(assignment);

		responseDto.setTotalDaysAllocated(balance.getTotalDaysAllocated());
		responseDto.setTotalDaysUsed(balance.getTotalDaysUsed());
		responseDto.setBalanceInDays(balance.getBalanceInDays());
		responseDto.setIsUnlimited(balance.isUnlimited());
		return responseDto;
	}

	private String validateAndAssignRow(BulkAssignPolicyRowDto row, Map<String, Employee> employeesByEmail,
			Map<String, List<LeavePolicy>> policiesByName,
			Map<EmployeeLeaveTypeKey, EmployeeLeavePolicy> activeAssignments,
			Set<EmployeeLeaveTypeKey> processedEmployeeLeaveTypes, PolicyLeaveDateWindowDto allowedWindow) {
		String employeeEmail = StringUtils.normalizeEmail(row.getEmployeeEmail());
		if (employeeEmail.isEmpty()) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_EMAIL_REQUIRED);
		}
		if (employeeEmail.length() > PeopleConstants.MAX_EMAIL_LENGTH
				|| !Validation.EMAIL_PATTERN.matcher(employeeEmail).matches()) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_EMAIL_INVALID,
					new String[] { row.getEmployeeEmail() });
		}
		Employee employee = employeesByEmail.get(employeeEmail);
		if (employee == null) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_NOT_FOUND,
					new String[] { row.getEmployeeEmail() });
		}
		if (!CommonModuleUtils.isAssignableMember(employee)) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_NOT_ELIGIBLE,
					new String[] { row.getEmployeeEmail() });
		}

		List<LeavePolicy> policies = policiesByName.getOrDefault(StringUtils.normalizeName(row.getPolicyName()),
				List.of());
		if (policies.isEmpty()) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_POLICY_NOT_FOUND,
					new String[] { row.getPolicyName() });
		}
		if (policies.size() > 1) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_POLICY_MULTIPLE_FOUND,
					new String[] { row.getPolicyName() });
		}
		LeavePolicy policy = policies.getFirst();

		EmployeeLeaveTypeKey employeeLeaveTypeKey = new EmployeeLeaveTypeKey(employee.getEmployeeId(),
				policy.getLeaveType().getId());
		if (processedEmployeeLeaveTypes.contains(employeeLeaveTypeKey)) {
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_DUPLICATE_ROW,
					new String[] { row.getEmployeeEmail(), policy.getLeaveType().getName() });
		}

		EmployeeLeavePolicy currentActiveAssignment = activeAssignments.get(employeeLeaveTypeKey);
		if (EmployeeLeavePolicyUtil.isPolicyAlreadyAssigned(currentActiveAssignment, policy)) {
			processedEmployeeLeaveTypes.add(employeeLeaveTypeKey);
			return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_ASSIGNED);
		}

		EffectiveDateType effectiveDateType;
		LocalDate effectiveFrom;
		if (StringUtils.isNullOrBlank(row.getEffectiveDate())) {
			if (employee.getJoinDate() == null) {
				return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_HIRE_DATE_UNAVAILABLE,
						new String[] { row.getEmployeeEmail() });
			}
			effectiveDateType = EffectiveDateType.JOIN_DATE;
			effectiveFrom = employee.getJoinDate();
		}
		else {
			if (PolicyLeaveAccrualUtil.isSriLankaLaw(policy)) {
				return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_JOIN_DATE_REQUIRED_FOR_LAW);
			}
			effectiveFrom = DateTimeUtils.parseDayMonthYearDate(row.getEffectiveDate());
			if (effectiveFrom == null) {
				return messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_INVALID_DATE);
			}
			if (EmployeeLeavePolicyUtil.isBeforeJoinDate(effectiveFrom, employee)) {
				return messageUtil.getMessage(
						LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
						EmployeeLeavePolicyUtil.getJoinDateMessageArgs(employee));
			}
			if (EmployeeLeavePolicyUtil.isOutsideWindow(effectiveFrom, allowedWindow)) {
				return messageUtil.getMessage(
						LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES,
						EmployeeLeavePolicyUtil.getWindowMessageArgs(allowedWindow));
			}
			effectiveDateType = EffectiveDateType.SPECIFIC;
		}

		assignPolicyToEmployee(employee, policy, effectiveFrom, effectiveDateType, currentActiveAssignment);
		processedEmployeeLeaveTypes.add(employeeLeaveTypeKey);
		return null;
	}

	private void validateSpecificEffectiveDate(LocalDate effectiveFrom, Employee employee) {
		if (EmployeeLeavePolicyUtil.isBeforeJoinDate(effectiveFrom, employee)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE,
					EmployeeLeavePolicyUtil.getJoinDateMessageArgs(employee));
		}

		PolicyLeaveDateWindowDto allowedWindow = policyLeaveService.getAllowedEffectiveDateWindow();
		if (EmployeeLeavePolicyUtil.isOutsideWindow(effectiveFrom, allowedWindow)) {
			throw new ModuleException(
					LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES,
					EmployeeLeavePolicyUtil.getWindowMessageArgs(allowedWindow));
		}
	}

	private EmployeeLeavePolicy assignPolicyToEmployee(Employee employee, LeavePolicy policy, LocalDate effectiveFrom,
			EffectiveDateType effectiveDateType, EmployeeLeavePolicy currentActiveAssignment) {
		LeavePolicy previousPolicy = currentActiveAssignment != null ? currentActiveAssignment.getPolicy() : null;
		if (currentActiveAssignment != null) {
			markEmployeeLeavePolicyEnded(currentActiveAssignment);
			leavePolicyService.voidEmployeePolicyLeaveRequests(employee.getEmployeeId(), previousPolicy.getId());
		}

		EmployeeLeavePolicy employeeLeavePolicy = new EmployeeLeavePolicy();
		employeeLeavePolicy.setEmployee(employee);
		employeeLeavePolicy.setPolicy(policy);
		employeeLeavePolicy.setEffectiveDateType(effectiveDateType);
		employeeLeavePolicy.setEffectiveFrom(effectiveFrom);
		employeeLeavePolicy.setStatus(EmployeeLeavePolicyStatus.ACTIVE);
		EmployeeLeavePolicy savedEmployeeLeavePolicy = employeeLeavePolicyDao.save(employeeLeavePolicy);

		addLeavePolicyAssignedTimelineRecord(employee, previousPolicy, policy);
		leaveNotificationService.sendPolicyAssignedEmployeeNotification(savedEmployeeLeavePolicy);
		leaveEmailService.sendPolicyAssignedEmployeeEmail(savedEmployeeLeavePolicy);
		return savedEmployeeLeavePolicy;
	}

	protected void addLeavePolicyAssignedTimelineRecord(Employee employee, LeavePolicy previousPolicy,
			LeavePolicy newPolicy) {
	}

	protected void addLeavePolicyRemovedTimelineRecord(Employee employee, LeavePolicy policy) {
	}

	private void markEmployeeLeavePolicyEnded(EmployeeLeavePolicy employeeLeavePolicy) {
		employeeLeavePolicy.setStatus(EmployeeLeavePolicyStatus.ENDED);
		employeeLeavePolicyDao.save(employeeLeavePolicy);
	}

	private BulkAssignResponseDto buildBulkAssignResponse(List<BulkAssignErrorLogDto> errorLogs,
			BulkStatusSummaryDto summary) {
		BulkAssignResponseDto response = new BulkAssignResponseDto();
		response.setBulkRecordErrorLogs(errorLogs);
		response.setBulkStatusSummary(summary);
		return response;
	}

	private record EmployeeLeaveTypeKey(Long employeeId, Long leaveTypeId) {
	}

}
