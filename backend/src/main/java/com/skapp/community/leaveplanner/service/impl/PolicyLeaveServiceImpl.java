package com.skapp.community.leaveplanner.service.impl;

import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.model.Notification;
import com.skapp.community.common.model.User;
import com.skapp.community.common.payload.response.PageDto;
import com.skapp.community.common.payload.response.ResponseEntityDto;
import com.skapp.community.common.repository.NotificationDao;
import com.skapp.community.common.service.EmailService;
import com.skapp.community.common.service.NotificationService;
import com.skapp.community.common.service.UserService;
import com.skapp.community.common.service.TimeZoneService;
import com.skapp.community.common.type.EmailBodyTemplates;
import com.skapp.community.common.type.NotificationCategory;
import com.skapp.community.common.type.NotificationType;
import com.skapp.community.common.type.Role;
import com.skapp.community.common.util.MessageUtil;
import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import com.skapp.community.leaveplanner.constant.LeaveModuleConstant;
import com.skapp.community.leaveplanner.constant.PolicyLeaveConstant;
import com.skapp.community.leaveplanner.mapper.LeaveMapper;
import com.skapp.community.leaveplanner.model.EmployeeLeavePolicy;
import com.skapp.community.leaveplanner.model.LeavePolicy;
import com.skapp.community.leaveplanner.model.PolicyLeaveRequest;
import com.skapp.community.leaveplanner.model.PolicyLeaveRequestAttachment;
import com.skapp.community.leaveplanner.model.PolicyLeaveType;
import com.skapp.community.leaveplanner.payload.LeaveCycleDetailsDto;
import com.skapp.community.leaveplanner.payload.PolicyLeaveBalanceDto;
import com.skapp.community.leaveplanner.payload.PolicyLeaveDateWindowDto;
import com.skapp.community.leaveplanner.payload.PolicyLeaveSpanDto;
import com.skapp.community.leaveplanner.payload.PolicyLeaveUsageDto;
import com.skapp.community.leaveplanner.payload.email.LeaveEmailDynamicFields;
import com.skapp.community.leaveplanner.payload.request.PolicyEmployeesOnLeaveFilterDto;
import com.skapp.community.leaveplanner.payload.request.PolicyLeaveAttachmentDto;
import com.skapp.community.leaveplanner.payload.request.PolicyLeaveAvailabilityRequestDto;
import com.skapp.community.leaveplanner.payload.request.PolicyLeaveRequestDto;
import com.skapp.community.leaveplanner.payload.request.PolicyLeaveRequestFilterDto;
import com.skapp.community.leaveplanner.payload.request.PolicyLeaveRequestUpdateDto;
import com.skapp.community.leaveplanner.payload.request.PolicyPendingLeaveCountFilterDto;
import com.skapp.community.leaveplanner.payload.request.PolicyResourceAvailabilityFilterDto;
import com.skapp.community.leaveplanner.payload.response.EmployeePolicyBalanceResponseDto;
import com.skapp.community.leaveplanner.payload.response.LeaveNotificationNudgeResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyEmployeesOnLeaveResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyLeaveAvailabilityResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyLeaveRequestResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyPendingLeaveCountResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyResourceAvailabilityLeaveRequestResponseDto;
import com.skapp.community.leaveplanner.payload.response.PolicyResourceAvailabilityResponseDto;
import com.skapp.community.leaveplanner.repository.EmployeeLeavePolicyDao;
import com.skapp.community.leaveplanner.repository.PolicyLeaveRequestDao;
import com.skapp.community.leaveplanner.service.LeaveApprovalConfigService;
import com.skapp.community.leaveplanner.service.LeaveCycleService;
import com.skapp.community.leaveplanner.service.LeaveEmailService;
import com.skapp.community.leaveplanner.service.LeaveNotificationService;
import com.skapp.community.leaveplanner.service.LeavePolicyService;
import com.skapp.community.leaveplanner.service.PolicyLeaveService;
import com.skapp.community.leaveplanner.type.EmployeeLeavePolicyStatus;
import com.skapp.community.leaveplanner.type.LeaveDuration;
import com.skapp.community.leaveplanner.type.LeavePolicyStatus;
import com.skapp.community.leaveplanner.type.LeaveRequestSort;
import com.skapp.community.leaveplanner.type.LeaveRequestStatus;
import com.skapp.community.leaveplanner.type.LeaveState;
import com.skapp.community.leaveplanner.type.ManagerType;
import com.skapp.community.leaveplanner.type.PolicyBalanceDisabledReason;
import com.skapp.community.leaveplanner.type.PolicyLeaveValidationFailure;
import com.skapp.community.leaveplanner.type.PolicyType;
import com.skapp.community.leaveplanner.util.LeaveModuleUtil;
import com.skapp.community.leaveplanner.util.PolicyLeaveAccrualUtil;
import com.skapp.community.leaveplanner.util.PolicyLeaveAnalyticsUtil;
import com.skapp.community.leaveplanner.util.PolicyLeaveUsageLookup;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.model.EmployeeManager;
import com.skapp.community.peopleplanner.model.Holiday;
import com.skapp.community.peopleplanner.payload.response.HolidayResponseDto;
import com.skapp.community.peopleplanner.repository.EmployeeManagerDao;
import com.skapp.community.peopleplanner.service.HolidayService;
import com.skapp.community.peopleplanner.util.PeopleUtil;
import com.skapp.community.peopleplanner.type.HolidayDuration;
import com.skapp.community.timeplanner.model.TimeConfig;
import com.skapp.community.timeplanner.repository.TimeConfigDao;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.util.CollectionUtils;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.Duration;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.Year;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolicyLeaveServiceImpl implements PolicyLeaveService {

	private final TimeZoneService timeZoneService;

	private final UserService userService;

	private final LeavePolicyService leavePolicyService;

	private final LeaveCycleService leaveCycleService;

	private final PolicyLeaveRequestDao policyLeaveRequestDao;

	private final EmployeeLeavePolicyDao employeeLeavePolicyDao;

	private final EmployeeManagerDao employeeManagerDao;

	private final HolidayService holidayService;

	private final TimeConfigDao timeConfigDao;

	private final LeaveMapper leaveMapper;

	private final LeaveEmailService leaveEmailService;

	private final LeaveNotificationService leaveNotificationService;

	private final EmailService emailService;

	private final NotificationService notificationService;

	private final NotificationDao notificationDao;

	private final MessageUtil messageUtil;

	private final LeaveApprovalConfigService leaveApprovalConfigService;

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getCurrentUserPolicyBalances(Integer year) {
		log.info("getCurrentUserPolicyBalances: execution started");
		requireLeavePoliciesEnabled();

		User currentUser = userService.getCurrentUser();
		Long employeeId = currentUser.getEmployee().getEmployeeId();
		boolean hasSupervisor = employeeManagerDao.existsByEmployee(currentUser.getEmployee());
		LocalDate today = timeZoneService.currentOrganizationDate();
		MonthDay cycleAnchor = resolveCycleAnchor();
		int resolvedYear = resolveCycleYear(year, today, cycleAnchor);
		LocalDate cycleEndDate = PolicyLeaveAccrualUtil.resolveCycle(resolvedYear, cycleAnchor).getEndDate();

		List<EmployeeLeavePolicy> assignments = employeeLeavePolicyDao
			.findByEmployeeIdAndStatusOrderByPolicyNameAsc(employeeId, EmployeeLeavePolicyStatus.ACTIVE)
			.stream()
			.filter(assignment -> !PolicyLeaveAccrualUtil.isInLawWaitingPeriod(assignment.getPolicy(),
					assignment.getEffectiveFrom(), cycleEndDate))
			.toList();
		Map<Long, PolicyLeaveBalanceDto> balancesByAssignment = calculateBalancesForYear(employeeId, assignments, year);

		List<EmployeePolicyBalanceResponseDto> balances = assignments.stream()
			.map(assignment -> toBalanceCard(assignment, balancesByAssignment.get(assignment.getId()), resolvedYear,
					hasSupervisor, today, cycleAnchor))
			.toList();

		log.info("getCurrentUserPolicyBalances: execution ended");
		return new ResponseEntityDto(false, balances);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto checkPolicyLeaveAvailability(@NonNull PolicyLeaveAvailabilityRequestDto requestDto) {
		log.info("checkPolicyLeaveAvailability: execution started");
		requireLeavePoliciesEnabled();

		User currentUser = userService.getCurrentUser();
		EmployeeLeavePolicy assignment = resolveActiveAssignment(currentUser.getEmployee(), requestDto.getPolicyId());
		PolicyLeaveBalanceDto balance = calculateBalanceForDate(assignment, requestDto.getStartDate());

		PolicyLeaveAvailabilityResponseDto responseDto = new PolicyLeaveAvailabilityResponseDto();
		responseDto.setPolicyId(assignment.getPolicy().getId());
		responseDto.setPolicyName(assignment.getPolicy().getName());
		responseDto.setRemainingBalance(balance.getBalanceInDays());
		responseDto.setIsUnlimited(balance.isUnlimited());
		responseDto.setValidFrom(balance.getUsableFrom());
		responseDto.setValidTo(balance.getCycleEnd());
		responseDto.setRequestedDays(0f);

		PolicyLeaveValidationFailure failure = firstFailure(currentUser.getEmployee(), balance,
				requestDto.getStartDate(), requestDto.getEndDate(), requestDto.getLeaveState(), responseDto);

		responseDto.setIsValid(failure == null);
		responseDto.setFailureReason(failure);
		if (failure == null && !balance.isUnlimited()) {
			responseDto.setBalanceAfterRequest(balance.getBalanceInDays() - responseDto.getRequestedDays());
		}

		log.info("checkPolicyLeaveAvailability: execution ended");
		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto applyPolicyLeaveRequest(@NonNull PolicyLeaveRequestDto policyLeaveRequestDto) {
		log.info("applyPolicyLeaveRequest: execution started");
		requireLeavePoliciesEnabled();

		User currentUser = userService.getCurrentUser();
		Employee employee = currentUser.getEmployee();

		List<EmployeeManager> employeeManagers = employeeManagerDao.findByEmployee(employee);
		if (employeeManagers.isEmpty()) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_NO_MANAGER_FOUND);
		}

		EmployeeLeavePolicy assignment = resolveActiveAssignment(employee, policyLeaveRequestDto.getPolicyId());
		LeavePolicy policy = assignment.getPolicy();
		validatePolicyIsUsable(policy);
		validateAgainstLeaveType(policy.getLeaveType(), policyLeaveRequestDto);

		PolicyLeaveBalanceDto balance = calculateBalanceForDate(assignment, policyLeaveRequestDto.getStartDate());

		float durationDays = validateAndCalculateDuration(employee, balance, policyLeaveRequestDto.getStartDate(),
				policyLeaveRequestDto.getEndDate(), policyLeaveRequestDto.getLeaveState());

		PolicyLeaveRequest leaveRequest = new PolicyLeaveRequest();
		leaveRequest.setEmployee(employee);
		leaveRequest.setPolicy(policy);
		leaveRequest.setStartDate(policyLeaveRequestDto.getStartDate());
		leaveRequest.setEndDate(policyLeaveRequestDto.getEndDate());
		leaveRequest.setLeaveState(policyLeaveRequestDto.getLeaveState());
		leaveRequest.setRequestDesc(policyLeaveRequestDto.getRequestDesc());
		leaveRequest.setDurationDays(durationDays);
		leaveRequest.setStatus(LeaveRequestStatus.PENDING);
		leaveRequest.setIsViewed(Boolean.FALSE);
		leaveRequest.setIsAutoApproved(Boolean.FALSE);
		attachSupportingDocuments(leaveRequest, policyLeaveRequestDto.getAttachments());

		List<EmployeeManager> requestRecipients = employeeManagers;
		if (Boolean.TRUE.equals(policy.getLeaveType().getIsAutoApproval())) {
			autoApprove(leaveRequest, employeeManagers);
		}
		else if (leaveApprovalConfigService.isMultiLevelApprovalEnabled()) {
			requestRecipients = primarySupervisorLinks(employeeManagers);
			if (requestRecipients.isEmpty()) {
				throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_NO_MANAGER_FOUND);
			}
			leaveRequest.setIsMultiLevel(Boolean.TRUE);
			leaveRequest.setRequestAuthorizer(employee.getRequestAuthorizer());
		}

		PolicyLeaveRequest savedLeaveRequest = policyLeaveRequestDao.save(leaveRequest);

		notifyParticipants(currentUser, savedLeaveRequest, requestRecipients);

		PolicyLeaveRequestResponseDto responseDto = leaveMapper
			.policyLeaveRequestToPolicyLeaveRequestResponseDto(savedLeaveRequest);
		responseDto.setIsUnlimited(balance.isUnlimited());
		if (!balance.isUnlimited()) {
			responseDto.setRemainingBalance(balance.getBalanceInDays() - durationDays);
		}

		log.info("applyPolicyLeaveRequest: execution ended");
		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getCurrentUserPolicyLeaveRequests(@NonNull PolicyLeaveRequestFilterDto filterDto) {
		log.info("getCurrentUserPolicyLeaveRequests: execution started");
		requireLeavePoliciesEnabled();
		validatePagination(filterDto.getPage(), filterDto.getSize());

		User currentUser = userService.getCurrentUser();
		MonthDay cycleAnchor = resolveCycleAnchor();
		int resolvedYear = resolveCycleYear(filterDto.getYear(), timeZoneService.currentOrganizationDate(),
				cycleAnchor);
		PolicyLeaveDateWindowDto cycle = PolicyLeaveAccrualUtil.resolveCycle(resolvedYear, cycleAnchor);

		Page<PolicyLeaveRequest> leaveRequests = policyLeaveRequestDao.findMyRequests(
				currentUser.getEmployee().getEmployeeId(), cycle.getStartDate(), cycle.getEndDate(), filterDto,
				resolvePageable(filterDto));

		log.info("getCurrentUserPolicyLeaveRequests: execution ended");
		return new ResponseEntityDto(false, toPageDto(leaveRequests));
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getSupervisedPolicyLeaveRequests(@NonNull PolicyLeaveRequestFilterDto filterDto) {
		log.info("getSupervisedPolicyLeaveRequests: execution started");
		requireLeavePoliciesEnabled();
		validatePagination(filterDto.getPage(), filterDto.getSize());
		validateSearchKeyword(filterDto.getSearchKeyword());

		User currentUser = userService.getCurrentUser();
		Page<PolicyLeaveRequest> leaveRequests = policyLeaveRequestDao
			.findSupervisedRequests(currentUser.getEmployee().getEmployeeId(), filterDto, resolvePageable(filterDto));

		log.info("getSupervisedPolicyLeaveRequests: execution ended");
		return new ResponseEntityDto(false, toPageDto(leaveRequests));
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getSupervisedPendingPolicyLeaveCount(@NonNull PolicyPendingLeaveCountFilterDto filterDto) {
		log.info("getSupervisedPendingPolicyLeaveCount: execution started");
		requireLeavePoliciesEnabled();

		User currentUser = userService.getCurrentUser();
		long pendingCount = policyLeaveRequestDao.countSupervisedPendingRequests(
				currentUser.getEmployee().getEmployeeId(), resolveTeamIds(filterDto.getTeamIds()));

		PolicyPendingLeaveCountResponseDto responseDto = new PolicyPendingLeaveCountResponseDto();
		responseDto.setPendingCount(pendingCount);

		log.info("getSupervisedPendingPolicyLeaveCount: execution ended");
		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getPolicyLeaveRequestById(@NonNull Long id) {
		log.info("getPolicyLeaveRequestById: execution started");
		requireLeavePoliciesEnabled();

		Employee currentEmployee = userService.getCurrentUser().getEmployee();
		PolicyLeaveRequest leaveRequest = policyLeaveRequestDao.findById(id)
			.orElseThrow(
					() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND));

		if (!isOwnRequest(leaveRequest, currentEmployee)
				&& !employeeManagerDao.existsByManagerEmployeeIdAndEmployeeEmployeeId(currentEmployee.getEmployeeId(),
						leaveRequest.getEmployee().getEmployeeId())
				&& !isForwardedToRequestAuthorizer(leaveRequest, currentEmployee)) {
			throw new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND);
		}

		PolicyLeaveRequestResponseDto responseDto = leaveMapper
			.policyLeaveRequestToPolicyLeaveRequestResponseDto(leaveRequest);
		if (isMultiLevel(leaveRequest)) {
			responseDto.setIsCurrentApprover(isCurrentMultiLevelApprover(leaveRequest, currentEmployee));
		}

		log.info("getPolicyLeaveRequestById: execution ended");
		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto updatePolicyLeaveRequest(@NonNull Long id,
			@NonNull PolicyLeaveRequestUpdateDto updateDto) {
		log.info("updatePolicyLeaveRequest: execution started for request: {}", id);
		requireLeavePoliciesEnabled();

		Employee currentEmployee = userService.getCurrentUser().getEmployee();

		PolicyLeaveRequest leaveRequest = policyLeaveRequestDao.findByIdForUpdate(id)
			.orElseThrow(
					() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND));

		LeaveRequestStatus targetStatus = updateDto.getStatus();

		if (isOwnRequest(leaveRequest, currentEmployee)) {
			validateTransition(PolicyLeaveConstant.OWNER_STATUS_TRANSITIONS, leaveRequest.getStatus(), targetStatus,
					LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_STATUS_TRANSITION_EMPLOYEE);
			leaveRequest.setStatus(targetStatus);

			PolicyLeaveRequest cancelledLeaveRequest = policyLeaveRequestDao.save(leaveRequest);
			if (!isMultiLevel(cancelledLeaveRequest)) {
				notifyCancelledLeaveRequest(cancelledLeaveRequest);
			}

			log.info("updatePolicyLeaveRequest: execution ended for request: {}", id);
			return new ResponseEntityDto(false,
					leaveMapper.policyLeaveRequestToPolicyLeaveRequestResponseDto(cancelledLeaveRequest));
		}

		if (isMultiLevel(leaveRequest)) {
			authorizeMultiLevelReviewer(leaveRequest, currentEmployee);
		}
		else {
			authorizeReviewer(leaveRequest, currentEmployee);
		}
		validateTransition(PolicyLeaveConstant.REVIEWER_STATUS_TRANSITIONS, leaveRequest.getStatus(), targetStatus,
				LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_STATUS_TRANSITION_MANAGER);
		validateReviewerComment(updateDto.getReviewerComment());

		if (isMultiLevel(leaveRequest) && targetStatus == LeaveRequestStatus.APPROVED
				&& leaveRequest.getPrimaryReviewer() == null) {
			leaveRequest.setPrimaryReviewer(currentEmployee);
			if (canForwardToRequestAuthorizer(leaveRequest)) {
				PolicyLeaveRequest forwardedLeaveRequest = forwardToRequestAuthorizer(leaveRequest);

				log.info("updatePolicyLeaveRequest: execution ended for request: {}", id);
				return new ResponseEntityDto(false,
						leaveMapper.policyLeaveRequestToPolicyLeaveRequestResponseDto(forwardedLeaveRequest));
			}
			leaveRequest.setRequestAuthorizer(null);
		}

		if (StringUtils.isNotBlank(updateDto.getReviewerComment())) {
			leaveRequest.setReviewerComment(updateDto.getReviewerComment().trim());
		}
		leaveRequest.setStatus(targetStatus);
		leaveRequest.setReviewer(currentEmployee);
		leaveRequest.setReviewedDate(Instant.now());

		PolicyLeaveRequest reviewedLeaveRequest = policyLeaveRequestDao.save(leaveRequest);
		notifyReviewedLeaveRequest(reviewedLeaveRequest);

		log.info("updatePolicyLeaveRequest: execution ended for request: {}", id);
		return new ResponseEntityDto(false,
				leaveMapper.policyLeaveRequestToPolicyLeaveRequestResponseDto(reviewedLeaveRequest));
	}

	@Override
	@Transactional
	public ResponseEntityDto nudgePolicyLeaveRequestManagers(@NonNull Long id) {
		log.info("nudgePolicyLeaveRequestManagers: execution started");
		requireLeavePoliciesEnabled();

		Employee currentEmployee = userService.getCurrentUser().getEmployee();
		PolicyLeaveRequest leaveRequest = policyLeaveRequestDao.findById(id)
			.orElseThrow(
					() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND));

		if (!isOwnRequest(leaveRequest, currentEmployee)) {
			throw new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND);
		}

		if (leaveRequest.getStatus() != LeaveRequestStatus.PENDING) {
			throw new ModuleException(
					LeaveMessageConstant.LEAVE_ERROR_UNABLE_TO_NUDGE_PRE_APPROVED_DENIED_LEAVE_REQUEST);
		}

		Notification lastNudge = findLastNudge(id);
		if (lastNudge != null && !isNudgeAllowed(lastNudge.getCreatedDate())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_NUDGE_TOO_SOON);
		}

		notifyNudgedLeaveRequest(leaveRequest);

		log.info("nudgePolicyLeaveRequestManagers: execution ended");
		return new ResponseEntityDto(messageUtil.getMessage(LeaveMessageConstant.LEAVE_SUCCESS_NUDGE_MANAGER), false);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getPolicyLeaveRequestNudgeStatus(@NonNull Long id) {
		log.info("getPolicyLeaveRequestNudgeStatus: execution started");
		requireLeavePoliciesEnabled();

		Employee currentEmployee = userService.getCurrentUser().getEmployee();
		PolicyLeaveRequest leaveRequest = policyLeaveRequestDao.findById(id)
			.orElseThrow(
					() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND));

		if (!isOwnRequest(leaveRequest, currentEmployee)) {
			throw new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND);
		}

		Notification lastNudge = findLastNudge(id);

		LeaveNotificationNudgeResponseDto nudgeStatus = new LeaveNotificationNudgeResponseDto();
		if (lastNudge == null) {
			nudgeStatus.setIsNudge(true);
		}
		else {
			nudgeStatus.setIsNudge(isNudgeAllowed(lastNudge.getCreatedDate()));
			nudgeStatus.setLastNudgedDateTime(lastNudge.getCreatedDate());
		}

		log.info("getPolicyLeaveRequestNudgeStatus: execution ended");
		return new ResponseEntityDto(false, nudgeStatus);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getEmployeesOnLeaveToday(@NonNull PolicyEmployeesOnLeaveFilterDto filterDto) {
		log.info("getEmployeesOnLeaveToday: execution started");
		requireLeavePoliciesEnabled();

		LocalDate today = timeZoneService.currentOrganizationDate();
		PolicyEmployeesOnLeaveResponseDto responseDto = new PolicyEmployeesOnLeaveResponseDto();
		responseDto.setDate(today);

		User currentUser = userService.getCurrentUser();
		List<HolidayResponseDto> holidays = leaveMapper.holidaysToHolidayResponseDtoList(
				holidayService.getActiveHolidaysForEmployeeBetween(currentUser.getEmployee(), today, today));
		if (!holidays.isEmpty() || !resolveWorkingDays().contains(today.getDayOfWeek())) {
			responseDto.setIsNonWorkingDay(true);
			responseDto.setHolidays(holidays);
			return new ResponseEntityDto(false, responseDto);
		}

		Long supervisorEmployeeId = LeaveModuleUtil.isUserSuperAdminOrLeaveAdmin(currentUser) ? null
				: currentUser.getEmployee().getEmployeeId();
		List<Long> teamIds = resolveTeamIds(filterDto.getTeamIds());

		long onLeaveCount = policyLeaveRequestDao.countEmployeesOnApprovedLeaveOnDate(today, teamIds,
				supervisorEmployeeId);
		long employeeCount = policyLeaveRequestDao.countEmployeesInScope(teamIds, supervisorEmployeeId);

		responseDto.setIsNonWorkingDay(false);
		responseDto.setOnLeaveCount(onLeaveCount);
		responseDto.setOnlineCount(employeeCount - onLeaveCount);

		log.info("getEmployeesOnLeaveToday: execution ended");
		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getResourceAvailability(@NonNull PolicyResourceAvailabilityFilterDto filterDto) {
		log.info("getResourceAvailability: execution started");
		requireLeavePoliciesEnabled();

		LocalDate startDate = filterDto.getStartDate();
		LocalDate endDate = filterDto.getEndDate();
		validateResourceAvailabilityRange(startDate, endDate);

		User currentUser = userService.getCurrentUser();
		Long viewerEmployeeId = LeaveModuleUtil.isUserSuperAdminOrLeaveAdmin(currentUser) ? null
				: currentUser.getEmployee().getEmployeeId();
		List<Long> teamIds = resolveTeamIds(filterDto.getTeamIds());

		List<PolicyResourceAvailabilityLeaveRequestResponseDto> leaveRequests = policyLeaveRequestDao
			.findApprovedRequestsInRange(startDate, endDate, teamIds, viewerEmployeeId)
			.stream()
			.map(leaveMapper::policyLeaveRequestToPolicyResourceAvailabilityLeaveRequestResponseDto)
			.toList();
		long employeeCount = policyLeaveRequestDao.countEmployeesInScope(teamIds, viewerEmployeeId, true);
		Map<LocalDate, List<Holiday>> holidaysByDate = holidayService
			.getActiveHolidaysForEmployeeBetween(currentUser.getEmployee(), startDate, endDate)
			.stream()
			.collect(Collectors.groupingBy(Holiday::getDate));
		Set<DayOfWeek> workingDays = resolveWorkingDays();

		List<PolicyResourceAvailabilityResponseDto> days = startDate.datesUntil(endDate.plusDays(1))
			.map(date -> toResourceAvailabilityDay(date, leaveRequests, employeeCount,
					holidaysByDate.getOrDefault(date, List.of()), workingDays))
			.toList();

		log.info("getResourceAvailability: execution ended");
		return new ResponseEntityDto(false, days);
	}

	@Override
	@Transactional(readOnly = true)
	public Map<Long, PolicyLeaveBalanceDto> calculateBalancesForYear(Long employeeId,
			List<EmployeeLeavePolicy> assignments, Integer year) {
		log.info("calculateBalancesForYear: execution started");

		LocalDate today = timeZoneService.currentOrganizationDate();
		MonthDay cycleAnchor = resolveCycleAnchor();
		PolicyLeaveDateWindowDto cycle = PolicyLeaveAccrualUtil.resolveCycle(resolveCycleYear(year, today, cycleAnchor),
				cycleAnchor);
		LocalDate asOf = clampToCycle(today, cycle);
		LocalDate accrualAsOf = today.isAfter(cycle.getEndDate()) ? cycle.getEndDate().plusDays(1) : asOf;

		Map<Long, PolicyLeaveUsageLookup> usageLookups = buildUsageLookups(employeeId, assignments, cycle);

		Map<Long, PolicyLeaveBalanceDto> balancesByAssignment = new LinkedHashMap<>();
		assignments.forEach(assignment -> balancesByAssignment.put(assignment.getId(), calculateBalance(assignment,
				cycle, cycleAnchor, asOf, accrualAsOf, () -> usageLookups.get(assignment.getId()))));

		log.info("calculateBalancesForYear: execution ended");
		return balancesByAssignment;
	}

	private Notification findLastNudge(Long id) {
		return notificationDao.findFirstByResourceIdAndNotificationTypeOrderByCreatedDateDesc(String.valueOf(id),
				NotificationType.LEAVE_REQUEST_NUDGE);
	}

	private boolean isNudgeAllowed(Instant lastNudgedDateTime) {
		Duration sinceLastNudge = Duration.between(lastNudgedDateTime, Instant.now());
		return sinceLastNudge.toHours() >= LeaveModuleConstant.HOURS_PER_DAY;
	}

	private Pageable resolvePageable(PolicyLeaveRequestFilterDto filterDto) {
		LeaveRequestSort sortKey = filterDto.getSortKey() == null ? LeaveRequestSort.CREATED_DATE
				: filterDto.getSortKey();
		Sort.Direction sortOrder = filterDto.getSortOrder() == null ? Sort.Direction.DESC : filterDto.getSortOrder();
		Sort sort = Sort.by(sortOrder, sortKey.toString());

		return filterDto.getSize() < 0 ? Pageable.unpaged(sort)
				: PageRequest.of(filterDto.getPage(), filterDto.getSize(), sort);
	}

	private PageDto toPageDto(Page<PolicyLeaveRequest> leaveRequests) {
		PageDto pageDto = new PageDto();
		pageDto.setCurrentPage(leaveRequests.getNumber());
		pageDto.setTotalPages(leaveRequests.getTotalPages());
		pageDto.setTotalItems(leaveRequests.getTotalElements());
		pageDto.setItems(
				leaveMapper.policyLeaveRequestListToPolicyLeaveRequestResponseDtoList(leaveRequests.getContent()));
		return pageDto;
	}

	private void validateResourceAvailabilityRange(LocalDate startDate, LocalDate endDate) {
		if (startDate == null || endDate == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_REQUEST_DATE_RANGE_REQUIRED);
		}
		if (endDate.isBefore(startDate)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_DATE_RANGE);
		}
	}

	private PolicyResourceAvailabilityResponseDto toResourceAvailabilityDay(LocalDate date,
			List<PolicyResourceAvailabilityLeaveRequestResponseDto> leaveRequests, long employeeCount,
			List<Holiday> holidays, Set<DayOfWeek> workingDays) {
		List<PolicyResourceAvailabilityLeaveRequestResponseDto> leaveRequestsOnDate = leaveRequests.stream()
			.filter(leaveRequest -> !leaveRequest.getStartDate().isAfter(date)
					&& !leaveRequest.getEndDate().isBefore(date))
			.toList();
		long leaveCount = leaveRequestsOnDate.stream()
			.map(leaveRequest -> leaveRequest.getEmployee().getEmployeeId())
			.distinct()
			.count();
		List<HolidayResponseDto> holidaysOnDate = leaveMapper.holidaysToHolidayResponseDtoList(holidays);

		PolicyResourceAvailabilityResponseDto responseDto = new PolicyResourceAvailabilityResponseDto();
		responseDto.setDate(date);
		responseDto.setDayOfWeek(date.getDayOfWeek());
		responseDto.setIsNonWorkingDay(!holidaysOnDate.isEmpty() || !workingDays.contains(date.getDayOfWeek()));
		responseDto.setHolidays(holidaysOnDate);
		responseDto.setLeaveCount(leaveCount);
		responseDto.setAvailableCount(Math.max(0, employeeCount - leaveCount));
		responseDto.setLeaveRequests(leaveRequestsOnDate);
		return responseDto;
	}

	private Set<DayOfWeek> resolveWorkingDays() {
		return timeConfigDao.findAll().stream().map(TimeConfig::getDay).collect(Collectors.toSet());
	}

	private List<Long> resolveTeamIds(List<Long> teamIds) {
		if (CollectionUtils.isEmpty(teamIds) || teamIds.contains(PolicyLeaveConstant.ALL_TEAMS_ID)) {
			return List.of();
		}
		return teamIds;
	}

	private boolean isOwnRequest(PolicyLeaveRequest leaveRequest, Employee currentEmployee) {
		return leaveRequest.getEmployee().getEmployeeId().equals(currentEmployee.getEmployeeId());
	}

	private void authorizeReviewer(PolicyLeaveRequest leaveRequest, Employee currentEmployee) {
		List<EmployeeManager> links = employeeManagerDao.findByEmployee(leaveRequest.getEmployee())
			.stream()
			.filter(employeeManager -> employeeManager.getManager()
				.getEmployeeId()
				.equals(currentEmployee.getEmployeeId()))
			.toList();

		if (links.isEmpty()) {
			throw new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND);
		}

		boolean hasActionableLink = links.stream()
			.anyMatch(employeeManager -> employeeManager.getManagerType() != ManagerType.INFORMANT);
		if (!hasActionableLink) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INFORMANT_CANNOT_REVIEW);
		}
	}

	private boolean isMultiLevel(PolicyLeaveRequest leaveRequest) {
		return Boolean.TRUE.equals(leaveRequest.getIsMultiLevel());
	}

	private boolean isSameEmployee(Employee employee, Employee other) {
		return employee != null && other != null && employee.getEmployeeId().equals(other.getEmployeeId());
	}

	private boolean isForwardedToRequestAuthorizer(PolicyLeaveRequest leaveRequest, Employee currentEmployee) {
		return isMultiLevel(leaveRequest) && leaveRequest.getPrimaryReviewer() != null
				&& isSameEmployee(leaveRequest.getRequestAuthorizer(), currentEmployee);
	}

	private List<EmployeeManager> primarySupervisorLinks(List<EmployeeManager> employeeManagers) {
		return employeeManagers.stream()
			.filter(employeeManager -> employeeManager.getManagerType() == ManagerType.PRIMARY)
			.toList();
	}

	private boolean canForwardToRequestAuthorizer(PolicyLeaveRequest leaveRequest) {
		return leaveRequest.getRequestAuthorizer() != null && hasLeaveApproverRole(leaveRequest.getRequestAuthorizer());
	}

	private PolicyLeaveRequest forwardToRequestAuthorizer(PolicyLeaveRequest leaveRequest) {
		PolicyLeaveRequest forwardedLeaveRequest = policyLeaveRequestDao.save(leaveRequest);
		notifyRequestAuthorizer(forwardedLeaveRequest);

		return forwardedLeaveRequest;
	}

	private boolean hasLeaveApproverRole(Employee employee) {
		Role leaveRole = employee.getEmployeeRole() != null ? employee.getEmployeeRole().getLeaveRole() : null;
		return leaveRole == Role.LEAVE_ADMIN || leaveRole == Role.LEAVE_MANAGER;
	}

	private void authorizeMultiLevelReviewer(PolicyLeaveRequest leaveRequest, Employee currentEmployee) {
		if (!employeeManagerDao.existsByManagerEmployeeIdAndEmployeeEmployeeId(currentEmployee.getEmployeeId(),
				leaveRequest.getEmployee().getEmployeeId())
				&& !isSameEmployee(leaveRequest.getRequestAuthorizer(), currentEmployee)) {
			throw new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_NOT_FOUND);
		}

		if (!isCurrentMultiLevelApprover(leaveRequest, currentEmployee)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_NOT_CURRENT_APPROVER);
		}
	}

	private boolean isCurrentMultiLevelApprover(PolicyLeaveRequest leaveRequest, Employee currentEmployee) {
		boolean isPrimarySupervisor = employeeManagerDao.existsByManagerAndEmployeeAndManagerTypeIn(currentEmployee,
				leaveRequest.getEmployee(), Set.of(ManagerType.PRIMARY));
		boolean isRequestAuthorizer = isSameEmployee(leaveRequest.getRequestAuthorizer(), currentEmployee)
				&& hasLeaveApproverRole(currentEmployee);

		if (leaveRequest.getStatus() != LeaveRequestStatus.PENDING) {
			return isPrimarySupervisor || isRequestAuthorizer;
		}
		if (leaveRequest.getPrimaryReviewer() == null) {
			return isPrimarySupervisor;
		}
		return isRequestAuthorizer;
	}

	private void validateTransition(Map<LeaveRequestStatus, Set<LeaveRequestStatus>> allowedTransitions,
			LeaveRequestStatus currentStatus, LeaveRequestStatus targetStatus, LeaveMessageConstant messageConstant) {
		if (currentStatus == targetStatus) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_ALREADY_IN_STATUS);
		}
		if (!allowedTransitions.getOrDefault(currentStatus, Set.of()).contains(targetStatus)) {
			throw new ModuleException(messageConstant);
		}
	}

	private void validatePagination(int page, int size) {
		if (page < 0) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_PAGE);
		}

		if (size == 0) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_PAGE_SIZE);
		}
	}

	private void validateSearchKeyword(String searchKeyword) {
		if (searchKeyword != null && searchKeyword.length() > PolicyLeaveConstant.MAX_SEARCH_KEYWORD_LENGTH) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_SEARCH_KEYWORD_MAX_LENGTH);
		}
	}

	private void validateReviewerComment(String reviewerComment) {
		if (reviewerComment != null
				&& reviewerComment.trim().length() > PolicyLeaveConstant.MAX_REVIEWER_COMMENT_LENGTH) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REVIEWER_COMMENT_MAX_LENGTH);
		}
	}

	private EmployeePolicyBalanceResponseDto toBalanceCard(EmployeeLeavePolicy assignment,
			PolicyLeaveBalanceDto balance, int year, boolean hasSupervisor, LocalDate today, MonthDay cycleAnchor) {
		LeavePolicy policy = assignment.getPolicy();

		EmployeePolicyBalanceResponseDto card = new EmployeePolicyBalanceResponseDto();
		card.setAssignmentId(assignment.getId());
		card.setPolicyId(policy.getId());
		card.setPolicyName(policy.getName());
		card.setPolicyType(policy.getPolicyType());
		card.setLeaveType(leaveMapper.policyLeaveTypeToPolicyLeaveTypeDetailResponseDto(policy.getLeaveType()));
		card.setYear(year);
		card.setEffectiveFrom(balance.getEffectiveFrom());
		card.setValidFrom(balance.getUsableFrom());
		card.setValidTo(isNotYetEffective(balance)
				? PolicyLeaveAccrualUtil.resolveCycleContaining(balance.getEffectiveFrom(), cycleAnchor).getEndDate()
				: balance.getCycleEnd());
		card.setAccruedDays(balance.getAccruedDays());
		card.setTotalDaysAllocated(balance.getTotalDaysAllocated());
		card.setTotalDaysUsed(balance.getTotalDaysUsed());
		card.setBalanceInDays(balance.getBalanceInDays());
		card.setIsUnlimited(balance.isUnlimited());
		card.setIsBalanceAvailable(balance.isDerived());

		PolicyBalanceDisabledReason disabledReason = resolveDisabledReason(balance, hasSupervisor, today);
		card.setDisabledReason(disabledReason);
		card.setIsDisabled(disabledReason != null);
		return card;
	}

	private PolicyBalanceDisabledReason resolveDisabledReason(PolicyLeaveBalanceDto balance, boolean hasSupervisor,
			LocalDate today) {
		if (balance.getPolicy().getStatus() != LeavePolicyStatus.ACTIVE) {
			return PolicyBalanceDisabledReason.POLICY_INACTIVE;
		}
		if (balance.getCycleEnd().isBefore(today)) {
			return PolicyBalanceDisabledReason.ALLOCATION_PERIOD_EXPIRED;
		}
		if (isNotYetEffective(balance)) {
			return PolicyBalanceDisabledReason.NOT_YET_EFFECTIVE;
		}
		if (!hasBalance(balance)) {
			return PolicyBalanceDisabledReason.FULLY_UTILIZED;
		}
		if (!hasSupervisor) {
			return PolicyBalanceDisabledReason.NO_SUPERVISOR_ASSIGNED;
		}
		return null;
	}

	private PolicyLeaveValidationFailure firstFailure(Employee employee, PolicyLeaveBalanceDto balance,
			LocalDate startDate, LocalDate endDate, LeaveState leaveState,
			PolicyLeaveAvailabilityResponseDto responseDto) {
		if (endDate.isBefore(startDate)) {
			return PolicyLeaveValidationFailure.INVALID_DATE_RANGE;
		}
		if (startDate.isBefore(balance.getUsableFrom()) || endDate.isAfter(balance.getCycleEnd())) {
			return PolicyLeaveValidationFailure.OUTSIDE_POLICY_PERIOD;
		}

		List<Holiday> holidays = holidayService.getActiveHolidaysForEmployee(employee);
		if (conflictsWithHoliday(startDate, endDate, leaveState, holidays)) {
			return PolicyLeaveValidationFailure.NO_WORKING_DAYS;
		}

		float requestedDays = calculateRequestedDays(startDate, endDate, leaveState, holidays);
		responseDto.setRequestedDays(requestedDays);
		if (requestedDays <= 0f) {
			return PolicyLeaveValidationFailure.NO_WORKING_DAYS;
		}
		if (hasOverlappingRequest(employee, startDate, endDate, leaveState)) {
			return PolicyLeaveValidationFailure.OVERLAPPING_REQUEST;
		}
		if (!canAccommodate(balance, requestedDays)) {
			return PolicyLeaveValidationFailure.INSUFFICIENT_BALANCE;
		}
		return null;
	}

	private boolean isNotYetEffective(PolicyLeaveBalanceDto balance) {
		return balance.getEffectiveFrom().isAfter(balance.getCycleEnd());
	}

	private boolean hasBalance(PolicyLeaveBalanceDto balance) {
		return balance.isUnlimited() || balance.getBalanceInDays() > 0f;
	}

	private boolean canAccommodate(PolicyLeaveBalanceDto balance, float requestedDays) {
		return balance.isUnlimited() || requestedDays <= balance.getBalanceInDays();
	}

	private float validateAndCalculateDuration(Employee employee, PolicyLeaveBalanceDto balance, LocalDate startDate,
			LocalDate endDate, LeaveState leaveState) {
		if (endDate.isBefore(startDate)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_DATE_RANGE);
		}
		if (startDate.isBefore(balance.getUsableFrom()) || endDate.isAfter(balance.getCycleEnd())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_OUTSIDE_POLICY_PERIOD);
		}

		List<Holiday> holidays = holidayService.getActiveHolidaysForEmployee(employee);
		if (conflictsWithHoliday(startDate, endDate, leaveState, holidays)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_NOT_APPLICABLE);
		}

		float requestedDays = calculateRequestedDays(startDate, endDate, leaveState, holidays);
		if (requestedDays <= 0f) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_NOT_APPLICABLE);
		}
		if (hasOverlappingRequest(employee, startDate, endDate, leaveState)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_REQUEST_OVERLAP);
		}
		if (!canAccommodate(balance, requestedDays)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INSUFFICIENT_BALANCE,
					new Object[] { balance.getBalanceInDays(), balance.getPolicy().getName() });
		}
		return requestedDays;
	}

	private void validatePolicyIsUsable(LeavePolicy policy) {
		if (policy.getStatus() != LeavePolicyStatus.ACTIVE) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_POLICY_INACTIVE);
		}
		if (!Boolean.TRUE.equals(policy.getLeaveType().getIsActive())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_TYPE_INACTIVE);
		}
	}

	private void validateAgainstLeaveType(PolicyLeaveType leaveType, PolicyLeaveRequestDto requestDto) {
		if (Boolean.TRUE.equals(leaveType.getIsCommentMust()) && StringUtils.isBlank(requestDto.getRequestDesc())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_MUST_INCLUDE_COMMENT);
		}
		if (Boolean.TRUE.equals(leaveType.getIsAttachmentMust())
				&& (requestDto.getAttachments() == null || requestDto.getAttachments().isEmpty())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_MUST_INCLUDE_ATTACHMENT);
		}
		if (requestDto.getAttachments() != null && !requestDto.getAttachments().isEmpty()) {
			if (!Boolean.TRUE.equals(leaveType.getIsAttachment())) {
				throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_ATTACHMENTS_NOT_ALLOWED);
			}
			if (requestDto.getAttachments().size() > PolicyLeaveConstant.MAX_ATTACHMENTS) {
				throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_TOO_MANY_ATTACHMENTS);
			}
			validateAttachmentUrls(requestDto.getAttachments());
		}
		if (leaveType.getMinDuration() == LeaveDuration.FULL_DAY
				&& LeaveModuleUtil.isHalfDay(requestDto.getLeaveState())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_CANNOT_APPLY_HALFDAY);
		}
		if (leaveType.getMinDuration() == LeaveDuration.HALF_DAY && requestDto.getLeaveState() == LeaveState.FULLDAY) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_CANNOT_APPLY_FULLDAY);
		}
		if (LeaveModuleUtil.isHalfDay(requestDto.getLeaveState())
				&& !requestDto.getStartDate().equals(requestDto.getEndDate())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_HALFDAY_SINGLE_DATE_ONLY);
		}
		if (requestDto.getRequestDesc() != null
				&& requestDto.getRequestDesc().length() > PolicyLeaveConstant.MAX_REQUEST_DESCRIPTION_LENGTH) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_DESCRIPTION_MAX_LENGTH);
		}
	}

	private void validateAttachmentUrls(List<PolicyLeaveAttachmentDto> attachmentDtos) {
		boolean hasOversizedUrl = attachmentDtos.stream()
			.filter(dto -> dto != null && dto.getFileUrl() != null)
			.anyMatch(dto -> dto.getFileUrl().length() > PolicyLeaveConstant.MAX_ATTACHMENT_URL_LENGTH);
		if (hasOversizedUrl) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_ATTACHMENT_URL_MAX_LENGTH);
		}
	}

	private boolean hasOverlappingRequest(Employee employee, LocalDate startDate, LocalDate endDate,
			LeaveState leaveState) {
		List<PolicyLeaveRequest> overlapping = policyLeaveRequestDao.findOverlappingRequests(employee.getEmployeeId(),
				PolicyLeaveConstant.BALANCE_HOLDING_STATUSES, startDate, endDate);
		if (overlapping.isEmpty()) {
			return false;
		}
		if (!LeaveModuleUtil.isHalfDay(leaveState)) {
			return true;
		}
		return overlapping.stream()
			.anyMatch(existing -> !LeaveModuleUtil.isHalfDay(existing.getLeaveState())
					|| existing.getLeaveState() == leaveState);
	}

	private float calculateRequestedDays(LocalDate startDate, LocalDate endDate, LeaveState leaveState,
			List<Holiday> holidays) {
		List<TimeConfig> timeConfigs = timeConfigDao.findAll();
		float workingDays = LeaveModuleUtil.getWorkingDaysBetweenTwoDates(startDate, endDate, timeConfigs, holidays);
		if (workingDays == 1f && LeaveModuleUtil.isHalfDay(leaveState)) {
			return LeaveModuleConstant.HALF_DAY;
		}
		return workingDays;
	}

	private boolean conflictsWithHoliday(LocalDate startDate, LocalDate endDate, LeaveState leaveState,
			List<Holiday> holidays) {
		boolean isSingleDay = startDate.equals(endDate);
		HolidayDuration holidayDuration = isSingleDay
				? LeaveModuleUtil.getHolidayAvailabilityOnGivenDate(startDate, holidays)
				: LeaveModuleUtil.getHolidayAvailabilityOnGivenDateRange(startDate, endDate, holidays);

		if (holidayDuration == null || holidayDuration == HolidayDuration.FULL_DAY) {
			return false;
		}

		if (!isSingleDay) {
			return false;
		}
		if (leaveState == LeaveState.FULLDAY) {
			return true;
		}
		return LeaveModuleUtil.isSameHalf(holidayDuration, leaveState);
	}

	private void requireLeavePoliciesEnabled() {
		if (!leavePolicyService.isLeavePoliciesEnabled()) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_NOT_ENABLED);
		}
	}

	private EmployeeLeavePolicy resolveActiveAssignment(Employee employee, Long policyId) {
		return employeeLeavePolicyDao
			.findByEmployeeIdAndPolicyIdAndStatus(employee.getEmployeeId(), policyId, EmployeeLeavePolicyStatus.ACTIVE)
			.orElseThrow(() -> new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_POLICY_NOT_ASSIGNED));
	}

	@Override
	public PolicyLeaveDateWindowDto getAllowedEffectiveDateWindow() {
		log.info("getAllowedEffectiveDateWindow: execution started");

		MonthDay cycleAnchor = resolveCycleAnchor();
		PolicyLeaveDateWindowDto currentCycle = PolicyLeaveAccrualUtil
			.resolveCycleContaining(timeZoneService.currentOrganizationDate(), cycleAnchor);
		PolicyLeaveDateWindowDto nextCycle = PolicyLeaveAccrualUtil
			.resolveCycleContaining(currentCycle.getEndDate().plusDays(1), cycleAnchor);

		log.info("getAllowedEffectiveDateWindow: execution ended");
		return new PolicyLeaveDateWindowDto(currentCycle.getStartDate(), nextCycle.getEndDate());
	}

	private PolicyLeaveBalanceDto calculateBalanceForDate(EmployeeLeavePolicy assignment, LocalDate date) {
		MonthDay cycleAnchor = resolveCycleAnchor();
		LocalDate today = timeZoneService.currentOrganizationDate();
		PolicyLeaveDateWindowDto cycle = PolicyLeaveAccrualUtil.resolveCycleContaining(today, cycleAnchor);
		return calculateBalance(assignment, cycle, cycleAnchor, date, today);
	}

	private MonthDay resolveCycleAnchor() {
		LeaveCycleDetailsDto leaveCycle = leaveCycleService.getLeaveCycleConfigs();
		return MonthDay.of(leaveCycle.getStartMonth(), leaveCycle.getStartDate());
	}

	private LocalDate clampToCycle(LocalDate date, PolicyLeaveDateWindowDto cycle) {
		if (date.isBefore(cycle.getStartDate())) {
			return cycle.getStartDate();
		}
		return date.isAfter(cycle.getEndDate()) ? cycle.getEndDate() : date;
	}

	private PolicyLeaveBalanceDto calculateBalance(EmployeeLeavePolicy assignment, PolicyLeaveDateWindowDto cycle,
			MonthDay cycleAnchor, LocalDate carryoverAsOf, LocalDate accrualAsOf) {
		return calculateBalance(assignment, cycle, cycleAnchor, carryoverAsOf, accrualAsOf,
				() -> buildUsageLookup(assignment, cycle));
	}

	private PolicyLeaveBalanceDto calculateBalance(EmployeeLeavePolicy assignment, PolicyLeaveDateWindowDto cycle,
			MonthDay cycleAnchor, LocalDate carryoverAsOf, LocalDate accrualAsOf,
			Supplier<PolicyLeaveUsageLookup> usageLookupSupplier) {
		LeavePolicy policy = assignment.getPolicy();
		LocalDate effectiveFrom = assignment.getEffectiveFrom();

		if (policy.getPolicyType() == PolicyType.FLEXIBLE) {
			return unlimitedBalance(policy, effectiveFrom, cycle,
					usageLookupSupplier.get().usedBetween(cycle.getStartDate(), cycle.getEndDate()));
		}

		if (cycle.getEndDate().isBefore(effectiveFrom)) {
			return emptyBalance(policy, effectiveFrom, cycle);
		}

		PolicyLeaveUsageLookup usageLookup = usageLookupSupplier.get();
		float accruedDays = accruedInCycle(assignment, cycle, accrualAsOf);
		float accrualAllocation = PolicyLeaveAccrualUtil.applyAccrualCap(policy, accruedDays);
		float carriedOverDays = PolicyLeaveAccrualUtil.carriedOverInto(policy, effectiveFrom, cycle, cycleAnchor,
				usageLookup);
		float usableCarryoverDays = PolicyLeaveAccrualUtil.usableCarryoverDays(policy, cycle, carriedOverDays,
				carryoverAsOf, usageLookup);
		float totalDaysAllocated = accrualAllocation + usableCarryoverDays;
		float totalDaysUsed = usageLookup.usedBetween(cycle.getStartDate(), cycle.getEndDate());

		PolicyLeaveBalanceDto balance = new PolicyLeaveBalanceDto();
		balance.setPolicy(policy);
		balance.setEffectiveFrom(effectiveFrom);
		balance.setCycleStart(cycle.getStartDate());
		balance.setCycleEnd(cycle.getEndDate());
		balance.setUsableFrom(resolveUsableFrom(effectiveFrom, cycle));
		balance.setAccruedDays(accruedDays);
		balance.setCarriedOverDays(usableCarryoverDays);
		balance.setTotalDaysAllocated(totalDaysAllocated);
		balance.setTotalDaysUsed(totalDaysUsed);
		balance.setBalanceInDays(totalDaysAllocated - totalDaysUsed);
		balance.setUnlimited(false);
		balance.setDerived(true);
		return balance;
	}

	private float accruedInCycle(EmployeeLeavePolicy assignment, PolicyLeaveDateWindowDto cycle, LocalDate asOf) {
		LeavePolicy policy = assignment.getPolicy();
		return PolicyLeaveAccrualUtil.roundToHalfDay(
				PolicyLeaveAccrualUtil.accruedWithinCycle(policy, assignment.getEffectiveFrom(), cycle, asOf));
	}

	private Map<Long, PolicyLeaveUsageLookup> buildUsageLookups(Long employeeId, List<EmployeeLeavePolicy> assignments,
			PolicyLeaveDateWindowDto cycle) {
		if (assignments.isEmpty()) {
			return Map.of();
		}

		LocalDate windowStart = cycle.getStartDate();
		for (EmployeeLeavePolicy assignment : assignments) {
			if (assignment.getEffectiveFrom().isBefore(windowStart)) {
				windowStart = assignment.getEffectiveFrom();
			}
		}

		Map<Long, List<PolicyLeaveUsageDto>> usagesByPolicyId = policyLeaveRequestDao
			.findCommittedUsageForPoliciesInWindow(employeeId,
					assignments.stream().map(assignment -> assignment.getPolicy().getId()).toList(),
					PolicyLeaveConstant.BALANCE_HOLDING_STATUSES, windowStart, cycle.getEndDate());

		Map<Long, PolicyLeaveUsageLookup> usageLookups = new HashMap<>();
		assignments.forEach(assignment -> usageLookups.put(assignment.getId(),
				toUsageLookup(assignment, usagesByPolicyId.getOrDefault(assignment.getPolicy().getId(), List.of()))));
		return usageLookups;
	}

	private PolicyLeaveUsageLookup buildUsageLookup(EmployeeLeavePolicy assignment, PolicyLeaveDateWindowDto cycle) {
		List<PolicyLeaveUsageDto> usages = policyLeaveRequestDao.findCommittedUsageForPolicyInWindow(
				assignment.getEmployee().getEmployeeId(), assignment.getPolicy().getId(),
				PolicyLeaveConstant.BALANCE_HOLDING_STATUSES, assignment.getEffectiveFrom(), cycle.getEndDate());
		return toUsageLookup(assignment, usages);
	}

	private PolicyLeaveUsageLookup toUsageLookup(EmployeeLeavePolicy assignment, List<PolicyLeaveUsageDto> usages) {
		List<PolicyLeaveUsageDto> countedUsages = usages.stream()
			.filter(usage -> !usage.getEndDate().isBefore(assignment.getEffectiveFrom()))
			.map(usage -> clipToEffectiveDate(assignment, usage))
			.toList();
		return (from, to) -> sumUsage(countedUsages, from, to);
	}

	private PolicyLeaveUsageDto clipToEffectiveDate(EmployeeLeavePolicy assignment, PolicyLeaveUsageDto usage) {
		LocalDate effectiveFrom = assignment.getEffectiveFrom();
		if (!usage.getStartDate().isBefore(effectiveFrom)) {
			return usage;
		}

		PolicyLeaveSpanDto span = new PolicyLeaveSpanDto();
		span.setStartDate(usage.getStartDate());
		span.setEndDate(usage.getEndDate());
		span.setDurationDays(usage.getDurationDays());
		PolicyLeaveDateWindowDto window = new PolicyLeaveDateWindowDto(effectiveFrom, usage.getEndDate());

		double durationDays = PolicyLeaveAnalyticsUtil.durationWithinWindow(span, window, timeConfigDao.findAll(),
				holidayService.getActiveHolidaysForEmployee(assignment.getEmployee()));
		return new PolicyLeaveUsageDto(effectiveFrom, usage.getEndDate(),
				PolicyLeaveAccrualUtil.roundToHalfDay((float) durationDays));
	}

	private float sumUsage(List<PolicyLeaveUsageDto> usages, LocalDate from, LocalDate to) {
		float totalDaysUsed = 0f;
		for (PolicyLeaveUsageDto usage : usages) {
			if (usage.getDurationDays() != null && !usage.getStartDate().isBefore(from)
					&& !usage.getStartDate().isAfter(to)) {
				totalDaysUsed += usage.getDurationDays();
			}
		}
		return totalDaysUsed;
	}

	private PolicyLeaveBalanceDto emptyBalance(LeavePolicy policy, LocalDate effectiveFrom,
			PolicyLeaveDateWindowDto cycle) {
		PolicyLeaveBalanceDto balance = zeroedBalance(policy, effectiveFrom, cycle);
		balance.setUnlimited(false);
		balance.setDerived(true);
		return balance;
	}

	private PolicyLeaveBalanceDto unlimitedBalance(LeavePolicy policy, LocalDate effectiveFrom,
			PolicyLeaveDateWindowDto cycle, float totalDaysUsed) {
		PolicyLeaveBalanceDto balance = zeroedBalance(policy, effectiveFrom, cycle);
		balance.setTotalDaysUsed(totalDaysUsed);
		balance.setUnlimited(true);
		balance.setDerived(true);
		return balance;
	}

	private PolicyLeaveBalanceDto zeroedBalance(LeavePolicy policy, LocalDate effectiveFrom,
			PolicyLeaveDateWindowDto cycle) {
		PolicyLeaveBalanceDto balance = new PolicyLeaveBalanceDto();
		balance.setPolicy(policy);
		balance.setEffectiveFrom(effectiveFrom);
		balance.setCycleStart(cycle.getStartDate());
		balance.setCycleEnd(cycle.getEndDate());
		balance.setUsableFrom(resolveUsableFrom(effectiveFrom, cycle));
		balance.setAccruedDays(0f);
		balance.setCarriedOverDays(0f);
		balance.setTotalDaysAllocated(0f);
		balance.setTotalDaysUsed(0f);
		balance.setBalanceInDays(0f);
		return balance;
	}

	private LocalDate resolveUsableFrom(LocalDate effectiveFrom, PolicyLeaveDateWindowDto cycle) {
		return effectiveFrom.isAfter(cycle.getStartDate()) ? effectiveFrom : cycle.getStartDate();
	}

	private void attachSupportingDocuments(PolicyLeaveRequest leaveRequest,
			List<PolicyLeaveAttachmentDto> attachmentDtos) {
		if (attachmentDtos == null || attachmentDtos.isEmpty()) {
			return;
		}

		List<PolicyLeaveRequestAttachment> attachments = attachmentDtos.stream()
			.filter(dto -> dto != null && StringUtils.isNotBlank(dto.getFileUrl()))
			.filter(distinctByFileUrl())
			.map(dto -> new PolicyLeaveRequestAttachment(leaveRequest, dto.getFileUrl(), dto.getOriginalFileName()))
			.toList();

		leaveRequest.setAttachments(attachments);
	}

	private Predicate<PolicyLeaveAttachmentDto> distinctByFileUrl() {
		Set<String> seen = new HashSet<>();
		return dto -> seen.add(dto.getFileUrl());
	}

	private void autoApprove(PolicyLeaveRequest leaveRequest, List<EmployeeManager> employeeManagers) {
		leaveRequest.setStatus(LeaveRequestStatus.APPROVED);
		leaveRequest.setIsAutoApproved(Boolean.TRUE);
		leaveRequest.setReviewedDate(Instant.now());
		leaveRequest.setReviewer(employeeManagers.getFirst().getManager());
	}

	private void notifyParticipants(User currentUser, PolicyLeaveRequest leaveRequest,
			List<EmployeeManager> employeeManagers) {
		Employee employee = leaveRequest.getEmployee();
		boolean isSingleDay = leaveRequest.getStartDate().equals(leaveRequest.getEndDate());
		String leaveTypeName = leaveRequest.getPolicy().getLeaveType().getName();

		leaveEmailService.sendApplyLeaveRequestEmployeeEmail(employee.getFirstName(), employee.getLastName(),
				currentUser.getEmail(), leaveTypeName, leaveRequest.getStartDate(), leaveRequest.getEndDate(),
				leaveRequest.getLeaveState().toString(), leaveRequest.getRequestDesc(), isSingleDay);

		leaveNotificationService.sendApplyLeaveRequestEmployeeNotification(employee, leaveRequest.getId(),
				leaveRequest.getLeaveState().toString(), leaveTypeName, leaveRequest.getStartDate(),
				leaveRequest.getEndDate(), isSingleDay);

		if (leaveRequest.getStatus() == LeaveRequestStatus.APPROVED) {
			notifyAutoApprovedLeaveRequest(leaveRequest, employeeManagers, isSingleDay);
			return;
		}

		leaveEmailService.sendReceivedLeaveRequestManagerEmail(employeeManagers, employee.getFirstName(),
				employee.getLastName(), leaveRequest.getLeaveState().toString(), leaveTypeName,
				leaveRequest.getStartDate(), leaveRequest.getEndDate(), isSingleDay);

		leaveNotificationService.sendReceivedLeaveRequestManagerNotification(employeeManagers, employee.getFirstName(),
				employee.getLastName(), leaveRequest.getId(), leaveRequest.getLeaveState().toString(), leaveTypeName,
				leaveRequest.getStartDate(), leaveRequest.getEndDate(), isSingleDay);
	}

	private void notifyAutoApprovedLeaveRequest(PolicyLeaveRequest leaveRequest, List<EmployeeManager> employeeManagers,
			boolean isSingleDay) {
		notifyEmployeeAndSupervisors(leaveRequest, employeeManagers,
				isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_AUTO_APPROVED_SINGLE_DAY_LEAVE
						: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_AUTO_APPROVED_MULTI_DAY_LEAVE,
				isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_AUTO_APPROVED_SINGLE_DAY_LEAVE
						: EmailBodyTemplates.LEAVE_MODULE_MANAGER_AUTO_APPROVED_MULTI_DAY_LEAVE);
	}

	private void notifyReviewedLeaveRequest(PolicyLeaveRequest leaveRequest) {
		boolean isSingleDay = leaveRequest.getStartDate().equals(leaveRequest.getEndDate());

		switch (leaveRequest.getStatus()) {
			case APPROVED -> notifyReviewOutcome(leaveRequest,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_APPROVED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_APPROVED_MULTI_DAY_LEAVE,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_APPROVED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_MANAGER_APPROVED_MULTI_DAY_LEAVE);
			case DENIED -> notifyReviewOutcome(leaveRequest,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_DECLINED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_DECLINED_MULTI_DAY_LEAVE,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_DECLINED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_MANAGER_DECLINED_MULTI_DAY_LEAVE);
			case REVOKED -> notifyReviewOutcome(leaveRequest,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_REVOKED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_REVOKED_MULTI_DAY_LEAVE,
					isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_REVOKED_SINGLE_DAY_LEAVE
							: EmailBodyTemplates.LEAVE_MODULE_MANAGER_REVOKED_MULTI_DAY_LEAVE);
			default ->
				log.debug("notifyReviewedLeaveRequest: no notification for status: {}", leaveRequest.getStatus());
		}
	}

	private void notifyReviewOutcome(PolicyLeaveRequest leaveRequest, EmailBodyTemplates employeeTemplate,
			EmailBodyTemplates supervisorTemplate) {
		Employee employee = leaveRequest.getEmployee();
		Employee reviewer = leaveRequest.getReviewer();

		LeaveEmailDynamicFields employeeFields = leaveRequestEmailFields(leaveRequest);
		employeeFields.setEmployeeOrManagerName(fullName(employee));
		if (reviewer != null) {
			employeeFields.setManagerName(fullName(reviewer));
		}
		sendEmailAfterCommit(employeeTemplate, employeeFields, employee.getUser().getEmail());
		notificationService.createNotification(employee, leaveRequest.getId().toString(),
				NotificationType.LEAVE_REQUEST, employeeTemplate, employeeFields, NotificationCategory.LEAVE);

		List<EmployeeManager> otherSupervisors = employeeManagerDao.findByEmployee(employee)
			.stream()
			.filter(employeeManager -> reviewer == null
					|| !employeeManager.getManager().getEmployeeId().equals(reviewer.getEmployeeId()))
			.toList();

		notifySupervisors(otherSupervisors, leaveRequest, () -> {
			LeaveEmailDynamicFields supervisorFields = leaveRequestEmailFields(leaveRequest);
			supervisorFields.setEmployeeName(fullName(employee));
			if (reviewer != null) {
				supervisorFields.setManagerName(fullName(reviewer));
			}
			return supervisorFields;
		}, supervisorTemplate);
	}

	private void notifyCancelledLeaveRequest(PolicyLeaveRequest leaveRequest) {
		boolean isSingleDay = leaveRequest.getStartDate().equals(leaveRequest.getEndDate());

		notifyEmployeeAndSupervisors(leaveRequest, employeeManagerDao.findByEmployee(leaveRequest.getEmployee()),
				isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_CANCEL_SINGLE_DAY_LEAVE
						: EmailBodyTemplates.LEAVE_MODULE_EMPLOYEE_CANCEL_MULTIPLE_DAY_LEAVE,
				isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_CANCEL_SINGLE_DAY_LEAVE
						: EmailBodyTemplates.LEAVE_MODULE_MANAGER_CANCEL_MULTIPLE_DAY_LEAVE);
	}

	private void notifyEmployeeAndSupervisors(PolicyLeaveRequest leaveRequest, List<EmployeeManager> supervisors,
			EmailBodyTemplates employeeTemplate, EmailBodyTemplates supervisorTemplate) {
		Employee employee = leaveRequest.getEmployee();

		LeaveEmailDynamicFields employeeFields = leaveRequestEmailFields(leaveRequest);
		employeeFields.setEmployeeOrManagerName(fullName(employee));
		sendEmailAfterCommit(employeeTemplate, employeeFields, employee.getUser().getEmail());
		notificationService.createNotification(employee, leaveRequest.getId().toString(),
				NotificationType.LEAVE_REQUEST, employeeTemplate, employeeFields, NotificationCategory.LEAVE);

		notifySupervisors(supervisors, leaveRequest, () -> supervisorEmailFields(leaveRequest), supervisorTemplate);
	}

	private void sendEmailAfterCommit(EmailBodyTemplates template, LeaveEmailDynamicFields dynamicFields,
			String recipient) {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			emailService.sendEmail(template, dynamicFields, recipient);
			return;
		}

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				emailService.sendEmail(template, dynamicFields, recipient);
			}
		});
	}

	private void notifySupervisors(List<EmployeeManager> supervisors, PolicyLeaveRequest leaveRequest,
			Supplier<LeaveEmailDynamicFields> fieldsSupplier, EmailBodyTemplates template) {
		notifyApprovers(
				PeopleUtil.filterManagersByLeaveRoles(supervisors).stream().map(EmployeeManager::getManager).toList(),
				leaveRequest, fieldsSupplier, template, NotificationType.LEAVE_REQUEST);
	}

	private void notifyNudgedLeaveRequest(PolicyLeaveRequest leaveRequest) {
		EmailBodyTemplates template = leaveRequest.getStartDate().equals(leaveRequest.getEndDate())
				? EmailBodyTemplates.LEAVE_MODULE_MANAGER_NUDGE_SINGLE_DAY_LEAVE
				: EmailBodyTemplates.LEAVE_MODULE_MANAGER_NUDGE_MULTI_DAY_LEAVE;

		notifyApprovers(currentApprovers(leaveRequest), leaveRequest, () -> supervisorEmailFields(leaveRequest),
				template, NotificationType.LEAVE_REQUEST_NUDGE);
	}

	private List<Employee> currentApprovers(PolicyLeaveRequest leaveRequest) {
		if (isMultiLevel(leaveRequest) && leaveRequest.getPrimaryReviewer() != null) {
			return canForwardToRequestAuthorizer(leaveRequest) ? List.of(leaveRequest.getRequestAuthorizer())
					: List.of();
		}

		List<EmployeeManager> employeeManagers = employeeManagerDao.findByEmployee(leaveRequest.getEmployee());
		List<EmployeeManager> approverLinks = isMultiLevel(leaveRequest) ? primarySupervisorLinks(employeeManagers)
				: employeeManagers;
		return PeopleUtil.filterManagersByLeaveRoles(approverLinks).stream().map(EmployeeManager::getManager).toList();
	}

	private void notifyRequestAuthorizer(PolicyLeaveRequest leaveRequest) {
		boolean isSingleDay = leaveRequest.getStartDate().equals(leaveRequest.getEndDate());

		notifyApprovers(currentApprovers(leaveRequest), leaveRequest, () -> supervisorEmailFields(leaveRequest),
				isSingleDay ? EmailBodyTemplates.LEAVE_MODULE_MANAGER_RECEIVED_SINGLE_DAY_LEAVE
						: EmailBodyTemplates.LEAVE_MODULE_MANAGER_RECEIVED_MULTIPLE_DAY_LEAVE,
				NotificationType.LEAVE_REQUEST);
	}

	private void notifyApprovers(List<Employee> approvers, PolicyLeaveRequest leaveRequest,
			Supplier<LeaveEmailDynamicFields> fieldsSupplier, EmailBodyTemplates template,
			NotificationType notificationType) {
		approvers.forEach(approver -> {
			LeaveEmailDynamicFields dynamicFields = fieldsSupplier.get();
			dynamicFields.setEmployeeOrManagerName(fullName(approver));
			sendEmailAfterCommit(template, dynamicFields, approver.getUser().getEmail());
			notificationService.createNotification(approver, leaveRequest.getId().toString(), notificationType,
					template, dynamicFields, NotificationCategory.LEAVE, true);
		});
	}

	private LeaveEmailDynamicFields leaveRequestEmailFields(PolicyLeaveRequest leaveRequest) {
		LeaveEmailDynamicFields dynamicFields = new LeaveEmailDynamicFields();
		dynamicFields.setLeaveDuration(String.valueOf(leaveRequest.getLeaveState()));
		dynamicFields.setLeaveType(leaveRequest.getPolicy().getLeaveType().getName());
		dynamicFields.setLeaveStartDate(leaveRequest.getStartDate().toString());
		dynamicFields.setLeaveEndDate(leaveRequest.getEndDate().toString());
		dynamicFields.setComment(leaveRequest.getReviewerComment());
		return dynamicFields;
	}

	private LeaveEmailDynamicFields supervisorEmailFields(PolicyLeaveRequest leaveRequest) {
		LeaveEmailDynamicFields dynamicFields = leaveRequestEmailFields(leaveRequest);
		dynamicFields.setEmployeeName(fullName(leaveRequest.getEmployee()));
		dynamicFields.setEmployeesName(fullName(leaveRequest.getEmployee()));
		return dynamicFields;
	}

	private String fullName(Employee employee) {
		return employee.getFirstName() + " " + employee.getLastName();
	}

	private int resolveCycleYear(Integer year, LocalDate today, MonthDay cycleAnchor) {
		int currentCycleYear = PolicyLeaveAccrualUtil.resolveCycleContaining(today, cycleAnchor)
			.getStartDate()
			.getYear();
		if (year == null) {
			return currentCycleYear;
		}
		if (year < Year.MIN_VALUE || year > currentCycleYear) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_INVALID_YEAR);
		}
		return year;
	}

}
