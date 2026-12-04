package com.skapp.community.leaveplanner.service.impl;

import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.payload.response.BulkStatusSummaryDto;
import com.skapp.community.common.payload.response.PageDto;
import com.skapp.community.common.payload.response.ResponseEntityDto;
import com.skapp.community.common.util.DateTimeUtils;
import com.skapp.community.common.util.MessageUtil;
import com.skapp.community.common.util.StringUtils;
import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import com.skapp.community.leaveplanner.constant.LeavePolicyConstant;
import com.skapp.community.leaveplanner.mapper.LeaveMapper;
import com.skapp.community.leaveplanner.model.EmployeeLeavePolicy;
import com.skapp.community.leaveplanner.model.LeavePolicy;
import com.skapp.community.leaveplanner.payload.PolicyLeaveBalanceDto;
import com.skapp.community.leaveplanner.payload.request.AssignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.BulkAssignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.BulkAssignPolicyRowDto;
import com.skapp.community.leaveplanner.payload.request.EmployeeLeavePolicyFilterDto;
import com.skapp.community.leaveplanner.payload.request.UnassignLeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.response.BulkAssignErrorLogDto;
import com.skapp.community.leaveplanner.payload.response.BulkAssignRecordDto;
import com.skapp.community.leaveplanner.payload.response.BulkAssignResponseDto;
import com.skapp.community.leaveplanner.payload.response.EmployeeLeavePolicyResponseDto;
import com.skapp.community.leaveplanner.repository.EmployeeLeavePolicyDao;
import com.skapp.community.leaveplanner.repository.LeavePolicyDao;
import com.skapp.community.leaveplanner.service.EmployeeLeavePolicyService;
import com.skapp.community.leaveplanner.service.LeaveEmailService;
import com.skapp.community.leaveplanner.service.LeaveNotificationService;
import com.skapp.community.leaveplanner.service.PolicyLeaveService;
import com.skapp.community.leaveplanner.type.EffectiveDateType;
import com.skapp.community.leaveplanner.util.EmployeeLeavePolicyUtil;
import com.skapp.community.leaveplanner.type.EmployeeLeavePolicyStatus;
import com.skapp.community.leaveplanner.type.LeavePolicyStatus;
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

		LeavePolicy policy = leavePolicyDao.findById(assignLeavePolicyRequestDto.getPolicyId())
			.orElseThrow(() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_NOT_FOUND));

		if (policy.getStatus() != LeavePolicyStatus.ACTIVE) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_NOT_ACTIVE);
		}

		LocalDate effectiveFrom = EmployeeLeavePolicyUtil.resolveEffectiveFrom(assignLeavePolicyRequestDto, employee);
		EmployeeLeavePolicy currentActiveAssignment = employeeLeavePolicyDao
			.findByEmployeeIdAndLeaveTypeIdAndStatus(employee.getEmployeeId(), policy.getLeaveType().getId(),
					EmployeeLeavePolicyStatus.ACTIVE)
			.orElse(null);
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
			return new ResponseEntityDto(false,
					buildBulkAssignResponse(List.of(), List.of(), new BulkStatusSummaryDto()));
		}

		Set<String> employeeNames = assignmentRows.stream()
			.map(row -> StringUtils.normalizeName(row.getEmployeeName()))
			.collect(Collectors.toSet());
		Set<String> policyNames = assignmentRows.stream()
			.map(row -> StringUtils.normalizeName(row.getPolicyName()))
			.collect(Collectors.toSet());

		Map<String, List<Employee>> employeesByName = employeeDao.findActiveEmployeesByExactNames(employeeNames)
			.stream()
			.collect(Collectors.groupingBy(employee -> StringUtils.normalizeName(employee.getFullName())));

		Map<String, List<LeavePolicy>> policiesByName = leavePolicyDao
			.findByNamesIgnoreCaseAndStatus(policyNames, LeavePolicyStatus.ACTIVE)
			.stream()
			.collect(Collectors.groupingBy(policy -> StringUtils.normalizeName(policy.getName())));

		List<Long> employeeIds = employeesByName.values()
			.stream()
			.flatMap(List::stream)
			.map(Employee::getEmployeeId)
			.toList();
		List<EmployeeLeavePolicy> currentActiveAssignments = employeeIds.isEmpty() ? List.of()
				: employeeLeavePolicyDao.findByEmployeeIdsAndStatus(employeeIds, EmployeeLeavePolicyStatus.ACTIVE);
		Map<EmployeeLeaveTypeKey, EmployeeLeavePolicy> activeAssignments = currentActiveAssignments.stream()
			.collect(Collectors.toMap(assignment -> new EmployeeLeaveTypeKey(assignment.getEmployee().getEmployeeId(),
					assignment.getPolicy().getLeaveType().getId()), assignment -> assignment));

		List<BulkAssignErrorLogDto> errorLogs = new ArrayList<>();
		List<BulkAssignRecordDto> assignmentRecords = new ArrayList<>();
		BulkStatusSummaryDto summary = new BulkStatusSummaryDto();
		Set<EmployeeLeaveTypeKey> processedEmployeeLeaveTypes = new HashSet<>();
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

		for (int rowIndex = 0; rowIndex < assignmentRows.size(); rowIndex++) {
			BulkAssignPolicyRowDto row = assignmentRows.get(rowIndex);
			BulkAssignRowOutcome outcome;
			try {
				outcome = transactionTemplate.execute(status -> validateAndAssignRow(row, employeesByName,
						policiesByName, activeAssignments, processedEmployeeLeaveTypes));
			}
			catch (Exception exception) {
				log.error("bulkAssignLeavePolicies: unexpected failure for row {}", rowIndex, exception);
				outcome = BulkAssignRowOutcome
					.rejected(messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_ROW_FAILED));
			}

			if (outcome.error() != null) {
				BulkAssignErrorLogDto errorLog = new BulkAssignErrorLogDto();
				errorLog.setEmployeeName(row.getEmployeeName());
				errorLog.setPolicyName(row.getPolicyName());
				errorLog.setEffectiveDate(row.getEffectiveDate());
				errorLog.setError(outcome.error());
				errorLogs.add(errorLog);
				summary.incrementFailedCount();
			}
			else {
				assignmentRecords.add(buildBulkAssignRecord(row, outcome.assignment()));
				summary.incrementSuccessCount();
			}
		}

		log.info("bulkAssignLeavePolicies: execution ended");
		return new ResponseEntityDto(false, buildBulkAssignResponse(errorLogs, assignmentRecords, summary));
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

	private BulkAssignRowOutcome validateAndAssignRow(BulkAssignPolicyRowDto row,
			Map<String, List<Employee>> employeesByName, Map<String, List<LeavePolicy>> policiesByName,
			Map<EmployeeLeaveTypeKey, EmployeeLeavePolicy> activeAssignments,
			Set<EmployeeLeaveTypeKey> processedEmployeeLeaveTypes) {
		List<Employee> employees = employeesByName.getOrDefault(StringUtils.normalizeName(row.getEmployeeName()),
				List.of());
		if (employees.isEmpty()) {
			return BulkAssignRowOutcome.rejected(messageUtil.getMessage(
					LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_NOT_FOUND, new String[] { row.getEmployeeName() }));
		}
		if (employees.size() > 1) {
			return BulkAssignRowOutcome
				.rejected(messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_EMPLOYEE_MULTIPLE_FOUND,
						new String[] { row.getEmployeeName() }));
		}
		Employee employee = employees.getFirst();

		List<LeavePolicy> policies = policiesByName.getOrDefault(StringUtils.normalizeName(row.getPolicyName()),
				List.of());
		if (policies.isEmpty()) {
			return BulkAssignRowOutcome.rejected(messageUtil.getMessage(
					LeaveMessageConstant.LEAVE_ERROR_BULK_POLICY_NOT_FOUND, new String[] { row.getPolicyName() }));
		}
		if (policies.size() > 1) {
			return BulkAssignRowOutcome.rejected(messageUtil.getMessage(
					LeaveMessageConstant.LEAVE_ERROR_BULK_POLICY_MULTIPLE_FOUND, new String[] { row.getPolicyName() }));
		}
		LeavePolicy policy = policies.getFirst();

		EmployeeLeaveTypeKey employeeLeaveTypeKey = new EmployeeLeaveTypeKey(employee.getEmployeeId(),
				policy.getLeaveType().getId());
		if (processedEmployeeLeaveTypes.contains(employeeLeaveTypeKey)) {
			return BulkAssignRowOutcome
				.rejected(messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_DUPLICATE_ROW,
						new String[] { employee.getFullName(), policy.getLeaveType().getName() }));
		}

		EffectiveDateType effectiveDateType;
		LocalDate effectiveFrom;
		if (StringUtils.isNullOrBlank(row.getEffectiveDate())) {
			if (employee.getJoinDate() == null) {
				return BulkAssignRowOutcome
					.rejected(messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_HIRE_DATE_UNAVAILABLE,
							new String[] { row.getEmployeeName() }));
			}
			effectiveDateType = EffectiveDateType.JOIN_DATE;
			effectiveFrom = employee.getJoinDate();
		}
		else {
			effectiveFrom = DateTimeUtils.parseDayMonthYearDate(row.getEffectiveDate());
			if (effectiveFrom == null) {
				return BulkAssignRowOutcome
					.rejected(messageUtil.getMessage(LeaveMessageConstant.LEAVE_ERROR_BULK_INVALID_DATE));
			}
			effectiveDateType = EffectiveDateType.SPECIFIC;
		}

		EmployeeLeavePolicy assignment = assignPolicyToEmployee(employee, policy, effectiveFrom, effectiveDateType,
				activeAssignments.get(employeeLeaveTypeKey));
		processedEmployeeLeaveTypes.add(employeeLeaveTypeKey);
		return BulkAssignRowOutcome.assigned(assignment);
	}

	private EmployeeLeavePolicy assignPolicyToEmployee(Employee employee, LeavePolicy policy, LocalDate effectiveFrom,
			EffectiveDateType effectiveDateType, EmployeeLeavePolicy currentActiveAssignment) {
		if (currentActiveAssignment != null) {
			if (currentActiveAssignment.getPolicy().getId().equals(policy.getId())
					&& effectiveFrom.equals(currentActiveAssignment.getEffectiveFrom())
					&& currentActiveAssignment.getEffectiveDateType() == effectiveDateType) {
				return currentActiveAssignment;
			}
			markEmployeeLeavePolicyEnded(currentActiveAssignment);
		}

		EmployeeLeavePolicy employeeLeavePolicy = new EmployeeLeavePolicy();
		employeeLeavePolicy.setEmployee(employee);
		employeeLeavePolicy.setPolicy(policy);
		employeeLeavePolicy.setEffectiveDateType(effectiveDateType);
		employeeLeavePolicy.setEffectiveFrom(effectiveFrom);
		employeeLeavePolicy.setStatus(EmployeeLeavePolicyStatus.ACTIVE);
		EmployeeLeavePolicy savedEmployeeLeavePolicy = employeeLeavePolicyDao.save(employeeLeavePolicy);

		LeavePolicy previousPolicy = currentActiveAssignment != null ? currentActiveAssignment.getPolicy() : null;
		if (previousPolicy == null || !previousPolicy.getId().equals(policy.getId())) {
			addLeavePolicyAssignedTimelineRecord(employee, previousPolicy, policy);
			leaveNotificationService.sendPolicyAssignedEmployeeNotification(savedEmployeeLeavePolicy);
			leaveEmailService.sendPolicyAssignedEmployeeEmail(savedEmployeeLeavePolicy);
		}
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

	private BulkAssignRecordDto buildBulkAssignRecord(BulkAssignPolicyRowDto row, EmployeeLeavePolicy assignment) {
		BulkAssignRecordDto assignmentRecord = new BulkAssignRecordDto();
		assignmentRecord.setEmployeeName(row.getEmployeeName());
		assignmentRecord.setPolicyName(row.getPolicyName());
		assignmentRecord.setEffectiveDate(row.getEffectiveDate());
		assignmentRecord.setEffectiveFrom(assignment.getEffectiveFrom());
		assignmentRecord.setEffectiveDateType(assignment.getEffectiveDateType());
		return assignmentRecord;
	}

	private BulkAssignResponseDto buildBulkAssignResponse(List<BulkAssignErrorLogDto> errorLogs,
			List<BulkAssignRecordDto> assignmentRecords, BulkStatusSummaryDto summary) {
		BulkAssignResponseDto response = new BulkAssignResponseDto();
		response.setBulkRecordErrorLogs(errorLogs);
		response.setBulkRecordAssignments(assignmentRecords);
		response.setBulkStatusSummary(summary);
		return response;
	}

	private record EmployeeLeaveTypeKey(Long employeeId, Long leaveTypeId) {
	}

	private record BulkAssignRowOutcome(String error, EmployeeLeavePolicy assignment) {

		private static BulkAssignRowOutcome rejected(String error) {
			return new BulkAssignRowOutcome(error, null);
		}

		private static BulkAssignRowOutcome assigned(EmployeeLeavePolicy assignment) {
			return new BulkAssignRowOutcome(null, assignment);
		}

	}

}
