package com.skapp.community.leaveplanner.service.impl;

import com.skapp.community.common.service.TimeZoneService;
import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.model.OrganizationConfig;
import com.skapp.community.common.payload.response.PageDto;
import com.skapp.community.common.payload.response.ResponseEntityDto;
import com.skapp.community.common.repository.NotificationDao;
import com.skapp.community.common.repository.OrganizationConfigDao;
import com.skapp.community.common.type.NotificationType;
import com.skapp.community.common.type.OrganizationConfigType;
import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import com.skapp.community.leaveplanner.constant.LeavePolicyConstant;
import com.skapp.community.leaveplanner.mapper.LeaveMapper;
import com.skapp.community.leaveplanner.model.EmployeeLeavePolicy;
import com.skapp.community.leaveplanner.model.LeaveEntitlement;
import com.skapp.community.leaveplanner.model.LeavePolicy;
import com.skapp.community.leaveplanner.model.LeaveRequest;
import com.skapp.community.leaveplanner.model.LeaveRequestEntitlement;
import com.skapp.community.leaveplanner.model.PolicyLeaveRequest;
import com.skapp.community.leaveplanner.model.PolicyLeaveType;
import com.skapp.community.leaveplanner.payload.LeavePolicyAssignedEmployeeCountDto;
import com.skapp.community.leaveplanner.payload.LeavePolicyConfigDto;
import com.skapp.community.leaveplanner.payload.request.LeavePolicyAccrualDetailDto;
import com.skapp.community.leaveplanner.payload.request.LeavePolicyFilterDto;
import com.skapp.community.leaveplanner.payload.request.LeavePolicyRequestDto;
import com.skapp.community.leaveplanner.payload.request.LeavePolicyUpdateRequestDto;
import com.skapp.community.leaveplanner.payload.response.LeavePolicyConfigResponseDto;
import com.skapp.community.leaveplanner.payload.response.LeavePolicyNameAvailabilityResponseDto;
import com.skapp.community.leaveplanner.payload.response.LeavePolicyResponseDto;
import com.skapp.community.leaveplanner.payload.response.LeavePolicyStatusResponseDto;
import com.skapp.community.leaveplanner.repository.EmployeeLeavePolicyDao;
import com.skapp.community.leaveplanner.repository.LeaveEntitlementDao;
import com.skapp.community.leaveplanner.repository.LeavePolicyDao;
import com.skapp.community.leaveplanner.repository.LeaveRequestDao;
import com.skapp.community.leaveplanner.repository.LeaveRequestEntitlementDao;
import com.skapp.community.leaveplanner.repository.PolicyLeaveRequestDao;
import com.skapp.community.leaveplanner.repository.PolicyLeaveTypeDao;
import com.skapp.community.leaveplanner.service.LeavePolicyService;
import com.skapp.community.leaveplanner.type.AccrualFrequency;
import com.skapp.community.leaveplanner.type.AccrualTiming;
import com.skapp.community.leaveplanner.type.EmployeeLeavePolicyStatus;
import com.skapp.community.leaveplanner.type.FirstAccrualType;
import com.skapp.community.leaveplanner.type.LeaveLawType;
import com.skapp.community.leaveplanner.type.LeavePolicyStatus;
import com.skapp.community.leaveplanner.type.LeaveRequestStatus;
import com.skapp.community.leaveplanner.type.PolicyType;
import com.skapp.community.leaveplanner.util.LeavePolicyValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeavePolicyServiceImpl implements LeavePolicyService {

	private final TimeZoneService timeZoneService;

	private final LeavePolicyDao leavePolicyDao;

	private final PolicyLeaveTypeDao policyLeaveTypeDao;

	private final LeaveMapper leaveMapper;

	private final OrganizationConfigDao organizationConfigDao;

	private final LeaveEntitlementDao leaveEntitlementDao;

	private final LeaveRequestDao leaveRequestDao;

	private final LeaveRequestEntitlementDao leaveRequestEntitlementDao;

	private final EmployeeLeavePolicyDao employeeLeavePolicyDao;

	private final PolicyLeaveRequestDao policyLeaveRequestDao;

	private final JsonMapper jsonMapper;

	private final NotificationDao notificationDao;

	@Override
	@Transactional
	public ResponseEntityDto addLeavePolicy(LeavePolicyRequestDto leavePolicyRequestDto) {
		log.info("addLeavePolicy: execution started");

		LeavePolicyValidationUtil.validateRequiredFields(leavePolicyRequestDto);

		LeavePolicyValidationUtil.validateName(leavePolicyRequestDto.getName());

		PolicyLeaveType leaveType = policyLeaveTypeDao.findByIdAndIsActiveTrue(leavePolicyRequestDto.getLeaveTypeId())
			.orElseThrow(
					() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_POLICY_LEAVE_TYPE_NOT_FOUND));

		if (leavePolicyDao.existsByNameIgnoreCaseAndLeaveType_Id(leavePolicyRequestDto.getName(), leaveType.getId())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_EXISTS);
		}

		LeavePolicyValidationUtil.validateEntitlementSetup(leavePolicyRequestDto);

		LeavePolicy leavePolicy = buildLeavePolicy(leavePolicyRequestDto, leaveType);
		leavePolicy = leavePolicyDao.save(leavePolicy);

		log.info("addLeavePolicy: policy created successfully");

		return new ResponseEntityDto(false, leaveMapper.leavePolicyToLeavePolicyResponseDto(leavePolicy));
	}

	@Override
	@Transactional
	public ResponseEntityDto updateLeavePolicy(Long id, LeavePolicyUpdateRequestDto leavePolicyUpdateRequestDto) {
		log.info("updateLeavePolicy: execution started");

		LeavePolicy leavePolicy = getLeavePolicyById(id);

		LeavePolicyValidationUtil.validateName(leavePolicyUpdateRequestDto.getName());

		if (leavePolicyDao.existsByNameIgnoreCaseAndLeaveType_IdAndIdNot(leavePolicyUpdateRequestDto.getName(),
				leavePolicy.getLeaveType().getId(), id)) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_EXISTS);
		}

		leavePolicy.setName(leavePolicyUpdateRequestDto.getName());
		leavePolicy = leavePolicyDao.save(leavePolicy);

		log.info("updateLeavePolicy: policy updated successfully");

		return new ResponseEntityDto(false, leaveMapper.leavePolicyToLeavePolicyResponseDto(leavePolicy));
	}

	@Override
	@Transactional
	public ResponseEntityDto deactivateLeavePolicy(Long id) {
		log.info("deactivateLeavePolicy: execution started");

		LeavePolicy leavePolicy = getLeavePolicyById(id);

		if (leavePolicy.getStatus() == LeavePolicyStatus.INACTIVE) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_INACTIVE);
		}

		leavePolicy.setStatus(LeavePolicyStatus.INACTIVE);
		leavePolicy = leavePolicyDao.save(leavePolicy);

		int cancelledRequests = voidPolicyLeaveRequests(
				policyLeaveRequestDao.findByPolicy_IdAndStatus(leavePolicy.getId(), LeaveRequestStatus.PENDING),
				LeaveRequestStatus.CANCELLED);
		int revokedRequests = voidPolicyLeaveRequests(
				policyLeaveRequestDao.findByPolicy_IdAndStatusAndStartDateAfter(leavePolicy.getId(),
						LeaveRequestStatus.APPROVED, timeZoneService.currentOrganizationDate()),
				LeaveRequestStatus.REVOKED);
		int endedAssignments = endActivePolicyAssignments(leavePolicy.getId());

		return new ResponseEntityDto(false,
				new LeavePolicyStatusResponseDto(leavePolicy.getId(), leavePolicy.getStatus()));
	}

	@Override
	@Transactional
	public ResponseEntityDto activateLeavePolicy(Long id) {
		log.info("activateLeavePolicy: execution started");

		LeavePolicy leavePolicy = getLeavePolicyById(id);

		if (leavePolicy.getStatus() == LeavePolicyStatus.ACTIVE) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_ACTIVE);
		}

		leavePolicy.setStatus(LeavePolicyStatus.ACTIVE);
		leavePolicy = leavePolicyDao.save(leavePolicy);

		log.info("activateLeavePolicy: policy activated successfully");

		return new ResponseEntityDto(false,
				new LeavePolicyStatusResponseDto(leavePolicy.getId(), leavePolicy.getStatus()));
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getAllLeavePolicies(LeavePolicyFilterDto leavePolicyFilterDto) {
		log.info("getAllLeavePolicies: execution started");

		Pageable pageable = leavePolicyFilterDto.getSize() < 0 ? Pageable.unpaged()
				: PageRequest.of(leavePolicyFilterDto.getPage(), leavePolicyFilterDto.getSize());
		Page<LeavePolicyAssignedEmployeeCountDto> leavePolicyPage = leavePolicyDao
			.findLeavePolicies(leavePolicyFilterDto, pageable);

		List<LeavePolicyResponseDto> leavePolicyResponseDtos = new ArrayList<>();
		for (LeavePolicyAssignedEmployeeCountDto leavePolicyAssignedEmployeeCountDto : leavePolicyPage.getContent()) {
			LeavePolicyResponseDto leavePolicyResponseDto = leaveMapper
				.leavePolicyToLeavePolicyResponseDto(leavePolicyAssignedEmployeeCountDto.getLeavePolicy());
			leavePolicyResponseDto
				.setAssignedEmployeeCount(leavePolicyAssignedEmployeeCountDto.getAssignedEmployeeCount());
			leavePolicyResponseDtos.add(leavePolicyResponseDto);
		}

		PageDto pageDto = new PageDto();
		pageDto.setItems(leavePolicyResponseDtos);
		pageDto.setCurrentPage(leavePolicyPage.getNumber());
		pageDto.setTotalItems(leavePolicyPage.getTotalElements());
		pageDto.setTotalPages(leavePolicyPage.getTotalPages());

		log.info("getAllLeavePolicies: execution ended");
		return new ResponseEntityDto(false, pageDto);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto checkLeavePolicyNameAvailability(String name, Long leaveTypeId) {
		log.info("checkLeavePolicyNameAvailability: execution started");

		if (leaveTypeId == null) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_LEAVE_TYPE_REQUIRED);
		}

		LeavePolicyValidationUtil.validateName(name);

		boolean isAvailable = !leavePolicyDao.existsByNameIgnoreCaseAndLeaveType_Id(name, leaveTypeId);

		log.info("checkLeavePolicyNameAvailability: execution ended");
		return new ResponseEntityDto(false, new LeavePolicyNameAvailabilityResponseDto(isAvailable));
	}

	@Override
	@Transactional
	public ResponseEntityDto enableLeavePolicies() {
		log.info("enableLeavePolicies: execution started");

		Optional<OrganizationConfig> existingConfig = organizationConfigDao
			.findOrganizationConfigByOrganizationConfigType(OrganizationConfigType.LEAVE_POLICY.name());

		if (existingConfig.isPresent() && isLeavePolicyEnabled(existingConfig.get())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_ALREADY_ENABLED);
		}

		cancelPendingLeaveRequests();
		revokeFutureApprovedLeaveRequests();
		removeExistingLeaveAllocations();
		notificationDao
			.markTypeViewedByTypes(EnumSet.of(NotificationType.LEAVE_REQUEST, NotificationType.LEAVE_REQUEST_NUDGE));

		String jsonValue = buildLeavePolicyConfigValue();

		OrganizationConfig organizationConfig = existingConfig
			.orElseGet(() -> new OrganizationConfig(OrganizationConfigType.LEAVE_POLICY.name(), jsonValue));
		organizationConfig.setOrganizationConfigValue(jsonValue);
		organizationConfigDao.save(organizationConfig);

		log.info("enableLeavePolicies: execution ended");

		return new ResponseEntityDto(false, new LeavePolicyConfigResponseDto(true));
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getLeavePolicyConfig() {
		log.info("getLeavePolicyConfig: execution started");

		boolean enabled = isLeavePoliciesEnabled();

		log.info("getLeavePolicyConfig: execution ended");
		return new ResponseEntityDto(false, new LeavePolicyConfigResponseDto(enabled));
	}

	@Override
	@Transactional(readOnly = true)
	public boolean isLeavePoliciesEnabled() {
		log.info("isLeavePoliciesEnabled: execution started");
		boolean enabled = organizationConfigDao
			.findOrganizationConfigByOrganizationConfigType(OrganizationConfigType.LEAVE_POLICY.name())
			.filter(this::isLeavePolicyEnabled)
			.isPresent();
		log.info("isLeavePoliciesEnabled: execution ended");
		return enabled;
	}

	@Override
	public void setDefaultLeavePolicyConfig() {
		log.info("setDefaultLeavePolicyConfig: execution started");

		Optional<OrganizationConfig> existingConfig = organizationConfigDao
			.findOrganizationConfigByOrganizationConfigType(OrganizationConfigType.LEAVE_POLICY.name());
		if (existingConfig.isPresent()) {
			log.info("setDefaultLeavePolicyConfig: config already exists, skipping");
			return;
		}

		organizationConfigDao
			.save(new OrganizationConfig(OrganizationConfigType.LEAVE_POLICY.name(), buildLeavePolicyConfigValue()));

		log.info("setDefaultLeavePolicyConfig: execution ended");
	}

	private int endActivePolicyAssignments(Long policyId) {
		List<EmployeeLeavePolicy> assignments = employeeLeavePolicyDao.findByPolicy_IdAndStatus(policyId,
				EmployeeLeavePolicyStatus.ACTIVE);
		if (assignments.isEmpty()) {
			return 0;
		}

		assignments.forEach(assignment -> assignment.setStatus(EmployeeLeavePolicyStatus.ENDED));
		employeeLeavePolicyDao.saveAll(assignments);
		addLeavePolicyRemovedTimelineRecords(assignments);

		return assignments.size();
	}

	@Override
	@Transactional
	public void voidEmployeePolicyLeaveRequests(Long employeeId, Long policyId) {
		log.info("voidEmployeePolicyLeaveRequests: execution started");

		voidPolicyLeaveRequests(policyLeaveRequestDao.findByEmployee_EmployeeIdAndPolicy_IdAndStatus(employeeId,
				policyId, LeaveRequestStatus.PENDING), LeaveRequestStatus.CANCELLED);
		voidPolicyLeaveRequests(
				policyLeaveRequestDao.findByEmployee_EmployeeIdAndPolicy_IdAndStatusAndStartDateAfter(employeeId,
						policyId, LeaveRequestStatus.APPROVED, timeZoneService.currentOrganizationDate()),
				LeaveRequestStatus.REVOKED);

		log.info("voidEmployeePolicyLeaveRequests: execution ended");
	}

	protected void addLeavePolicyRemovedTimelineRecords(List<EmployeeLeavePolicy> endedAssignments) {
	}

	protected void handlePolicyCalendarEventsDeletion(List<PolicyLeaveRequest> voidedLeaveRequests) {
	}

	private int voidPolicyLeaveRequests(List<PolicyLeaveRequest> policyLeaveRequests, LeaveRequestStatus status) {
		if (policyLeaveRequests.isEmpty()) {
			return 0;
		}

		policyLeaveRequests.forEach(policyLeaveRequest -> {
			policyLeaveRequest.setStatus(status);
			policyLeaveRequest.setReviewedDate(Instant.now());
		});
		policyLeaveRequestDao.saveAll(policyLeaveRequests);
		handlePolicyCalendarEventsDeletion(policyLeaveRequests);

		return policyLeaveRequests.size();
	}

	private int removeExistingLeaveAllocations() {
		List<LeaveEntitlement> entitlements = leaveEntitlementDao.findByIsActiveTrue();
		if (entitlements.isEmpty()) {
			return 0;
		}

		entitlements.forEach(entitlement -> {
			entitlement.setTotalDaysAllocated(0F);
			entitlement.setActive(false);
		});
		leaveEntitlementDao.saveAll(entitlements);

		return entitlements.size();
	}

	private int cancelPendingLeaveRequests() {
		return voidLeaveRequests(leaveRequestDao.findByStatus(LeaveRequestStatus.PENDING),
				LeaveRequestStatus.CANCELLED);
	}

	private int revokeFutureApprovedLeaveRequests() {
		List<LeaveRequest> futureApprovedRequests = leaveRequestDao
			.findByStatusAndStartDateAfter(LeaveRequestStatus.APPROVED, timeZoneService.currentOrganizationDate());

		return voidLeaveRequests(futureApprovedRequests, LeaveRequestStatus.REVOKED);
	}

	private int voidLeaveRequests(List<LeaveRequest> leaveRequests, LeaveRequestStatus status) {
		if (leaveRequests.isEmpty()) {
			return 0;
		}

		leaveRequests.forEach(leaveRequest -> {
			leaveRequest.setStatus(status);
			leaveRequest.setReviewedDate(Instant.now());
		});
		leaveRequestDao.saveAll(leaveRequests);

		releaseEntitlementUsage(leaveRequests);

		return leaveRequests.size();
	}

	private void releaseEntitlementUsage(List<LeaveRequest> leaveRequests) {
		List<LeaveRequestEntitlement> leaveRequestEntitlements = leaveRequestEntitlementDao
			.findAllByLeaveRequestIn(leaveRequests);
		if (leaveRequestEntitlements.isEmpty()) {
			return;
		}

		Map<Long, LeaveEntitlement> affectedEntitlements = new LinkedHashMap<>();
		leaveRequestEntitlements.forEach(leaveRequestEntitlement -> {
			LeaveEntitlement leaveEntitlement = leaveRequestEntitlement.getLeaveEntitlement();
			leaveEntitlement
				.setTotalDaysUsed(leaveEntitlement.getTotalDaysUsed() - leaveRequestEntitlement.getDaysUsed());
			affectedEntitlements.put(leaveEntitlement.getEntitlementId(), leaveEntitlement);
		});

		leaveEntitlementDao.saveAll(affectedEntitlements.values());
	}

	private String buildLeavePolicyConfigValue() {
		return jsonMapper.writeValueAsString(new LeavePolicyConfigDto(true));
	}

	private boolean isLeavePolicyEnabled(OrganizationConfig organizationConfig) {
		LeavePolicyConfigDto config = jsonMapper.readValue(organizationConfig.getOrganizationConfigValue(),
				LeavePolicyConfigDto.class);
		return Boolean.TRUE.equals(config.getIsEnabled());
	}

	private LeavePolicy getLeavePolicyById(Long id) {
		return leavePolicyDao.findById(id)
			.orElseThrow(() -> new EntityNotFoundException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_NOT_FOUND));
	}

	private LeavePolicy buildLeavePolicy(LeavePolicyRequestDto dto, PolicyLeaveType leaveType) {
		LeavePolicy leavePolicy = new LeavePolicy();
		leavePolicy.setName(dto.getName());
		leavePolicy.setLeaveType(leaveType);
		leavePolicy.setPolicyType(dto.getPolicyType());
		leavePolicy.setStatus(LeavePolicyStatus.ACTIVE);

		if (dto.getPolicyType() == PolicyType.ACCRUAL) {
			applyAccrualDetail(leavePolicy, dto.getAccrual());
		}

		return leavePolicy;
	}

	private void applyAccrualDetail(LeavePolicy leavePolicy, LeavePolicyAccrualDetailDto accrualDto) {
		boolean isSriLankaLaw = accrualDto.getLawType() == LeaveLawType.SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT;
		if (isSriLankaLaw && !LeavePolicyConstant.ANNUAL_LEAVE_TYPE_NAME.equals(leavePolicy.getLeaveType().getName())) {
			throw new ModuleException(LeaveMessageConstant.LEAVE_ERROR_LEAVE_POLICY_LAW_REQUIRES_ANNUAL_LEAVE_TYPE);
		}

		leavePolicy.setLawType(accrualDto.getLawType());
		leavePolicy
			.setAccrualDays(isSriLankaLaw ? LeavePolicyConstant.SRI_LANKA_ACCRUAL_DAYS : accrualDto.getAccrualDays());
		leavePolicy.setFrequency(isSriLankaLaw ? AccrualFrequency.YEARLY : accrualDto.getFrequency());
		leavePolicy.setWaitingPeriodDays(isSriLankaLaw ? null : accrualDto.getWaitingPeriodDays());
		leavePolicy.setAccrualCapDays(isSriLankaLaw ? null : accrualDto.getAccrualCapDays());

		boolean carryoverEnabled = !isSriLankaLaw && Boolean.TRUE.equals(accrualDto.getIsCarryoverEnabled());
		leavePolicy.setIsCarryoverEnabled(carryoverEnabled);
		leavePolicy.setCarryoverExpiryDate(resolveCarryoverExpiryDate(carryoverEnabled, accrualDto));
		leavePolicy.setMaxCarryoverDays(carryoverEnabled ? accrualDto.getMaxCarryoverDays() : null);

		leavePolicy.setFirstAccrual(
				accrualDto.getFirstAccrual() != null ? accrualDto.getFirstAccrual() : FirstAccrualType.PRORATED);
		if (isSriLankaLaw) {
			leavePolicy.setAccrualTiming(AccrualTiming.PERIOD_START);
		}
		else {
			leavePolicy.setAccrualTiming(
					accrualDto.getAccrualTiming() != null ? accrualDto.getAccrualTiming() : AccrualTiming.PERIOD_END);
		}
	}

	private String resolveCarryoverExpiryDate(boolean carryoverEnabled, LeavePolicyAccrualDetailDto accrualDto) {
		if (!carryoverEnabled) {
			return null;
		}
		String carryoverExpiryDate = accrualDto.getCarryoverExpiryDate();
		return carryoverExpiryDate == null || carryoverExpiryDate.isBlank() ? null : carryoverExpiryDate;
	}

}
