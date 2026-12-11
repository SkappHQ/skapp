package com.skapp.community.peopleplanner.service.impl;

import com.skapp.community.common.service.TimeZoneService;
import com.skapp.community.common.constant.AuthConstants;
import com.skapp.community.common.constant.CommonMessageConstant;
import com.skapp.community.common.exception.EntityNotFoundException;
import com.skapp.community.common.exception.ModuleException;
import com.skapp.community.common.exception.ValidationException;
import com.skapp.community.common.model.User;
import com.skapp.community.common.model.UserSettings;
import com.skapp.community.common.payload.SpecialNotificationConfig;
import com.skapp.community.common.payload.response.BulkStatusSummary;
import com.skapp.community.common.payload.response.NotificationSettingsResponseDto;
import com.skapp.community.common.payload.response.PageDto;
import com.skapp.community.common.payload.response.ResponseEntityDto;
import com.skapp.community.common.repository.BusinessUnitDao;
import com.skapp.community.common.repository.UserDao;
import com.skapp.community.common.repository.WorkLocationDao;
import com.skapp.community.common.service.BulkContextService;
import com.skapp.community.common.service.SpecialNotificationService;
import com.skapp.community.common.service.UserService;
import com.skapp.community.common.service.UserVersionService;
import com.skapp.community.common.service.impl.AsyncEmailServiceImpl;
import com.skapp.community.common.type.LoginMethod;
import com.skapp.community.common.type.NotificationSettingsType;
import com.skapp.community.common.type.Role;
import com.skapp.community.common.type.SpecialNotificationType;
import com.skapp.community.common.type.VersionType;
import com.skapp.community.common.util.AuthUtil;
import com.skapp.community.common.util.CommonModuleUtils;
import com.skapp.community.common.util.DateTimeUtils;
import com.skapp.community.common.util.MessageUtil;
import com.skapp.community.common.util.Validation;
import com.skapp.community.common.util.event.UserCreatedEvent;
import com.skapp.community.common.util.event.UserDeactivatedEvent;
import com.skapp.community.common.util.event.UserReactivatedEvent;
import com.skapp.community.common.util.transformer.PageTransformer;
import com.skapp.community.leaveplanner.type.ManagerType;
import com.skapp.community.peopleplanner.constant.PeopleConstants;
import com.skapp.community.peopleplanner.constant.PeopleMessageConstant;
import com.skapp.community.peopleplanner.mapper.PeopleMapper;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.model.EmployeeBillableRate;
import com.skapp.community.peopleplanner.model.EmployeeEducation;
import com.skapp.community.peopleplanner.model.EmployeeEmergency;
import com.skapp.community.peopleplanner.model.EmployeeFamily;
import com.skapp.community.peopleplanner.model.EmployeeManager;
import com.skapp.community.peopleplanner.model.EmployeePeriod;
import com.skapp.community.peopleplanner.model.EmployeePersonalInfo;
import com.skapp.community.peopleplanner.model.EmployeeProgression;
import com.skapp.community.peopleplanner.model.EmployeeRole;
import com.skapp.community.peopleplanner.model.EmployeeSkill;
import com.skapp.community.peopleplanner.model.EmployeeTeam;
import com.skapp.community.peopleplanner.model.EmployeeVisa;
import com.skapp.community.peopleplanner.model.JobFamily;
import com.skapp.community.peopleplanner.model.JobTitle;
import com.skapp.community.peopleplanner.model.Team;
import com.skapp.community.peopleplanner.payload.CurrentEmployeeDto;
import com.skapp.community.peopleplanner.payload.request.BulkReassignAndRemoveEmployeeItemDto;
import com.skapp.community.peopleplanner.payload.request.BulkReassignAndRemoveEmployeesRequestDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBasicDetailsResponseDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeBulkProbationPeriodDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeDataValidationDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeDetailsDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeExportFilterDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeFilterDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeQuickAddDto;
import com.skapp.community.peopleplanner.payload.request.NotificationSettingsPatchRequestDto;
import com.skapp.community.peopleplanner.payload.request.PayrollIdExistsCheckDto;
import com.skapp.community.peopleplanner.payload.request.PermissionFilterDto;
import com.skapp.community.peopleplanner.payload.request.PrimarySupervisorTransferDto;
import com.skapp.community.peopleplanner.payload.request.TinExistsCheckDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeSkillDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeSkillUpdateDto;
import com.skapp.community.peopleplanner.payload.request.ReassignSupervisorsAndTerminateOrDeleteEmployeeRequestDto;
import com.skapp.community.peopleplanner.payload.request.TeamSupervisorTransferDto;
import com.skapp.community.peopleplanner.payload.request.employee.CreateEmployeeRequestDto;
import com.skapp.community.peopleplanner.payload.request.employee.EmployeeContactNumberRequestDto;
import com.skapp.community.peopleplanner.payload.request.employee.EmployeeEmploymentDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.EmployeeJoinedDateRequestDto;
import com.skapp.community.peopleplanner.payload.request.employee.EmployeePersonalDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.EmployeeSystemPermissionsDto;
import com.skapp.community.peopleplanner.payload.request.employee.emergency.EmployeeEmergencyContactDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentBasicDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentBillableRateDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentIdentificationAndDiversityDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentBasicDetailsManagerDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentCareerProgressionDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.employment.EmployeeEmploymentVisaDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeePersonalContactDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeeExtraInfoDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeePersonalEducationalDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeePersonalFamilyDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeePersonalGeneralDetailsDto;
import com.skapp.community.peopleplanner.payload.request.employee.personal.EmployeePersonalSocialMediaDetailsDto;
import com.skapp.community.peopleplanner.payload.response.AnalyticsSearchResponseDto;
import com.skapp.community.peopleplanner.payload.response.BirthdayNotificationResponseDto;
import com.skapp.community.peopleplanner.payload.response.BirthdayNotificationViewedResponseDto;
import com.skapp.community.peopleplanner.payload.response.CreateEmployeeResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeAllDataExportResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeBirthdayResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeBulkErrorResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeBulkResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeCountDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeCredentialsResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeDataExportResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeDataValidationResponseDto;
import com.skapp.community.peopleplanner.payload.response.PayrollIdExistsResponseDto;
import com.skapp.community.peopleplanner.payload.response.TinExistsResponseDto;
import com.skapp.community.peopleplanner.payload.response.CurrentEmployeeResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeDetailedResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeManagerDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeManagerResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeePeriodResponseDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeTeamDto;
import com.skapp.community.peopleplanner.payload.response.PrimarySecondaryOrTeamSupervisorResponseDto;
import com.skapp.community.peopleplanner.payload.response.SupervisorRolesResponseDto;
import com.skapp.community.peopleplanner.payload.response.TeamBasicDetailsResponseDto;
import com.skapp.community.peopleplanner.payload.response.TeamEmployeeResponseDto;
import com.skapp.community.peopleplanner.payload.response.export.EmployeeDataExportDto;
import com.skapp.community.peopleplanner.repository.EmployeeBillableRateDao;
import com.skapp.community.peopleplanner.repository.EmployeeDao;
import com.skapp.community.peopleplanner.repository.EmployeeManagerDao;
import com.skapp.community.peopleplanner.repository.EmployeePeriodDao;
import com.skapp.community.peopleplanner.repository.EmployeeTeamDao;
import com.skapp.community.peopleplanner.repository.JobFamilyDao;
import com.skapp.community.peopleplanner.repository.JobTitleDao;
import com.skapp.community.peopleplanner.repository.TeamDao;
import com.skapp.community.peopleplanner.service.EmployeeValidationService;
import com.skapp.community.peopleplanner.service.PeopleEmailService;
import com.skapp.community.peopleplanner.service.PeopleService;
import com.skapp.community.peopleplanner.service.RolesService;
import com.skapp.community.peopleplanner.service.EmployeeSkillService;
import com.skapp.community.peopleplanner.type.AccountStatus;
import com.skapp.community.peopleplanner.type.BirthdayNotificationScope;
import com.skapp.community.peopleplanner.type.BulkItemStatus;
import com.skapp.community.peopleplanner.type.EmployeePeriodSort;
import com.skapp.community.peopleplanner.type.EmployeeSkillType;
import com.skapp.community.peopleplanner.type.EmploymentAllocation;
import com.skapp.community.peopleplanner.type.EmploymentType;
import com.skapp.community.peopleplanner.type.Gender;
import com.skapp.community.peopleplanner.type.MaritalStatus;
import com.skapp.community.peopleplanner.type.RelationshipTypes;
import com.skapp.community.peopleplanner.type.Title;
import com.skapp.community.peopleplanner.util.PeopleUtil;
import com.skapp.community.peopleplanner.util.Validations;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PeopleServiceImpl implements PeopleService {

	protected final UserService userService;

	private final TimeZoneService timeZoneService;

	private final MessageUtil messageUtil;

	private final PeopleMapper peopleMapper;

	private final UserDao userDao;

	private final TeamDao teamDao;

	private final EmployeeDao employeeDao;

	private final JobFamilyDao jobFamilyDao;

	private final JobTitleDao jobTitleDao;

	private final WorkLocationDao workLocationDao;

	private final BusinessUnitDao businessUnitDao;

	private final EmployeePeriodDao employeePeriodDao;

	private final EmployeeTeamDao employeeTeamDao;

	private final EmployeeManagerDao employeeManagerDao;

	private final PasswordEncoder passwordEncoder;

	private final RolesService rolesService;

	private final PageTransformer pageTransformer;

	private final PlatformTransactionManager transactionManager;

	private final PeopleEmailService peopleEmailService;

	private final JsonMapper mapper;

	private final BulkContextService bulkContextService;

	private final AsyncEmailServiceImpl asyncEmailServiceImpl;

	protected final ApplicationEventPublisher applicationEventPublisher;

	protected final UserVersionService userVersionService;

	private final EmployeeValidationService employeeValidationService;

	private final EmployeeExportMapperService employeeExportMapperService;

	private final EmployeeSkillService employeeSkillService;

	private final SpecialNotificationService specialNotificationService;

	private final EmployeeBillableRateDao employeeBillableRateDao;

	@Override
	@Transactional
	public ResponseEntityDto createEmployee(CreateEmployeeRequestDto requestDto) {
		if (checkUserCountExceeded()) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_LIMIT_EXCEEDED);
		}

		User user = new User();
		Employee employee = new Employee();
		boolean isGuestConversion = false;

		Optional<User> existingGuestUser = findGuestUserByEmail(requestDto);
		boolean wasDeactivatedGuest = false;
		if (existingGuestUser.isPresent()) {
			user = existingGuestUser.get();
			user.setIsActive(true);
			employee = user.getEmployee();
			wasDeactivatedGuest = employee.getAccountStatus() == AccountStatus.DEACTIVATED;
			// Reset to PENDING so createUserEntity triggers credential setup and
			// invitation email
			employee.setAccountStatus(AccountStatus.PENDING);
			isGuestConversion = true;
		}

		employeeValidationService.validateCreateEmployeeRequestRequiredFields(requestDto, user);
		employeeValidationService.validateCreateEmployeeRequestPersonalDetails(requestDto.getPersonal(), user);
		employeeValidationService.validateCreateEmployeeRequestEmploymentDetails(requestDto.getEmployment(), user);
		rolesService.validateRoles(requestDto.getSystemPermissions(), user);

		String tempPassword = CommonModuleUtils.generateSecureRandomPassword();
		employee.setUser(createUserEntity(user, requestDto, tempPassword));
		user.setEmployee(createEmployeeEntity(employee, requestDto));

		userDao.save(user);

		applicationEventPublisher.publishEvent(new UserCreatedEvent(this, user));
		addNewEmployeeTimeLineRecords(employee, requestDto);
		if (!isGuestConversion) {
			// Skip for guest conversion: email is sent via createUserEntity ->
			// resendInvitationEmail
			peopleEmailService.sendUserInvitationEmail(user, tempPassword);
			updateSubscriptionQuantity(1L, true);
		}
		else if (wasDeactivatedGuest) {
			updateSubscriptionQuantity(1L, true);
		}

		invalidateUserCache();
		invalidateUserAuthPicCache();

		return new ResponseEntityDto(false, processCreateEmployeeResponse(user, tempPassword));
	}

	@Override
	public ResponseEntityDto quickAddEmployee(EmployeeQuickAddDto employeeQuickAddDto) {
		if (checkUserCountExceeded()) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_LIMIT_EXCEEDED);
		}

		User user = new User();
		Employee employee = new Employee();
		boolean isGuestConversion = false;

		CreateEmployeeRequestDto createEmployeeRequestDto = createEmployeeRequest(employeeQuickAddDto);

		Optional<User> existingGuestUser = findGuestUserByEmail(createEmployeeRequestDto);
		boolean wasDeactivatedGuest = false;
		if (existingGuestUser.isPresent()) {
			user = existingGuestUser.get();
			user.setIsActive(true);
			employee = user.getEmployee();
			wasDeactivatedGuest = employee.getAccountStatus() == AccountStatus.DEACTIVATED;
			// Reset to PENDING so createUserEntity triggers credential setup and
			// invitation email
			employee.setAccountStatus(AccountStatus.PENDING);
			isGuestConversion = true;
		}

		employeeValidationService.validateCreateEmployeeRequestRequiredFields(createEmployeeRequestDto, user);

		String tempPassword = CommonModuleUtils.generateSecureRandomPassword();
		user.setEmployee(createEmployeeEntity(employee, createEmployeeRequestDto));
		employee.setUser(createUserEntity(user, createEmployeeRequestDto, tempPassword));

		userDao.save(user);

		applicationEventPublisher.publishEvent(new UserCreatedEvent(this, user));
		addNewQuickUploadedEmployeeTimeLineRecords(employee, employeeQuickAddDto);
		if (!isGuestConversion) {
			// Skip for guest conversion: email is sent via createUserEntity ->
			// resendInvitationEmail
			peopleEmailService.sendUserInvitationEmail(user, tempPassword);
			updateSubscriptionQuantity(1L, true);
		}
		else if (wasDeactivatedGuest) {
			updateSubscriptionQuantity(1L, true);
		}
		invalidateUserCache();
		invalidateUserAuthPicCache();

		return new ResponseEntityDto(false, processCreateEmployeeResponse(user, tempPassword));
	}

	@Override
	@Transactional
	public ResponseEntityDto updateEmployee(Long employeeId, CreateEmployeeRequestDto requestDto) {
		User user = findUserById(employeeId);
		employeeValidationService.validateEmployeeUpdateAccess(userService.getCurrentUser(), user, requestDto);
		return applyEmployeeUpdate(user, requestDto);
	}

	private void updateEmployeeBillableRate(Employee employee,
			EmployeeEmploymentBillableRateDetailsDto billableRateDetailsDto) {
		EmployeeBillableRate employeeBillableRate = employeeBillableRateDao.findById(employee.getEmployeeId())
			.orElse(new EmployeeBillableRate());
		employeeBillableRate.setEmployee(employee);
		employeeBillableRate.setBillableRate(billableRateDetailsDto.getBillableRate());
		employeeBillableRate.setCurrency(billableRateDetailsDto.getBillableRateCurrency());
		employeeBillableRateDao.save(employeeBillableRate);
	}

	@Override
	@Transactional
	public ResponseEntityDto updateEmployeeJoinedDate(Long employeeId,
			EmployeeJoinedDateRequestDto joinedDateRequestDto) {
		log.info("updateEmployeeJoinedDate: execution started");

		if (joinedDateRequestDto.getJoinedDate() == null) {
			throw new ValidationException(PeopleMessageConstant.PEOPLE_ERROR_JOINED_DATE_REQUIRED);
		}

		if (joinedDateRequestDto.getJoinedDate().isAfter(timeZoneService.currentOrganizationDate())) {
			throw new ValidationException(
					PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_EMPLOYMENT_JOINED_DATE_FUTURE_DATE);
		}

		User user = findUserById(employeeId);
		if (user.getEmployee().getJoinDate() != null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_JOINED_DATE_ALREADY_SET);
		}

		EmployeeEmploymentBasicDetailsDto employmentBasicDetails = new EmployeeEmploymentBasicDetailsDto();
		employmentBasicDetails.setJoinedDate(joinedDateRequestDto.getJoinedDate());
		EmployeeEmploymentDetailsDto employmentDetails = new EmployeeEmploymentDetailsDto();
		employmentDetails.setEmploymentDetails(employmentBasicDetails);
		CreateEmployeeRequestDto requestDto = new CreateEmployeeRequestDto();
		requestDto.setEmployment(employmentDetails);
		applyEmployeeUpdate(user, requestDto);

		log.info("updateEmployeeJoinedDate: execution ended");
		return new ResponseEntityDto(false, joinedDateRequestDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto updateEmployeeContactNumber(Long employeeId,
			EmployeeContactNumberRequestDto contactNumberRequestDto) {
		if (StringUtils.isBlank(contactNumberRequestDto.getContactNo())) {
			throw new ValidationException(PeopleMessageConstant.PEOPLE_ERROR_CONTACT_NUMBER_REQUIRED);
		}

		User user = findUserById(employeeId);
		if (!isActiveNonGuestEmployee(user)) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_CONTACT_NUMBER_TARGET_NOT_ACTIVE);
		}

		if (StringUtils.isNotBlank(user.getEmployee().getPhone())) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_CONTACT_NUMBER_ALREADY_SET);
		}

		EmployeePersonalContactDetailsDto contactDetails = new EmployeePersonalContactDetailsDto();
		contactDetails.setContactNo(contactNumberRequestDto.getContactNo());
		EmployeePersonalDetailsDto personalDetails = new EmployeePersonalDetailsDto();
		personalDetails.setContact(contactDetails);
		CreateEmployeeRequestDto requestDto = new CreateEmployeeRequestDto();
		requestDto.setPersonal(personalDetails);
		applyEmployeeUpdate(user, requestDto);

		return new ResponseEntityDto(false, contactNumberRequestDto);
	}

	private boolean isActiveNonGuestEmployee(User user) {
		Employee employee = user.getEmployee();
		return Boolean.TRUE.equals(user.getIsActive()) && employee != null
				&& employee.getAccountStatus() == AccountStatus.ACTIVE && !CommonModuleUtils.isGuestEmployee(employee);
	}

	private User findUserById(Long employeeId) {
		return userDao.findById(employeeId)
			.orElseThrow(() -> new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND));
	}

	private ResponseEntityDto applyEmployeeUpdate(User user, CreateEmployeeRequestDto requestDto) {
		Employee employee = user.getEmployee();
		CurrentEmployeeDto currentEmployeeDto = getEmployeeDeepCopy(employee);

		employeeValidationService.validateCreateEmployeeRequestRequiredFields(requestDto, user);
		employeeValidationService.validateCreateEmployeeRequestEmploymentDetails(requestDto.getEmployment(), user);
		employeeValidationService.validateCreateEmployeeRequestPersonalDetails(requestDto.getPersonal(), user);
		rolesService.validateRoles(requestDto.getSystemPermissions(), user);

		EmployeeEmploymentBillableRateDetailsDto billableRateDetailsDto = requestDto.getEmployment() != null
				? requestDto.getEmployment().getBillingDetails() : null;
		if (billableRateDetailsDto != null) {
			PeopleUtil.validateBillableRate(billableRateDetailsDto.getBillableRate());
			validateBillableRateCurrency(billableRateDetailsDto.getBillableRateCurrency());
		}

		employee.setUser(createUserEntity(user, requestDto, CommonModuleUtils.generateSecureRandomPassword()));
		user.setEmployee(createEmployeeEntity(employee, requestDto));

		userDao.save(user);

		if (billableRateDetailsDto != null) {
			updateEmployeeBillableRate(employee, billableRateDetailsDto);
		}

		addUpdatedEmployeeTimeLineRecords(currentEmployeeDto, requestDto);
		invalidateUserCache();

		return new ResponseEntityDto(false, requestDto);
	}

	protected void clearRequestAuthorizerAssignments(Employee requestAuthorizer) {
		List<Employee> authorizedEmployees = employeeDao.findByRequestAuthorizer(requestAuthorizer);
		authorizedEmployees.forEach(authorizedEmployee -> authorizedEmployee.setRequestAuthorizer(null));
		employeeDao.saveAll(authorizedEmployees);
		addRequestAuthorizerRemovedTimelineRecords(authorizedEmployees, requestAuthorizer);
	}

	protected void addRequestAuthorizerRemovedTimelineRecords(List<Employee> authorizedEmployees,
			Employee requestAuthorizer) {
		// This feature is available only for Pro tenants.
	}

	protected void invalidateUserCache() {
		// This method is a placeholder for enterprise cache invalidation logic
	}

	protected void invalidateUserAuthPicCache() {
		// This method is a placeholder for enterprise cache invalidation logic
	}

	protected void enterpriseValidations(String email) {
		// This method is a placeholder for any enterprise-specific validations
	}

	protected void validateBillableRateCurrency(String billableRateCurrency) {
	}

	private Optional<User> findGuestUserByEmail(CreateEmployeeRequestDto requestDto) {
		if (requestDto == null || requestDto.getEmployment() == null
				|| requestDto.getEmployment().getEmploymentDetails() == null
				|| requestDto.getEmployment().getEmploymentDetails().getEmail() == null) {
			return Optional.empty();
		}
		String email = requestDto.getEmployment().getEmploymentDetails().getEmail();
		return userDao.findByEmail(email)
			.filter(u -> u.getEmployee() != null && u.getEmployee().getEmployeeRole() != null
					&& u.getEmployee().getEmployeeRole().getPmRole() == Role.PM_GUEST_EMPLOYEE);
	}

	private CreateEmployeeRequestDto createEmployeeRequest(EmployeeQuickAddDto dto) {
		CreateEmployeeRequestDto requestDto = new CreateEmployeeRequestDto();

		EmployeePersonalDetailsDto personalDetails = new EmployeePersonalDetailsDto();
		EmployeePersonalGeneralDetailsDto generalDetails = new EmployeePersonalGeneralDetailsDto();
		generalDetails.setFirstName(dto.getFirstName());
		generalDetails.setLastName(dto.getLastName());
		personalDetails.setGeneral(generalDetails);
		requestDto.setPersonal(personalDetails);

		EmployeeEmploymentDetailsDto employmentDetails = new EmployeeEmploymentDetailsDto();
		EmployeeEmploymentBasicDetailsDto basicDetails = new EmployeeEmploymentBasicDetailsDto();
		basicDetails.setEmail(dto.getEmail());
		employmentDetails.setEmploymentDetails(basicDetails);
		requestDto.setEmployment(employmentDetails);

		requestDto.setSystemPermissions(rolesService.getDefaultEmployeeRoles());

		return requestDto;
	}

	private Employee createEmployeeEntity(Employee employee, CreateEmployeeRequestDto requestDto) {
		// Personal General Information
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getTitle(), employee::setTitle);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getFirstName(),
				employee::setFirstName);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getMiddleName(),
				employee::setMiddleName);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getLastName(), employee::setLastName);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getGender(), employee::setGender);

		// Personal Contact Information
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getPersonalEmail(),
				employee::setPersonalEmail);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getContactNo(), employee::setPhone);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getAddressLine1(),
				employee::setAddressLine1);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getAddressLine2(),
				employee::setAddressLine2);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getCountry(), employee::setCountry);

		// Employment Details
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getEmployeeNumber(),
				employee::setIdentificationNo);
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getEmploymentAllocation(),
				employee::setEmploymentAllocation);
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getJoinedDate(),
				employee::setJoinDate);
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getWorkTimeZone(),
				employee::setTimeZone);

		// Work Location
		if (requestDto != null && requestDto.getEmployment() != null
				&& requestDto.getEmployment().getEmploymentDetails() != null
				&& requestDto.getEmployment().getEmploymentDetails().getWorkLocationId() != null) {
			employee.setWorkLocation(workLocationDao
				.findByWorkLocationIdAndIsDeletedFalse(
						requestDto.getEmployment().getEmploymentDetails().getWorkLocationId())
				.orElseThrow(() -> new EntityNotFoundException(
						PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_WORK_LOCATION_NOT_FOUND)));
		}

		// Business Unit
		if (requestDto != null && requestDto.getEmployment() != null
				&& requestDto.getEmployment().getEmploymentDetails() != null) {
			processBusinessUnit(requestDto, employee);
		}

		// Identification and Diversity Details
		CommonModuleUtils.setIfExists(
				() -> requestDto.getEmployment().getIdentificationAndDiversityDetails().getEeoJobCategory(),
				employee::setEeo);
		if (requestDto != null && requestDto.getEmployment() != null) {
			processPayrollIdAndTin(requestDto, employee);
		}

		// Common Information
		CommonModuleUtils.setIfExists(() -> requestDto.getCommon().getAuthPic(), value -> {
			employee.setAuthPic(value);
			invalidateUserAuthPicCache();
		});

		CommonModuleUtils.setIfRequestValid(requestDto, () -> processEmployeePersonalInfo(requestDto, employee),
				employee::setPersonalInfo);

		// Career Progressions
		if (requestDto != null && requestDto.getEmployment() != null) {
			processCareerProgressions(requestDto, employee);
		}

		// Visas
		if (requestDto != null && requestDto.getEmployment() != null) {
			processEmployeeVisas(requestDto, employee);
		}

		// Families
		if (requestDto != null && requestDto.getPersonal() != null) {
			processEmployeeFamilies(requestDto.getPersonal(), employee);
		}

		// Educations
		if (requestDto != null && requestDto.getPersonal() != null) {
			processEmployeeEducations(requestDto, employee);
		}

		// Skills
		if (requestDto != null && requestDto.getPersonal() != null) {
			processEmployeeSkills(requestDto.getPersonal(), employee);
		}

		// Teams
		if (requestDto != null && requestDto.getEmployment() != null) {
			processEmployeeTeams(requestDto.getEmployment(), employee);
		}

		// Managers
		if (requestDto != null && requestDto.getEmployment() != null) {
			processEmployeeManagers(requestDto.getEmployment(), employee);
		}

		if (requestDto != null && requestDto.getEmployment() != null
				&& requestDto.getEmployment().getEmploymentDetails() != null) {
			processRequestAuthorizer(requestDto.getEmployment().getEmploymentDetails(), employee);
		}

		// Emergency Contacts
		processEmergencyContacts(requestDto, employee);

		// Probation Period
		if (requestDto != null && requestDto.getEmployment() != null) {
			processEmployeeProbationPeriod(requestDto, employee);
		}

		if (requestDto != null) {
			CommonModuleUtils.setIfRequestValid(requestDto.getSystemPermissions(),
					() -> rolesService.assignRolesToEmployee(requestDto.getSystemPermissions(), employee),
					employee::setEmployeeRole);
		}

		if (employee.getAccountStatus() == null) {
			employee.setAccountStatus(AccountStatus.PENDING);
		}

		return employee;
	}

	private void processBusinessUnit(CreateEmployeeRequestDto requestDto, Employee employee) {
		Long businessUnitId = requestDto.getEmployment().getEmploymentDetails().getBusinessUnitId();
		if (businessUnitId == null) {
			return;
		}

		Set<String> userRoles = userService.getCurrentUserRoles();
		boolean canModifyBusinessUnit = PeopleUtil.isSuperAdminOrPeopleAdmin(userRoles);
		if (!canModifyBusinessUnit) {
			return;
		}

		employee.setBusinessUnit(businessUnitDao.findById(businessUnitId)
			.orElseThrow(
					() -> new EntityNotFoundException(CommonMessageConstant.COMMON_ERROR_BUSINESS_UNIT_NOT_FOUND)));
	}

	private void processRequestAuthorizer(EmployeeEmploymentBasicDetailsDto employmentDetails, Employee employee) {
		EmployeeEmploymentBasicDetailsManagerDetailsDto requestAuthorizer = employmentDetails.getRequestAuthorizer();
		EmployeeEmploymentBasicDetailsManagerDetailsDto primarySupervisor = employmentDetails.getPrimarySupervisor();
		boolean isPrimarySupervisorRemoved = primarySupervisor != null
				&& (primarySupervisor.getEmployeeId() == null || primarySupervisor.getEmployeeId() <= 0);

		if (isPrimarySupervisorRemoved || (requestAuthorizer != null && requestAuthorizer.getEmployeeId() == null)) {
			employee.setRequestAuthorizer(null);
			return;
		}

		if (requestAuthorizer == null) {
			return;
		}

		employee.setRequestAuthorizer(employeeDao.getReferenceById(requestAuthorizer.getEmployeeId()));
	}

	private void processPayrollIdAndTin(CreateEmployeeRequestDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmployment() == null
				|| requestDto.getEmployment().getIdentificationAndDiversityDetails() == null || employee == null) {
			return;
		}

		Set<String> userRoles = userService.getCurrentUserRoles();
		boolean canModifyAdminOnlyIdentifiers = PeopleUtil.isSuperAdminOrPeopleAdmin(userRoles);
		if (!canModifyAdminOnlyIdentifiers) {
			return;
		}

		EmployeeEmploymentIdentificationAndDiversityDetailsDto identificationDetails = requestDto.getEmployment()
			.getIdentificationAndDiversityDetails();

		String payrollId = identificationDetails.getPayrollId();
		if (payrollId != null) {
			employee.setPayrollId(payrollId.isBlank() ? null : payrollId.trim());
		}

		String tin = identificationDetails.getTin();
		if (tin != null) {
			employee.setTin(tin.isBlank() ? null : tin.trim());
		}
	}

	private User createUserEntity(User user, CreateEmployeeRequestDto requestDto, String tempPassword) {
		if (requestDto.getEmployment() != null && requestDto.getEmployment().getEmploymentDetails() != null) {
			String email = requestDto.getEmployment().getEmploymentDetails().getEmail();
			if (email != null && !email.isEmpty()) {
				enterpriseValidations(email);
			}
		}

		if (user.getUserId() != null) {
			CommonModuleUtils.setIfExists(() -> createNotificationSettings(requestDto.getSystemPermissions(), user),
					user::setSettings);

			if (user.getEmployee().getAccountStatus() == AccountStatus.PENDING && requestDto.getEmployment() != null
					&& requestDto.getEmployment().getEmploymentDetails() != null
					&& requestDto.getEmployment().getEmploymentDetails().getEmail() != null
					&& !requestDto.getEmployment().getEmploymentDetails().getEmail().isEmpty()) {
				resendInvitationEmail(requestDto, user, tempPassword);
			}

			return user;
		}

		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getEmail(),
				user::setEmail);

		LoginMethod loginMethod = userDao.findById(1L).map(User::getLoginMethod).orElse(LoginMethod.CREDENTIALS);

		if (loginMethod == LoginMethod.CREDENTIALS) {
			String encodedTempPassword = passwordEncoder.encode(tempPassword);
			AuthUtil.issueTempPassword(user, encodedTempPassword);
		}
		else if (loginMethod == LoginMethod.GOOGLE) {
			user.setIsPasswordChangedForTheFirstTime(true);
		}

		CommonModuleUtils.setIfExists(() -> createNotificationSettings(requestDto.getSystemPermissions(), user),
				user::setSettings);

		user.setLoginMethod(loginMethod);
		user.setIsActive(true);

		return user;
	}

	private void resendInvitationEmail(CreateEmployeeRequestDto requestDto, User user, String tempPassword) {
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getEmploymentDetails().getEmail(),
				user::setEmail);

		String issuedPassword = null;
		LoginMethod loginMethod = userDao.findById(1L).map(User::getLoginMethod).orElse(LoginMethod.CREDENTIALS);
		if (loginMethod == LoginMethod.CREDENTIALS) {
			issuedPassword = tempPassword;
			AuthUtil.issueTempPassword(user, passwordEncoder.encode(tempPassword));
		}

		peopleEmailService.sendUserInvitationEmail(user, issuedPassword);

	}

	private EmployeePersonalInfo processEmployeePersonalInfo(CreateEmployeeRequestDto requestDto, Employee employee) {
		EmployeePersonalInfo personalInfo = employee.getPersonalInfo();
		if (personalInfo == null) {
			personalInfo = new EmployeePersonalInfo();
		}

		// General information
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getDateOfBirth(),
				personalInfo::setBirthDate);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getNationality(),
				personalInfo::setNationality);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getNin(), personalInfo::setNin);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getPassportNumber(),
				personalInfo::setPassportNo);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getGeneral().getMaritalStatus(),
				personalInfo::setMaritalStatus);

		// Contact information
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getCity(), personalInfo::setCity);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getState(), personalInfo::setState);
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getContact().getPostalCode(),
				personalInfo::setPostalCode);

		// Health information
		CommonModuleUtils.setIfExists(() -> requestDto.getPersonal().getHealthAndOther().getBloodGroup(),
				personalInfo::setBloodGroup);

		// Identification and diversity
		CommonModuleUtils.setIfExists(() -> requestDto.getEmployment().getIdentificationAndDiversityDetails().getSsn(),
				personalInfo::setSsn);
		CommonModuleUtils.setIfExists(
				() -> requestDto.getEmployment().getIdentificationAndDiversityDetails().getEthnicity(),
				personalInfo::setEthnicity);

		// Social media details
		JsonNode oldSocialMediaNode = personalInfo.getSocialMediaDetails();
		EmployeePersonalSocialMediaDetailsDto socialMedia = Optional.ofNullable(oldSocialMediaNode)
			.map(node -> CommonModuleUtils.jsonNodeToValue(node, EmployeePersonalSocialMediaDetailsDto.class, mapper))
			.orElseGet(EmployeePersonalSocialMediaDetailsDto::new);

		var requestSocialMedia = Optional.ofNullable(requestDto.getPersonal())
			.map(EmployeePersonalDetailsDto::getSocialMedia)
			.orElse(null);

		if (requestSocialMedia != null) {
			CommonModuleUtils.setIfExists(requestSocialMedia::getLinkedIn, socialMedia::setLinkedIn);
			CommonModuleUtils.setIfExists(requestSocialMedia::getFacebook, socialMedia::setFacebook);
			CommonModuleUtils.setIfExists(requestSocialMedia::getInstagram, socialMedia::setInstagram);
			CommonModuleUtils.setIfExists(requestSocialMedia::getX, socialMedia::setX);
		}

		personalInfo.setSocialMediaDetails(mapper.valueToTree(socialMedia));

		// Extra Info
		EmployeeExtraInfoDto extraInfo = Optional.of(employee)
			.map(Employee::getPersonalInfo)
			.map(EmployeePersonalInfo::getExtraInfo)
			.map(node -> CommonModuleUtils.jsonNodeToValue(node, EmployeeExtraInfoDto.class, mapper))
			.orElseGet(EmployeeExtraInfoDto::new);

		if (requestDto.getPersonal() != null && requestDto.getPersonal().getHealthAndOther() != null) {
			var healthAndOther = requestDto.getPersonal().getHealthAndOther();
			CommonModuleUtils.setIfExists(healthAndOther::getAllergies, extraInfo::setAllergies);
			CommonModuleUtils.setIfExists(healthAndOther::getTShirtSize, extraInfo::setTShirtSize);
			CommonModuleUtils.setIfExists(healthAndOther::getDietaryRestrictions, extraInfo::setDietaryRestrictions);
		}

		CommonModuleUtils.setIfExists(() -> mapper.valueToTree(extraInfo), personalInfo::setExtraInfo);

		// Previous employment
		CommonModuleUtils.setIfExists(() -> mapper.valueToTree(requestDto.getEmployment().getPreviousEmployment()),
				personalInfo::setPreviousEmploymentDetails);

		personalInfo.setEmployee(employee);
		return personalInfo;
	}

	private void processEmployeeFamilies(EmployeePersonalDetailsDto personal, Employee employee) {
		if (personal == null || employee == null || personal.getFamily() == null) {
			return;
		}

		if (employee.getEmployeeFamilies() == null) {
			employee.setEmployeeFamilies(new ArrayList<>());
		}

		if (personal.getFamily().isEmpty()) {
			employee.getEmployeeFamilies().clear();
			return;
		}

		if (employee.getEmployeeId() != null && !employee.getEmployeeFamilies().isEmpty()) {
			Set<Long> requestFamilyIds = personal.getFamily()
				.stream()
				.map(EmployeePersonalFamilyDetailsDto::getFamilyId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

			employee.getEmployeeFamilies()
				.removeIf(family -> family.getFamilyId() != null && !requestFamilyIds.contains(family.getFamilyId()));
		}

		Map<Long, EmployeeFamily> existingFamilyMap = employee.getEmployeeFamilies()
			.stream()
			.filter(family -> family.getFamilyId() != null)
			.collect(Collectors.toMap(EmployeeFamily::getFamilyId, family -> family));

		List<EmployeeFamily> result = personal.getFamily().stream().map(dto -> {
			EmployeeFamily family = existingFamilyMap.containsKey(dto.getFamilyId())
					? existingFamilyMap.get(dto.getFamilyId()) : new EmployeeFamily();

			family.setEmployee(employee);
			CommonModuleUtils.setIfNotNull(dto.getFirstName(), family::setFirstName);
			CommonModuleUtils.setIfNotNull(dto.getLastName(), family::setLastName);
			CommonModuleUtils.setIfNotNull(dto.getGender(), family::setGender);
			CommonModuleUtils.setIfNotNull(dto.getRelationship(), family::setFamilyRelationship);
			CommonModuleUtils.setIfNotNull(dto.getDateOfBirth(), family::setBirthDate);
			CommonModuleUtils.setIfNotNull(dto.getParentName(), family::setParentName);

			return family;
		}).toList();

		employee.getEmployeeFamilies().clear();
		employee.getEmployeeFamilies().addAll(result);
	}

	private void processEmployeeEducations(CreateEmployeeRequestDto requestDto, Employee employee) {
		List<EmployeePersonalEducationalDetailsDto> educationalDtos = CommonModuleUtils
			.safeGet(() -> requestDto.getPersonal().getEducational());

		if (educationalDtos == null || employee == null) {
			return;
		}

		if (employee.getEmployeeEducations() == null) {
			employee.setEmployeeEducations(new ArrayList<>());
		}

		if (educationalDtos.isEmpty()) {
			employee.getEmployeeEducations().clear();
			return;
		}

		if (employee.getEmployeeId() != null && !employee.getEmployeeEducations().isEmpty()) {
			Set<Long> requestEducationIds = educationalDtos.stream()
				.map(EmployeePersonalEducationalDetailsDto::getEducationId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

			employee.getEmployeeEducations()
				.removeIf(education -> education.getEducationId() != null
						&& !requestEducationIds.contains(education.getEducationId()));
		}

		Map<Long, EmployeeEducation> existingEducationMap = employee.getEmployeeEducations()
			.stream()
			.filter(education -> education.getEducationId() != null)
			.collect(Collectors.toMap(EmployeeEducation::getEducationId, education -> education));

		List<EmployeeEducation> result = educationalDtos.stream().map(dto -> {
			EmployeeEducation education = existingEducationMap.containsKey(dto.getEducationId())
					? existingEducationMap.get(dto.getEducationId()) : new EmployeeEducation();

			education.setEmployee(employee);
			CommonModuleUtils.setIfExists(dto::getInstitutionName, education::setInstitution);
			CommonModuleUtils.setIfExists(dto::getDegree, education::setDegree);
			CommonModuleUtils.setIfExists(dto::getMajor, education::setSpecialization);
			CommonModuleUtils.setIfExists(dto::getStartDate, education::setStartDate);
			CommonModuleUtils.setIfExists(dto::getEndDate, education::setEndDate);

			return education;
		}).toList();

		employee.getEmployeeEducations().clear();
		employee.getEmployeeEducations().addAll(result);
	}

	private void processEmployeeTeams(EmployeeEmploymentDetailsDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmploymentDetails() == null || employee == null) {
			return;
		}

		if (employee.getEmployeeTeams() == null) {
			employee.setEmployeeTeams(new HashSet<>());
		}

		Long[] teamIds = requestDto.getEmploymentDetails().getTeamIds();

		if (teamIds != null && teamIds.length == 0) {
			employee.getEmployeeTeams().clear();
			return;
		}

		if (teamIds == null) {
			return;
		}

		if (employee.getEmployeeId() != null && !employee.getEmployeeTeams().isEmpty()) {
			Set<Long> requestTeamIds = Arrays.stream(teamIds).collect(Collectors.toSet());

			employee.getEmployeeTeams()
				.removeIf(et -> et.getTeam() != null && !requestTeamIds.contains(et.getTeam().getTeamId()));
		}

		Set<Long> existingTeamIds = employee.getEmployeeTeams()
			.stream()
			.map(employeeTeam -> employeeTeam.getTeam() != null ? employeeTeam.getTeam().getTeamId() : null)
			.filter(Objects::nonNull)
			.collect(Collectors.toSet());

		Set<EmployeeTeam> result = Arrays.stream(teamIds).map(teamId -> {
			Team team = teamDao.findByTeamId(teamId);

			EmployeeTeam employeeTeam = existingTeamIds.contains(teamId) ? employee.getEmployeeTeams()
				.stream()
				.filter(et -> et.getTeam() != null && et.getTeam().getTeamId().equals(teamId))
				.findFirst()
				.orElse(new EmployeeTeam()) : new EmployeeTeam();

			employeeTeam.setTeam(team);
			employeeTeam.setIsSupervisor(false);
			employeeTeam.setEmployee(employee);

			return employeeTeam;
		}).collect(Collectors.toSet());

		employee.getEmployeeTeams().clear();
		employee.getEmployeeTeams().addAll(result);
	}

	private void processEmployeeSkills(EmployeePersonalDetailsDto requestDto, Employee employee) {
		if (requestDto == null || employee == null) {
			return;
		}

		EmployeeSkillUpdateDto skillUpdates = requestDto.getSkillUpdates();

		if (skillUpdates == null) {
			return;
		}

		if (employee.getEmployeeSkills() == null) {
			employee.setEmployeeSkills(new HashSet<>());
		}

		removeEmployeeSkills(employee, skillUpdates.getRemove());
		addEmployeeSkills(employee, skillUpdates.getAdd());
	}

	private void removeEmployeeSkills(Employee employee, List<EmployeeSkillDto> skillsToRemove) {
		if (skillsToRemove == null || skillsToRemove.isEmpty()) {
			return;
		}

		for (EmployeeSkillDto skillDto : skillsToRemove) {
			employee.getEmployeeSkills()
				.removeIf(es -> es.getSkillType() == skillDto.getSkillType()
						&& es.getSkillId().equals(skillDto.getSkillId()));
		}
	}

	private void addEmployeeSkills(Employee employee, List<EmployeeSkillDto> skillsToAdd) {
		if (skillsToAdd == null || skillsToAdd.isEmpty()) {
			return;
		}

		for (EmployeeSkillDto skillDto : skillsToAdd) {
			EmployeeSkillType skillType = skillDto.getSkillType();
			Long skillId = skillDto.getSkillId();

			boolean alreadyExists = employee.getEmployeeSkills()
				.stream()
				.anyMatch(es -> es.getSkillType() == skillType && skillId.equals(es.getSkillId()));

			if (!alreadyExists) {
				EmployeeSkill employeeSkill = new EmployeeSkill();

				employeeSkill.setEmployee(employee);
				employeeSkill.setSkillType(skillType);
				employeeSkill.setSkillId(skillId);

				employee.getEmployeeSkills().add(employeeSkill);
			}
		}
	}

	private void processEmployeeManagers(EmployeeEmploymentDetailsDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmploymentDetails() == null || employee == null) {
			return;
		}

		EmployeeEmploymentBasicDetailsManagerDetailsDto primarySupervisor = requestDto.getEmploymentDetails()
			.getPrimarySupervisor();
		List<EmployeeEmploymentBasicDetailsManagerDetailsDto> otherSupervisors = requestDto.getEmploymentDetails()
			.getOtherSupervisors();

		if (primarySupervisor == null && otherSupervisors == null) {
			return;
		}

		if (employee.getEmployeeManagers() == null) {
			employee.setEmployeeManagers(new HashSet<>());
		}

		Set<EmployeeManager> result = new HashSet<>();
		Set<EmployeeManager> existingManagers = new HashSet<>(employee.getEmployeeManagers());

		Map<Long, EmployeeManager> existingManagerMap = existingManagers.stream()
			.collect(Collectors.toMap(em -> em.getManager().getEmployeeId(), em -> em,
					(existing, replacement) -> existing));

		Set<Long> requestedSupervisorIds = new HashSet<>();

		if (primarySupervisor != null && primarySupervisor.getEmployeeId() != null
				&& primarySupervisor.getEmployeeId() > 0) {
			Long primaryId = primarySupervisor.getEmployeeId();
			requestedSupervisorIds.add(primaryId);

			EmployeeManager existingManager = existingManagerMap.get(primaryId);
			if (existingManager != null) {
				existingManager.setManagerType(ManagerType.PRIMARY);
				existingManager.setIsPrimaryManager(true);
				result.add(existingManager);
			}
			else {
				Employee manager = employeeDao.findEmployeeByEmployeeId(primaryId);
				if (manager != null) {
					result.add(createEmployeeManager(employee, manager, ManagerType.PRIMARY, true));
				}
			}
		}
		else {
			if (primarySupervisor == null) {
				existingManagers.stream()
					.filter(em -> em.getManagerType() == ManagerType.PRIMARY)
					.findFirst()
					.ifPresent(em -> {
						requestedSupervisorIds.add(em.getManager().getEmployeeId());
						result.add(em);
					});
			}
		}

		if (otherSupervisors != null) {
			otherSupervisors.stream()
				.map(EmployeeEmploymentBasicDetailsManagerDetailsDto::getEmployeeId)
				.filter(Objects::nonNull)
				.filter(id -> id > 0)
				.filter(id -> !requestedSupervisorIds.contains(id))
				.forEach(secondaryId -> {
					requestedSupervisorIds.add(secondaryId);
					EmployeeManager existingManager = existingManagerMap.get(secondaryId);

					if (existingManager != null) {
						existingManager.setManagerType(ManagerType.SECONDARY);
						existingManager.setIsPrimaryManager(false);
						result.add(existingManager);
					}
					else {
						Employee manager = employeeDao.findEmployeeByEmployeeId(secondaryId);
						if (manager != null) {
							result.add(createEmployeeManager(employee, manager, ManagerType.SECONDARY, false));
						}
					}
				});
		}
		else {
			existingManagers.stream()
				.filter(em -> em.getManagerType() == ManagerType.SECONDARY)
				.filter(em -> !requestedSupervisorIds.contains(em.getManager().getEmployeeId()))
				.forEach(result::add);
		}

		employee.getEmployeeManagers().clear();
		employee.getEmployeeManagers().addAll(result);
	}

	private EmployeeManager createEmployeeManager(Employee employee, Employee manager, ManagerType type,
			boolean isPrimary) {
		EmployeeManager employeeManager = new EmployeeManager();
		employeeManager.setEmployee(employee);
		employeeManager.setManager(manager);
		employeeManager.setManagerType(type);
		employeeManager.setIsPrimaryManager(isPrimary);
		return employeeManager;
	}

	private void processEmergencyContacts(CreateEmployeeRequestDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmergency() == null || employee == null) {
			return;
		}

		if (employee.getEmployeeEmergencies() == null) {
			employee.setEmployeeEmergencies(new ArrayList<>());
		}

		updateEmergencyContact(employee, requestDto.getEmergency().getPrimaryEmergencyContact(), true);
		updateEmergencyContact(employee, requestDto.getEmergency().getSecondaryEmergencyContact(), false);
	}

	private void updateEmergencyContact(Employee employee, EmployeeEmergencyContactDetailsDto contactDto,
			boolean isPrimary) {
		if (contactDto == null) {
			return;
		}

		EmployeeEmergency emergencyContact = employee.getEmployeeEmergencies()
			.stream()
			.filter(contact -> Boolean.valueOf(isPrimary).equals(contact.getIsPrimary()))
			.findFirst()
			.orElse(null);

		if (emergencyContact == null && isPrimary && !employee.getEmployeeEmergencies().isEmpty()) {
			emergencyContact = employee.getEmployeeEmergencies().getFirst();
			emergencyContact.setIsPrimary(true);
		}

		if (emergencyContact == null) {
			emergencyContact = new EmployeeEmergency();
			emergencyContact.setEmployee(employee);
			emergencyContact.setIsPrimary(isPrimary);
			employee.getEmployeeEmergencies().add(emergencyContact);
		}

		CommonModuleUtils.setIfExists(contactDto::getName, emergencyContact::setName);
		CommonModuleUtils.setIfExists(contactDto::getRelationship, emergencyContact::setEmergencyRelationship);
		CommonModuleUtils.setIfExists(contactDto::getContactNo, emergencyContact::setContactNo);
	}

	private void processEmployeeVisas(CreateEmployeeRequestDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmployment() == null
				|| requestDto.getEmployment().getVisaDetails() == null || employee == null) {
			return;
		}

		if (employee.getEmployeeVisas() == null) {
			employee.setEmployeeVisas(new ArrayList<>());
		}

		if (requestDto.getEmployment().getVisaDetails().isEmpty()) {
			employee.getEmployeeVisas().clear();
			return;
		}

		if (employee.getEmployeeId() != null && !employee.getEmployeeVisas().isEmpty()) {
			Set<Long> requestVisaIds = requestDto.getEmployment()
				.getVisaDetails()
				.stream()
				.map(EmployeeEmploymentVisaDetailsDto::getVisaId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

			employee.getEmployeeVisas()
				.removeIf(visa -> visa.getVisaId() != null && !requestVisaIds.contains(visa.getVisaId()));
		}

		Map<Long, EmployeeVisa> existingVisaMap = employee.getEmployeeVisas()
			.stream()
			.filter(visa -> visa.getVisaId() != null)
			.collect(Collectors.toMap(EmployeeVisa::getVisaId, visa -> visa));

		List<EmployeeVisa> result = requestDto.getEmployment().getVisaDetails().stream().map(dto -> {
			EmployeeVisa visa = existingVisaMap.containsKey(dto.getVisaId()) ? existingVisaMap.get(dto.getVisaId())
					: new EmployeeVisa();

			visa.setEmployee(employee);
			CommonModuleUtils.setIfExists(dto::getVisaType, visa::setVisaType);
			CommonModuleUtils.setIfExists(dto::getIssuingCountry, visa::setIssuingCountry);
			CommonModuleUtils.setIfExists(dto::getIssuedDate, visa::setIssuedDate);
			CommonModuleUtils.setIfExists(dto::getExpiryDate, visa::setExpirationDate);

			return visa;
		}).toList();

		employee.getEmployeeVisas().clear();
		employee.getEmployeeVisas().addAll(result);
	}

	private void processEmployeeProbationPeriod(CreateEmployeeRequestDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmployment() == null
				|| requestDto.getEmployment().getEmploymentDetails() == null || employee == null) {
			return;
		}

		EmployeeEmploymentBasicDetailsDto employmentDetails = requestDto.getEmployment().getEmploymentDetails();

		if (employee.getEmployeePeriods() == null) {
			employee.setEmployeePeriods(new HashSet<>());
		}

		if (employmentDetails.getProbationStartDate() == null && employmentDetails.getProbationEndDate() == null) {
			return;
		}

		EmployeePeriod period = employee.getEmployeePeriods()
			.stream()
			.filter(p -> Boolean.TRUE.equals(p.getIsActive()))
			.findFirst()
			.orElse(new EmployeePeriod());

		period.setEmployee(employee);
		CommonModuleUtils.setIfExists(employmentDetails::getProbationStartDate, period::setStartDate);
		CommonModuleUtils.setIfExists(employmentDetails::getProbationEndDate, period::setEndDate);
		period.setIsActive(true);

		employee.getEmployeePeriods().clear();
		employee.getEmployeePeriods().add(period);
	}

	private void processCareerProgressions(CreateEmployeeRequestDto requestDto, Employee employee) {
		if (requestDto == null || requestDto.getEmployment() == null
				|| requestDto.getEmployment().getCareerProgression() == null || employee == null) {
			return;
		}

		if (employee.getEmployeeProgressions() == null) {
			employee.setEmployeeProgressions(new ArrayList<>());
		}

		if (requestDto.getEmployment().getCareerProgression().isEmpty()) {
			if (!employee.getEmployeeProgressions().isEmpty()) {
				employee.getEmployeeProgressions().clear();
				employee.setEmploymentType(null);
				employee.setJobFamily(null);
				employee.setJobTitle(null);
			}
			return;
		}

		if (employee.getEmployeeId() != null && !employee.getEmployeeProgressions().isEmpty()) {
			Set<Long> requestProgressionIds = requestDto.getEmployment()
				.getCareerProgression()
				.stream()
				.map(EmployeeEmploymentCareerProgressionDetailsDto::getProgressionId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

			employee.getEmployeeProgressions()
				.removeIf(progression -> progression.getProgressionId() != null
						&& !requestProgressionIds.contains(progression.getProgressionId()));
		}

		Map<Long, EmployeeProgression> existingProgressionMap = employee.getEmployeeProgressions()
			.stream()
			.filter(progression -> progression.getProgressionId() != null)
			.collect(Collectors.toMap(EmployeeProgression::getProgressionId, progression -> progression));

		List<EmployeeProgression> result = requestDto.getEmployment().getCareerProgression().stream().map(dto -> {
			EmployeeProgression progression = existingProgressionMap.containsKey(dto.getProgressionId())
					? existingProgressionMap.get(dto.getProgressionId()) : new EmployeeProgression();

			progression.setEmployee(employee);
			CommonModuleUtils.setIfExists(dto::getEmploymentType, progression::setEmploymentType);
			CommonModuleUtils.setIfExists(dto::getJobFamilyId, progression::setJobFamilyId);
			CommonModuleUtils.setIfExists(dto::getJobTitleId, progression::setJobTitleId);
			CommonModuleUtils.setIfExists(dto::getStartDate, progression::setStartDate);
			CommonModuleUtils.setIfExists(dto::getEndDate, progression::setEndDate);
			CommonModuleUtils.setIfExists(dto::getIsCurrentEmployment, progression::setIsCurrent);

			return progression;
		}).toList();

		employee.getEmployeeProgressions().clear();
		employee.getEmployeeProgressions().addAll(result);

		employee.setEmploymentType(null);
		employee.setJobFamily(null);
		employee.setJobTitle(null);

		for (EmployeeEmploymentCareerProgressionDetailsDto dto : requestDto.getEmployment().getCareerProgression()) {
			if (Boolean.TRUE.equals(dto.getIsCurrentEmployment())) {
				employee.setEmploymentType(dto.getEmploymentType());

				if (dto.getJobFamilyId() != null) {
					employee.setJobFamily(jobFamilyDao.getJobFamilyById(dto.getJobFamilyId()));
				}

				if (dto.getJobTitleId() != null) {
					employee.setJobTitle(jobTitleDao.getJobTitleById(dto.getJobTitleId()));
				}
			}
		}
	}

	private ResponseEntityDto processCreateEmployeeResponse(User user, String tempPassword) {
		Employee employee = user.getEmployee();
		CreateEmployeeResponseDto responseDto = peopleMapper.employeeToCreateEmployeeResponseDto(employee);

		if (user.getLoginMethod() == LoginMethod.CREDENTIALS && isCredentialSharingOnCreateEnabled()) {
			EmployeeCredentialsResponseDto credentials = new EmployeeCredentialsResponseDto();
			credentials.setEmail(employee.getUser() != null ? employee.getUser().getEmail() : null);
			credentials.setTempPassword(tempPassword);
			responseDto.setEmployeeCredentials(credentials);
		}

		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto getEmployees(EmployeeFilterDto employeeFilterDto) {
		log.info("getEmployees: execution started");
		int pageSize = employeeFilterDto.getSize();

		boolean isExport = employeeFilterDto.getIsExport();
		if (isExport) {
			pageSize = (int) employeeDao.count();
		}

		Pageable pageable = PageRequest.of(employeeFilterDto.getPage(), pageSize,
				Sort.by(employeeFilterDto.getSortOrder(), employeeFilterDto.getSortKey().toString()));

		Page<Employee> employees = employeeDao.findEmployees(employeeFilterDto, pageable);
		PageDto pageDto = pageTransformer.transform(employees);

		List<Long> employeeIds = employees.stream().map(Employee::getEmployeeId).toList();
		List<EmployeeTeamDto> teamList = employeeDao.findTeamsByEmployees(employeeIds);

		if (!isExport) {
			pageDto.setItems(fetchEmployeeSearchData(employees));

			log.info("getEmployees: Successfully executed");
			return new ResponseEntityDto(false, pageDto);
		}
		else {
			List<EmployeeDataExportResponseDto> responseDtos = exportEmployeeData(employees, teamList, employeeIds);
			log.info("getEmployees: Successfully finished returning {} employees on exportEmployeeData",
					responseDtos.size());
			return new ResponseEntityDto(false, responseDtos);
		}
	}

	@Override
	public ResponseEntityDto exportEmployees(EmployeeExportFilterDto employeeExportFilterDto) {
		User currentUser = userService.getCurrentUser();
		log.info("exportEmployees: execution started by user: {}", currentUser.getUserId());

		List<Employee> employees = employeeDao.findEmployeesForExport(employeeExportFilterDto);

		List<Long> employeeIds = employees.stream().map(Employee::getEmployeeId).toList();
		List<EmployeeTeamDto> teamList = employeeDao.findTeamsByEmployees(employeeIds);

		List<EmployeeDataExportDto> responseDtos = employeeExportMapperService.mapToExportDtos(employees, teamList,
				employeeIds);
		log.info("exportEmployees: Successfully finished returning {} employees on exportEmployeeData",
				responseDtos.size());

		return new ResponseEntityDto(false, responseDtos);
	}

	@Override
	@Transactional
	public ResponseEntityDto getCurrentEmployee() {
		User user = userService.getCurrentUser();
		Optional<Employee> employee = employeeDao.findById(user.getUserId());
		if (employee.isEmpty()) {
			throw new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND);
		}

		CurrentEmployeeResponseDto currentEmployeeResponseDto = peopleMapper
			.employeeToCurrentEmployeeResponseDto(employee.get());
		currentEmployeeResponseDto.setSkills(employeeSkillService.getEmployeeSkills(employee.get().getEmployeeId()));
		List<EmployeePeriod> period = employeePeriodDao.findEmployeePeriodByEmployee_EmployeeId(
				employee.get().getEmployeeId(), Sort.by(Sort.Direction.DESC, EmployeePeriodSort.ID.getSortField()));

		if (employee.get().getEmployeeRole() != null) {
			currentEmployeeResponseDto
				.setEmployeeRole(peopleMapper.employeeRoleToEmployeeRoleResponseDto(employee.get().getEmployeeRole()));
		}

		if (!period.isEmpty()) {
			EmployeePeriodResponseDto periodResponseDto = peopleMapper
				.employeePeriodToEmployeePeriodResponseDto(period.getFirst());
			currentEmployeeResponseDto.setPeriodResponseDto(periodResponseDto);
		}

		currentEmployeeResponseDto.setIsTimeClockEnabled(isTimeClockEnabled(employee.get()));

		applyRoleBasedRestrictionsToDetailedDto(currentEmployeeResponseDto);

		return new ResponseEntityDto(false, currentEmployeeResponseDto);
	}

	@Override
	public ResponseEntityDto addBulkEmployees(List<EmployeeBulkDto> employeeBulkDtoList) {
		List<EmployeeBulkDto> validEmployeeBulkDtoList = getValidEmployeeBulkDtoList(employeeBulkDtoList);
		User currentUser = userService.getCurrentUser();
		log.info("addEmployeeBulk: execution started by user: {}", currentUser.getUserId());

		ExecutorService executorService = Executors.newFixedThreadPool(6);
		List<EmployeeBulkResponseDto> results = Collections.synchronizedList(new ArrayList<>());
		AtomicReference<ResponseEntityDto> outValues = new AtomicReference<>(new ResponseEntityDto());

		List<CompletableFuture<Void>> tasks = createEmployeeTasks(validEmployeeBulkDtoList, executorService, results);
		waitForTaskCompletion(tasks, executorService);

		asyncEmailServiceImpl.sendEmailsInBackground(results);

		List<EmployeeBulkDto> overflowedEmployeeBulkDtoList = getOverFlowedEmployeeBulkDtoList(employeeBulkDtoList,
				validEmployeeBulkDtoList);

		List<EmployeeBulkResponseDto> totalResults = getTotalResultList(results, overflowedEmployeeBulkDtoList);

		int successCount = generateBulkErrorResponse(outValues, employeeBulkDtoList.size(), totalResults);
		if (successCount > 0) {
			updateSubscriptionQuantity(successCount, true);
		}

		addNewBulkUploadedEmployeeTimeLineRecords(totalResults);
		invalidateUserCache();
		invalidateUserAuthPicCache();

		return outValues.get();
	}

	@Override
	@Transactional
	public ResponseEntityDto getLoginPendingEmployeeCount() {
		User currentUser = userService.getCurrentUser();
		log.info("getLoginPendingEmployeeCount: execution started by user: {}", currentUser.getUserId());

		EmployeeCountDto employeeCount = employeeDao.getLoginPendingEmployeeCount();
		if (employeeCount == null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_LOGIN_PENDING_EMPLOYEES_NOT_FOUND);
		}

		return new ResponseEntityDto(false, employeeCount);
	}

	@Override
	@Transactional
	public ResponseEntityDto searchEmployeesByNameOrEmail(PermissionFilterDto permissionFilterDto) {
		log.info("searchEmployeesByNameOrEmail: execution started");

		if (permissionFilterDto.getLimit() != null && permissionFilterDto.getLimit() < 1) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_INVALID_SEARCH_LIMIT);
		}

		List<Employee> employees = employeeDao.findEmployeeByNameEmail(permissionFilterDto.getKeyword(),
				permissionFilterDto);
		List<EmployeeDetailedResponseDto> employeeResponseDtos = peopleMapper
			.employeeListToEmployeeDetailedResponseDtoList(employees);

		employeeResponseDtos.forEach(this::stripSensitiveFieldsForDirectoryListing);

		log.info("searchEmployeesByNameOrEmail: execution ended");
		return new ResponseEntityDto(false, employeeResponseDtos);
	}

	@Override
	@Transactional
	public ResponseEntityDto searchEmployeesByEmail(String email) {
		log.info("searchEmployeesByEmail: execution started");

		Validations.validateEmail(email);
		Boolean isValidEmail = (employeeDao.findEmployeeByEmail(email) != null);

		log.info("searchEmployeesByEmail: execution ended");
		return new ResponseEntityDto(false, isValidEmail);
	}

	@Override
	@Transactional
	public ResponseEntityDto getEmployeeByIdOrEmail(EmployeeDataValidationDto employeeDataValidationDto) {
		log.info("getEmployeeByIdOrEmail: execution started");

		String workEmailCheck = employeeDataValidationDto.getWorkEmail();
		String identificationNoCheck = employeeDataValidationDto.getIdentificationNo();
		Optional<User> newUser = userDao.findByEmail(workEmailCheck);
		List<Employee> newEmployees = employeeDao.findByIdentificationNo(identificationNoCheck);
		EmployeeDataValidationResponseDto employeeDataValidationResponseDto = new EmployeeDataValidationResponseDto();
		employeeDataValidationResponseDto.setIsWorkEmailExists(newUser.isPresent());
		employeeDataValidationResponseDto.setIsGuestUser(
				newUser
					.map(u -> u.getEmployee() != null && u.getEmployee().getEmployeeRole() != null
							&& u.getEmployee().getEmployeeRole().getPmRole() == Role.PM_GUEST_EMPLOYEE)
					.orElse(false));
		employeeDataValidationResponseDto.setIsTerminatedUser(newUser
			.map(u -> u.getEmployee() != null && u.getEmployee().getAccountStatus() == AccountStatus.TERMINATED)
			.orElse(false));
		String userDomain = workEmailCheck.substring(workEmailCheck.indexOf("@") + 1);
		List<String> mxProviderLabels = Validation.getMxProviderLabels(userDomain);
		employeeDataValidationResponseDto.setIsGoogleDomain(Validation.ssoTypeMatches(mxProviderLabels));
		employeeDataValidationResponseDto.setIsMicrosoftDomain(Validation.isMicrosoftDomain(mxProviderLabels));

		if (!newEmployees.isEmpty()) {
			employeeDataValidationResponseDto.setIsIdentificationNoExists(true);
		}

		log.info("getEmployeeByIdOrEmail: execution ended");
		return new ResponseEntityDto(false, employeeDataValidationResponseDto);
	}

	@Override
	public ResponseEntityDto checkPayrollIdExists(PayrollIdExistsCheckDto payrollIdExistsCheckDto) {
		PayrollIdExistsResponseDto responseDto = new PayrollIdExistsResponseDto();

		String payrollId = payrollIdExistsCheckDto.getPayrollId();
		if (payrollId != null && !payrollId.isBlank()) {
			boolean exists = employeeDao.existsByPayrollIdAndEmployeeIdNot(payrollId,
					payrollIdExistsCheckDto.getEmployeeId());
			responseDto.setIsPayrollIdExists(exists);
		}

		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	public ResponseEntityDto checkTinExists(TinExistsCheckDto tinExistsCheckDto) {
		TinExistsResponseDto responseDto = new TinExistsResponseDto();

		String tin = tinExistsCheckDto.getTin();
		if (tin != null && !tin.isBlank()) {
			boolean exists = employeeDao.existsByTinAndEmployeeIdNot(tin, tinExistsCheckDto.getEmployeeId());
			responseDto.setIsTinExists(exists);
		}
		else {
			responseDto.setIsTinExists(false);
		}

		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto terminateUser(Long userId) {
		log.info("terminateUser: execution started");

		updateUserStatus(userId, AccountStatus.TERMINATED, false);

		log.info("terminateUser: execution ended");
		return new ResponseEntityDto(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_SUCCESS_EMPLOYEE_TERMINATED),
				false);
	}

	@Override
	@Transactional
	public ResponseEntityDto reactivateTerminatedUser(Long userId) {
		log.info("reactivateTerminatedUser: execution started");

		Employee employee = employeeDao.findById(userId)
			.orElseThrow(() -> new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND));

		if (employee.getAccountStatus() != AccountStatus.TERMINATED) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_TERMINATED);
		}

		updateUserStatus(userId, AccountStatus.ACTIVE, false);

		log.info("reactivateTerminatedUser: execution ended");
		return new ResponseEntityDto(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_SUCCESS_EMPLOYEE_ACTIVATED),
				false);
	}

	@Override
	@Transactional
	public ResponseEntityDto deleteUser(Long userId) {
		log.info("deleteUser: execution started");

		updateUserStatus(userId, AccountStatus.DELETED, true);
		log.info("deleteUser: execution ended");

		return new ResponseEntityDto(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_SUCCESS_EMPLOYEE_DELETED),
				false);
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getSupervisedEmployeesAndTeams(Long userId) {
		log.info("getSupervisorRoles: execution started");

		Employee employee = employeeDao.findById(userId)
			.orElseThrow(() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND));

		List<EmployeeManager> primaryManagerRecords = employeeManagerDao
			.findByManagerAndManagerTypeAndEmployeeAccountStatusIn(employee, ManagerType.PRIMARY,
					List.of(AccountStatus.ACTIVE, AccountStatus.PENDING));

		List<EmployeeBasicDetailsResponseDto> supervisedEmployees = primaryManagerRecords.stream()
			.map(EmployeeManager::getEmployee)
			.map(peopleMapper::employeeToEmployeeBasicDetailsResponseDto)
			.toList();

		List<EmployeeTeam> supervisorTeamRecords = employeeTeamDao
			.findByEmployeeAndIsSupervisorTrueAndTeamIsActiveTrue(employee);

		List<TeamBasicDetailsResponseDto> supervisedTeams = supervisorTeamRecords.stream()
			.map(EmployeeTeam::getTeam)
			.map(peopleMapper::teamToTeamBasicDetailsResponseDto)
			.toList();

		SupervisorRolesResponseDto responseDto = new SupervisorRolesResponseDto();
		responseDto.setSupervisedEmployees(supervisedEmployees);
		responseDto.setSupervisedTeams(supervisedTeams);

		log.info("getSupervisorRoles: execution ended");

		return new ResponseEntityDto(false, responseDto);
	}

	@Override
	@Transactional
	public ResponseEntityDto reassignSupervisorsAndTerminateOrDeleteEmployee(Long userId,
			ReassignSupervisorsAndTerminateOrDeleteEmployeeRequestDto requestDto) {
		log.info("reassignSupervisorsAndTerminateOrDeleteEmployee: execution started");

		PeopleMessageConstant successMessage = reassignSupervisorsAndTerminateOrDeleteEmployeeCore(userId, requestDto);

		log.info("reassignSupervisorsAndTerminateOrDeleteEmployee: execution ended");
		return new ResponseEntityDto(messageUtil.getMessage(successMessage), false);
	}

	@Override
	@Transactional
	public ResponseEntityDto bulkReassignAndRemoveEmployees(BulkReassignAndRemoveEmployeesRequestDto requestDto) {
		PeopleMessageConstant successMessage = null;
		for (BulkReassignAndRemoveEmployeeItemDto employee : requestDto.getEmployees()) {
			ReassignSupervisorsAndTerminateOrDeleteEmployeeRequestDto itemRequestDto = new ReassignSupervisorsAndTerminateOrDeleteEmployeeRequestDto();
			itemRequestDto.setPrimarySupervisors(employee.getPrimarySupervisors());
			itemRequestDto.setTeamSupervisors(employee.getTeamSupervisors());
			itemRequestDto.setAction(requestDto.getAction());

			successMessage = reassignSupervisorsAndTerminateOrDeleteEmployeeCore(employee.getEmployeeId(),
					itemRequestDto);
		}

		return new ResponseEntityDto(messageUtil.getMessage(successMessage), false);
	}

	private PeopleMessageConstant reassignSupervisorsAndTerminateOrDeleteEmployeeCore(Long userId,
			ReassignSupervisorsAndTerminateOrDeleteEmployeeRequestDto requestDto) {
		if (requestDto.getAction() == null) {
			throw new ModuleException(
					PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_TERMINATION_OR_DELETION_ACTION_REQUIRED);
		}

		Employee currentSupervisor = employeeDao.findById(userId)
			.orElseThrow(() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND));

		if (requestDto.getPrimarySupervisors() != null) {
			requestDto.getPrimarySupervisors()
				.forEach(primarySupervisorTransferRequest -> processPrimaryManagerTransfer(currentSupervisor,
						primarySupervisorTransferRequest));
		}

		if (requestDto.getTeamSupervisors() != null) {
			requestDto.getTeamSupervisors()
				.forEach(teamSupervisorTransferRequest -> processTeamSupervisorTransfer(currentSupervisor,
						teamSupervisorTransferRequest));
		}

		switch (requestDto.getAction()) {
			case TERMINATE -> {
				updateUserStatus(userId, AccountStatus.TERMINATED, false);
				return PeopleMessageConstant.PEOPLE_SUCCESS_SUPERVISORS_REASSIGNED_AND_EMPLOYEE_TERMINATED;
			}
			case DELETE -> {
				updateUserStatus(userId, AccountStatus.DELETED, true);
				return PeopleMessageConstant.PEOPLE_SUCCESS_SUPERVISORS_REASSIGNED_AND_EMPLOYEE_DELETED;
			}
			default -> throw new ModuleException(
					PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_TERMINATION_OR_DELETION_ACTION_REQUIRED);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public ResponseEntityDto getTodayBirthdayNotifications() {
		log.info("getTodayBirthdayNotifications: execution started");

		SpecialNotificationConfig birthdayNotificationConfig = specialNotificationService
			.getSpecialNotificationConfig(SpecialNotificationType.BIRTHDAY);
		if (!Boolean.TRUE.equals(birthdayNotificationConfig.getIsTurnedOn())) {
			log.info("getTodayBirthdayNotifications: birthday notifications are turned off");
			return new ResponseEntityDto(false, new BirthdayNotificationResponseDto(null, List.of()));
		}

		Long currentEmployeeId = userService.getCurrentUser().getEmployee().getEmployeeId();
		LocalDate today = resolveBirthdayNotificationDate();
		LocalDate lastViewedDate = specialNotificationService
			.getLastViewedDate(currentEmployeeId, SpecialNotificationType.BIRTHDAY)
			.orElse(null);

		if (lastViewedDate != null && lastViewedDate.isEqual(today)) {
			log.info("getTodayBirthdayNotifications: execution ended");
			return new ResponseEntityDto(false, new BirthdayNotificationResponseDto(lastViewedDate, List.of()));
		}

		BirthdayNotificationScope birthdayNotificationScope = resolveBirthdayNotificationScope(
				birthdayNotificationConfig);
		List<Employee> employeesWithBirthdays = employeeDao.findEmployeeBirthdaysOnByViewerAndScope(today,
				currentEmployeeId, birthdayNotificationScope);

		if (employeesWithBirthdays.isEmpty()) {
			log.info("getTodayBirthdayNotifications: execution ended");
			return new ResponseEntityDto(false, new BirthdayNotificationResponseDto(lastViewedDate, List.of()));
		}

		List<EmployeeBirthdayResponseDto> response = peopleMapper
			.employeesToEmployeeBirthdayResponseDtos(employeesWithBirthdays);

		log.info("getTodayBirthdayNotifications: execution ended");
		return new ResponseEntityDto(false, new BirthdayNotificationResponseDto(lastViewedDate, response));
	}

	@Override
	@Transactional
	public ResponseEntityDto markTodayBirthdayNotificationsAsViewed() {
		log.info("markTodayBirthdayNotificationsAsViewed: execution started");

		LocalDate today = resolveBirthdayNotificationDate();

		SpecialNotificationConfig birthdayNotificationConfig = specialNotificationService
			.getSpecialNotificationConfig(SpecialNotificationType.BIRTHDAY);

		if (Boolean.TRUE.equals(birthdayNotificationConfig.getIsTurnedOn())) {
			Long currentEmployeeId = userService.getCurrentUser().getEmployee().getEmployeeId();
			specialNotificationService.markNotificationAsViewed(currentEmployeeId, SpecialNotificationType.BIRTHDAY,
					today);
		}

		log.info("markTodayBirthdayNotificationsAsViewed: execution ended");
		return new ResponseEntityDto(false, new BirthdayNotificationViewedResponseDto(today));
	}

	private BirthdayNotificationScope resolveBirthdayNotificationScope(
			SpecialNotificationConfig birthdayNotificationConfig) {
		if (Boolean.TRUE.equals(birthdayNotificationConfig.getIsOrganizationWide())) {
			return BirthdayNotificationScope.ORGANIZATION;
		}
		if (Boolean.TRUE.equals(birthdayNotificationConfig.getIsTeamWide())) {
			return BirthdayNotificationScope.TEAM;
		}
		return BirthdayNotificationScope.SELF;
	}

	private LocalDate resolveBirthdayNotificationDate() {
		return timeZoneService.currentOrganizationDate();
	}

	private void processPrimaryManagerTransfer(Employee currentPrimarySupervisor,
			PrimarySupervisorTransferDto primarySupervisorTransferRequest) {
		if (primarySupervisorTransferRequest.getEmployeeId() == null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_ID_CANNOT_NULL);
		}

		if (primarySupervisorTransferRequest.getNewPrimarySupervisorId() == null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_ID_CANNOT_NULL);
		}

		Employee employee = employeeDao.findById(primarySupervisorTransferRequest.getEmployeeId())
			.orElseThrow(() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND));
		Employee newPrimarySupervisor = employeeDao
			.findById(primarySupervisorTransferRequest.getNewPrimarySupervisorId())
			.orElseThrow(
					() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_NEW_SUPERVISOR_NOT_FOUND));

		if (newPrimarySupervisor.getEmployeeId().equals(employee.getEmployeeId())) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_SUPERVISOR_SELF_ASSIGN);
		}

		if (employeeManagerDao.existsByManagerAndEmployeeAndManagerTypeIn(newPrimarySupervisor, employee,
				Set.of(ManagerType.PRIMARY, ManagerType.SECONDARY))) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_SUPERVISOR_ALREADY_ASSIGNED);
		}

		EmployeeManager primarySupervisorRecord = employeeManagerDao
			.findByManagerAndEmployeeAndManagerType(currentPrimarySupervisor, employee, ManagerType.PRIMARY)
			.orElseThrow(() -> new ModuleException(
					PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_PRIMARY_SUPERVISOR_RECORD_NOT_FOUND));
		primarySupervisorRecord.setManager(newPrimarySupervisor);
		employeeManagerDao.save(primarySupervisorRecord);
	}

	private void processTeamSupervisorTransfer(Employee currentSupervisor,
			TeamSupervisorTransferDto teamSupervisorTransferRequest) {
		if (teamSupervisorTransferRequest.getTeamId() == null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TEAM_MEMBER_IDS_CANNOT_NULL);
		}

		if (teamSupervisorTransferRequest.getNewTeamSupervisorId() == null) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_ID_CANNOT_NULL);
		}

		Team team = teamDao.findById(teamSupervisorTransferRequest.getTeamId())
			.orElseThrow(() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TEAM_NOT_FOUND));
		Employee newSupervisor = employeeDao.findById(teamSupervisorTransferRequest.getNewTeamSupervisorId())
			.orElseThrow(
					() -> new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_NEW_SUPERVISOR_NOT_FOUND));

		if (newSupervisor.getEmployeeId().equals(currentSupervisor.getEmployeeId())) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_SUPERVISOR_SELF_ASSIGN);
		}

		EmployeeTeam currentSupervisorTeam = employeeTeamDao.findByTeamAndEmployee(team, currentSupervisor)
			.filter(record -> Boolean.TRUE.equals(record.getIsSupervisor()))
			.orElseThrow(() -> new ModuleException(
					PeopleMessageConstant.PEOPLE_ERROR_TRANSFER_TEAM_SUPERVISOR_RECORD_NOT_FOUND));

		currentSupervisorTeam.setIsSupervisor(false);
		employeeTeamDao.save(currentSupervisorTeam);

		employeeTeamDao.findByTeamAndEmployee(team, newSupervisor).ifPresentOrElse(existingRecord -> {
			existingRecord.setIsSupervisor(true);
			employeeTeamDao.save(existingRecord);
		}, () -> {
			EmployeeTeam newSupervisorTeam = new EmployeeTeam();
			newSupervisorTeam.setTeam(team);
			newSupervisorTeam.setEmployee(newSupervisor);
			newSupervisorTeam.setIsSupervisor(true);
			employeeTeamDao.save(newSupervisorTeam);
		});
	}

	@Override
	@Transactional
	public List<EmployeeManagerResponseDto> getCurrentEmployeeManagers() {
		User user = userService.getCurrentUser();

		List<EmployeeManager> employeeManagers = employeeManagerDao.findByEmployee(user.getEmployee());
		return employeeManagers.stream().map(employeeManager -> {
			EmployeeManagerResponseDto responseDto = new EmployeeManagerResponseDto();
			Employee manager = employeeManager.getManager();

			responseDto.setEmployeeId(manager.getEmployeeId());
			responseDto.setFirstName(manager.getFirstName());
			responseDto.setLastName(manager.getLastName());
			responseDto.setMiddleName(manager.getMiddleName());
			responseDto.setAuthPic(manager.getAuthPic());
			responseDto.setIsPrimaryManager(employeeManager.getIsPrimaryManager());
			responseDto.setManagerType(employeeManager.getManagerType());

			return responseDto;
		}).toList();
	}

	@Override
	public ResponseEntityDto updateNotificationSettings(
			NotificationSettingsPatchRequestDto notificationSettingsPatchRequestDto) {
		log.info("updateNotificationSettings: execution started");

		User currentUser = userService.getCurrentUser();
		Optional<User> optionalUser = userDao.findById(currentUser.getUserId());
		if (optionalUser.isEmpty()) {
			throw new ModuleException(CommonMessageConstant.COMMON_ERROR_USER_NOT_FOUND);
		}
		User user = optionalUser.get();

		UserSettings userSettings;
		if (user.getSettings() != null) {
			userSettings = user.getSettings();
		}
		else {
			userSettings = new UserSettings();
			userSettings.setUser(user);
			user.setSettings(userSettings);
		}

		ObjectNode notificationsObjectNode = mapper.createObjectNode();

		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST.getKey(),
				notificationSettingsPatchRequestDto.getIsLeaveRequestNotificationsEnabled());
		notificationsObjectNode.put(NotificationSettingsType.TIME_ENTRY.getKey(),
				notificationSettingsPatchRequestDto.getIsTimeEntryNotificationsEnabled());
		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST_NUDGE.getKey(),
				notificationSettingsPatchRequestDto.getIsLeaveRequestNudgeNotificationsEnabled());

		userSettings.setNotifications(notificationsObjectNode);
		user.setSettings(userSettings);

		userDao.save(user);

		log.info("updateNotificationSettings: execution ended");
		return new ResponseEntityDto(true, "Notification settings updated successfully");
	}

	@Override
	public ResponseEntityDto getNotificationSettings() {
		log.info("getNotificationSettings: execution started");

		User currentUser = userService.getCurrentUser();
		Optional<User> optionalUser = userDao.findById(currentUser.getUserId());
		if (optionalUser.isEmpty()) {
			throw new ModuleException(CommonMessageConstant.COMMON_ERROR_USER_NOT_FOUND);
		}

		UserSettings userSettings = currentUser.getSettings();
		NotificationSettingsResponseDto userSettingsResponseDto = new NotificationSettingsResponseDto();

		if (userSettings != null && userSettings.getNotifications() != null) {
			JsonNode notifications = userSettings.getNotifications();

			userSettingsResponseDto.setIsLeaveRequestNotificationsEnabled(
					notifications.has(NotificationSettingsType.LEAVE_REQUEST.getKey())
							&& notifications.get(NotificationSettingsType.LEAVE_REQUEST.getKey()).asBoolean());
			userSettingsResponseDto
				.setIsTimeEntryNotificationsEnabled(notifications.has(NotificationSettingsType.TIME_ENTRY.getKey())
						&& notifications.get(NotificationSettingsType.TIME_ENTRY.getKey()).asBoolean());
			userSettingsResponseDto.setIsLeaveRequestNudgeNotificationsEnabled(
					notifications.has(NotificationSettingsType.LEAVE_REQUEST_NUDGE.getKey())
							&& notifications.get(NotificationSettingsType.LEAVE_REQUEST_NUDGE.getKey()).asBoolean());
		}
		else {
			userSettingsResponseDto.setIsLeaveRequestNotificationsEnabled(false);
			userSettingsResponseDto.setIsTimeEntryNotificationsEnabled(false);
			userSettingsResponseDto.setIsLeaveRequestNudgeNotificationsEnabled(false);
		}

		log.info("getNotificationSettings: execution ended");
		return new ResponseEntityDto(true, userSettingsResponseDto);
	}

	@Override
	public boolean isManagerAvailableForCurrentEmployee() {
		User user = userService.getCurrentUser();
		return employeeManagerDao.existsByEmployee(user.getEmployee());
	}

	@Override
	@Transactional
	public ResponseEntityDto searchEmployeesAndTeamsByKeyword(String keyword) {
		User currentUser = userService.getCurrentUser();
		log.info("searchEmployeesAndTeamsByKeyword: execution started by user: {} to search users by the keyword {}",
				currentUser.getUserId(), keyword);

		if (currentUser.getEmployee().getEmployeeRole().getAttendanceRole() == Role.ATTENDANCE_MANAGER
				|| currentUser.getEmployee().getEmployeeRole().getLeaveRole() == Role.LEAVE_MANAGER) {
			List<Team> allTeams = teamDao.findTeamsByName(keyword);
			List<EmployeeTeam> employeeTeams = employeeTeamDao.findEmployeeTeamsByEmployee(currentUser.getEmployee());
			List<EmployeeManager> employeeManagers = employeeManagerDao.findByManager(currentUser.getEmployee());

			List<Team> supervisedTeams = allTeams.stream()
				.filter(team -> employeeTeams.stream()
					.anyMatch(et -> et.getTeam().getTeamId().equals(team.getTeamId()) && et.getIsSupervisor()))
				.toList();

			List<Employee> allEmployees = employeeDao.findEmployeeByName(keyword);

			Set<Long> managedEmployeeIds = employeeManagers.stream()
				.filter(em -> em.getManagerType() == ManagerType.PRIMARY
						|| em.getManagerType() == ManagerType.SECONDARY)
				.map(em -> em.getEmployee().getEmployeeId())
				.collect(Collectors.toSet());

			Set<Long> supervisedEmployeeIds = new HashSet<>();
			boolean isSupervisor = employeeTeams.stream().anyMatch(EmployeeTeam::getIsSupervisor);

			if (isSupervisor) {
				Set<Team> supervisedTeamIds = employeeTeams.stream()
					.filter(EmployeeTeam::getIsSupervisor)
					.map(EmployeeTeam::getTeam)
					.collect(Collectors.toSet());

				List<EmployeeTeam> teamMembers = employeeTeamDao.findByTeamIn(supervisedTeamIds);
				supervisedEmployeeIds = teamMembers.stream()
					.map(et -> et.getEmployee().getEmployeeId())
					.collect(Collectors.toSet());
			}

			Set<Long> finalSupervisedEmployeeIds = supervisedEmployeeIds;
			List<Employee> filteredEmployees = allEmployees.stream()
				.filter(employee -> managedEmployeeIds.contains(employee.getEmployeeId())
						|| finalSupervisedEmployeeIds.contains(employee.getEmployeeId()))
				.toList();

			AnalyticsSearchResponseDto analyticsSearchResponseDto = new AnalyticsSearchResponseDto(
					peopleMapper.employeeListToEmployeeSummarizedResponseDto(filteredEmployees),
					peopleMapper.teamToTeamDetailResponseDto(supervisedTeams));

			log.info("searchEmployeesAndTeamsByKeyword: execution ended by user: {} to search users by the keyword {}",
					currentUser.getUserId(), keyword);
			return new ResponseEntityDto(false, analyticsSearchResponseDto);
		}

		List<Team> teams = teamDao.findTeamsByName(keyword);
		List<Employee> employees = employeeDao.findEmployeeByName(keyword);

		AnalyticsSearchResponseDto analyticsSearchResponseDto = new AnalyticsSearchResponseDto(
				peopleMapper.employeeListToEmployeeSummarizedResponseDto(employees),
				peopleMapper.teamToTeamDetailResponseDto(teams));

		log.info("searchEmployeesAndTeamsByKeyword: execution ended by user: {} to search users by the keyword {}",
				currentUser.getUserId(), keyword);
		return new ResponseEntityDto(false, analyticsSearchResponseDto);
	}

	@Override
	public ResponseEntityDto isPrimarySecondaryOrTeamSupervisor(Long employeeId) {

		if (!employeeDao.existsById(employeeId)) {
			throw new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND);
		}

		User currentUser = userService.getCurrentUser();

		PrimarySecondaryOrTeamSupervisorResponseDto primarySecondaryOrTeamSupervisor = employeeDao
			.isPrimarySecondaryOrTeamSupervisor(employeeId, currentUser.getEmployee().getEmployeeId());

		return new ResponseEntityDto(false, primarySecondaryOrTeamSupervisor);
	}

	@Override
	public ResponseEntityDto hasSupervisoryRoles(Long employeeId) {

		if (!employeeDao.existsById(employeeId)) {
			throw new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_NOT_FOUND);
		}

		PrimarySecondaryOrTeamSupervisorResponseDto supervisoryRoles = employeeDao
			.isPrimaryOrSecondarySupervisor(employeeId);

		return new ResponseEntityDto(false, supervisoryRoles);
	}

	public List<EmployeeAllDataExportResponseDto> exportAllEmployeeData(List<Employee> employees,
			List<EmployeeTeamDto> teamList, List<Long> employeeIds) {
		List<EmployeeAllDataExportResponseDto> responseDtos = new ArrayList<>();

		for (Employee employee : employees) {
			EmployeeAllDataExportResponseDto responseDto = peopleMapper
				.employeeToEmployeeAllDataExportResponseDto(employee);
			responseDto.setJobFamily(peopleMapper.jobFamilyToJobFamilyDto(employee.getJobFamily()));
			responseDto.setJobTitle(peopleMapper.jobTitleToJobTitleDto(employee.getJobTitle()));
			responseDto.setEmployeePersonalInfoDto(
					peopleMapper.employeePersonalInfoToEmployeePersonalInfoDto(employee.getPersonalInfo()));
			responseDto.setEmployeeEmergencyDto(
					peopleMapper.employeeEmergencyToemployeeEmergencyDTo(employee.getEmployeeEmergencies()));

			List<Team> teams = teamList.stream()
				.filter(e -> Objects.equals(e.getEmployeeId(), employee.getEmployeeId()))
				.map(EmployeeTeamDto::getTeam)
				.toList();
			responseDto.setTeamResponseDto(peopleMapper.teamListToTeamResponseDtoList(teams));

			Optional<EmployeeManager> primaryManager = employee.getEmployeeManagers()
				.stream()
				.filter(EmployeeManager::getIsPrimaryManager)
				.findFirst();

			if (primaryManager.isPresent() && primaryManager.get().getManager() != null) {
				responseDto.setPrimarySupervisor(
						peopleMapper.employeeToEmployeeResponseDto(primaryManager.get().getManager()));
			}

			Optional<EmployeePeriod> period = employeePeriodDao
				.findEmployeePeriodByEmployee_EmployeeIdAndIsActiveTrue(employee.getEmployeeId());
			period.ifPresent(employeePeriod -> responseDto
				.setEmployeePeriod(peopleMapper.employeePeriodToEmployeePeriodResponseDto(employeePeriod)));

			responseDtos.add(responseDto);
		}
		return responseDtos;
	}

	public void setBulkManagers(EmployeeBulkDto employeeBulkDto, EmployeeDetailsDto employeeDetailsDto) {
		if (employeeBulkDto.getPrimaryManager() != null) {
			Optional<User> byEmail = userDao.findByEmail(employeeBulkDto.getPrimaryManager());
			if (byEmail.isPresent()) {
				Optional<Employee> managerPrimary = employeeDao.findById(byEmail.get().getUserId());
				managerPrimary.ifPresent(value -> employeeDetailsDto.setPrimaryManager(value.getEmployeeId()));
			}
		}

	}

	private void setBulkRequestAuthorizer(EmployeeBulkDto employeeBulkDto, Employee employee) {
		String requestAuthorizerEmail = employeeBulkDto.getRequestAuthorizerEmail();
		if (requestAuthorizerEmail == null || requestAuthorizerEmail.isBlank()) {
			return;
		}

		userDao.findByEmail(requestAuthorizerEmail)
			.ifPresent(authorizerUser -> employee
				.setRequestAuthorizer(employeeDao.getReferenceById(authorizerUser.getUserId())));
	}

	private void validateRequestAuthorizerInBulk(EmployeeBulkDto employeeBulkDto, List<String> errors) {
		String requestAuthorizerEmail = employeeBulkDto.getRequestAuthorizerEmail();
		if (requestAuthorizerEmail == null || requestAuthorizerEmail.isBlank()) {
			return;
		}

		if (requestAuthorizerEmail.equalsIgnoreCase(employeeBulkDto.getWorkEmail())) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_REQUEST_AUTHORIZER_SELF));
			return;
		}

		Optional<User> authorizerUser = userDao.findByEmail(requestAuthorizerEmail);
		if (authorizerUser.isEmpty()) {
			errors.add(messageUtil
				.getMessage(PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_REQUEST_AUTHORIZER_EMPLOYEE_NOT_FOUND));
			return;
		}

		Long primarySupervisorId = employeeBulkDto.getPrimaryManager() == null ? null
				: userDao.findByEmail(employeeBulkDto.getPrimaryManager()).map(User::getUserId).orElse(null);
		try {
			employeeValidationService.validateRequestAuthorizerAssignment(authorizerUser.get().getUserId(), null,
					primarySupervisorId);
		}
		catch (ValidationException e) {
			errors.add(e.getMessage());
		}
	}

	private void setBulkEmploymentType(EmployeeBulkDto employeeBulkDto, Employee employee) {
		if (employeeBulkDto.getEmployeeType() != null) {
			employee.setEmploymentType(EmploymentType.valueOf(employeeBulkDto.getEmployeeType()));
		}
	}

	public void setBulkEmployeeWorkLocation(EmployeeBulkDto employeeBulkDto, Employee employee) {
		if (employeeBulkDto.getWorkLocation() != null && !employeeBulkDto.getWorkLocation().isBlank()) {
			workLocationDao.findByNameIgnoreCaseAndIsDeletedFalse(employeeBulkDto.getWorkLocation())
				.ifPresentOrElse(employee::setWorkLocation, () -> {
					throw new EntityNotFoundException(
							PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_WORK_LOCATION_NOT_FOUND);
				});
		}
	}

	public void setBulkEmployeeBusinessUnit(EmployeeBulkDto employeeBulkDto, Employee employee) {
		String businessUnit = employeeBulkDto.getBusinessUnit();
		if (businessUnit != null && !businessUnit.isBlank()) {
			businessUnitDao.findByName(businessUnit)
				.filter(unit -> unit.getName().equals(businessUnit))
				.ifPresentOrElse(employee::setBusinessUnit, () -> {
					throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_BUSINESS_UNIT_NOT_FOUND,
							new String[] { businessUnit });
				});
		}
	}

	public List<EmployeeDetailedResponseDto> fetchEmployeeSearchData(Page<Employee> employees) {
		List<EmployeeDetailedResponseDto> responseDtos = new ArrayList<>();
		for (Employee employee : employees.getContent()) {

			EmployeeDetailedResponseDto responseDto = peopleMapper.employeeToEmployeeDetailedResponseDto(employee);
			responseDto.setSkills(employeeSkillService.getEmployeeSkills(employee.getEmployeeId()));
			responseDto.setJobFamily(peopleMapper.jobFamilyToEmployeeJobFamilyDto(employee.getJobFamily()));
			Optional<EmployeePeriod> period = employeePeriodDao
				.findEmployeePeriodByEmployee_EmployeeIdAndIsActiveTrue(employee.getEmployeeId());
			period.ifPresent(employeePeriod -> responseDto
				.setPeriodResponseDto(peopleMapper.employeePeriodToEmployeePeriodResponseDto(employeePeriod)));

			List<EmployeeTeam> teamList = employeeTeamDao.findByEmployee(employee);
			if (!teamList.isEmpty()) {
				List<TeamEmployeeResponseDto> teamDtos = teamList.stream()
					.map(peopleMapper::employeeTeamToEmployeeTeamDto)
					.toList();
				responseDto.setTeams(teamDtos);
			}

			stripSensitiveFieldsForDirectoryListing(responseDto);
			responseDtos.add(responseDto);

		}
		return responseDtos;
	}

	private void stripSensitiveFieldsForDirectoryListing(EmployeeDetailedResponseDto dto) {
		dto.setEmployeeEmergencies(null);
		dto.setEmployeeFamilies(null);
		dto.setEmployeeEducations(null);
		dto.setEmployeeVisas(null);
		dto.setPersonalInfo(null);
		dto.setEmployeeCredentials(null);
		dto.setEmployeeProgressions(null);
		dto.setPersonalEmail(null);
		dto.setPhone(null);
		dto.setEeo(null);
		dto.setEthnicity(null);
		applyRoleBasedRestrictionsToDetailedDto(dto);
	}

	public void validateNIN(String nin, List<String> errors) {
		if (!nin.trim().matches(Validation.VALID_NIN_NUMBER_REGEXP))
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_NIN));

		if (nin.length() > PeopleConstants.MAX_NIN_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_NIN_LENGTH,
					new Object[] { PeopleConstants.MAX_NIN_LENGTH }));
	}

	public void validatePassportNumber(String passportNumber, List<String> errors) {
		if (passportNumber != null && (!passportNumber.trim().matches(Validation.ALPHANUMERIC_REGEX))) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_PASSPORT));
		}

		if (passportNumber != null && passportNumber.length() > PeopleConstants.MAX_NIN_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_PASSPORT_LENGTH,
					new Object[] { PeopleConstants.MAX_NIN_LENGTH }));
	}

	public void validateIdentificationNo(String identificationNo, List<String> errors) {
		if (!Validations.isValidIdentificationNo(identificationNo)) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_IDENTIFICATION_NUMBER));
		}

		if (identificationNo.length() > PeopleConstants.MAX_ID_LENGTH)
			errors
				.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_IDENTIFICATION_NUMBER_LENGTH,
						new Object[] { PeopleConstants.MAX_ID_LENGTH }));
	}

	public void validateSocialSecurityNumber(String socialSecurityNumber, List<String> errors) {
		if (socialSecurityNumber != null && (!socialSecurityNumber.trim().matches(Validation.ALPHANUMERIC_REGEX))) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_SSN));
		}

		if (socialSecurityNumber != null && socialSecurityNumber.length() > PeopleConstants.MAX_SSN_LENGTH)
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_EXCEEDING_MAX_CHARACTER_LIMIT,
					new Object[] { PeopleConstants.MAX_SSN_LENGTH, PeopleConstants.FIELD_SSN }));
	}

	public void validatePayrollIdInBulk(String payrollId, List<String> errors) {
		if (payrollId == null || payrollId.isBlank()) {
			return;
		}

		if (payrollId.length() > PeopleConstants.MAX_PAYROLL_ID_LENGTH) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_EXCEEDING_MAX_CHARACTER_LIMIT,
					new Object[] { PeopleConstants.MAX_PAYROLL_ID_LENGTH, PeopleConstants.FIELD_PAYROLL_ID }));
		}

		if (employeeDao.existsByPayrollIdAndEmployeeIdNot(payrollId, null)) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_PAYROLL_ID_ALREADY_EXIST));
		}
	}

	public void validateTinInBulk(String tin, List<String> errors) {
		if (tin == null || tin.isBlank()) {
			return;
		}

		if (tin.length() > PeopleConstants.MAX_TIN_LENGTH) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_EXCEEDING_MAX_CHARACTER_LIMIT,
					new Object[] { PeopleConstants.MAX_TIN_LENGTH, PeopleConstants.FIELD_TIN }));
		}

		if (employeeDao.existsByTinAndEmployeeIdNot(tin, null)) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_TIN_ALREADY_EXIST));
		}
	}

	public void validateWorkLocationInBulk(String workLocation, List<String> errors) {
		if (workLocation != null && !workLocation.isBlank()
				&& workLocationDao.findByNameIgnoreCaseAndIsDeletedFalse(workLocation.trim()).isEmpty()) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_WORK_LOCATION_NOT_FOUND));
		}
	}

	public void validateBusinessUnitInBulk(String businessUnit, List<String> errors) {
		if (businessUnit != null && !businessUnit.isBlank()
				&& businessUnitDao.findByName(businessUnit)
					.filter(unit -> unit.getName().equals(businessUnit))
					.isEmpty()) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_VALIDATION_BUSINESS_UNIT_NOT_FOUND,
					new String[] { businessUnit }));
		}
	}

	public void validateAddressInBulk(String addressLine, List<String> errors) {
		if (!addressLine.trim().matches(Validation.ADDRESS_REGEX))
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_ADDRESS));

		if (addressLine.length() > PeopleConstants.MAX_ADDRESS_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_ADDRESS_LENGTH,
					new Object[] { PeopleConstants.MAX_ADDRESS_LENGTH }));

	}

	public void validateStateInBulk(String state, List<String> errors) {
		if (state != null && (!state.trim().matches(Validation.ADDRESS_REGEX))) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_CITY));
		}

		if (state != null && state.length() > PeopleConstants.MAX_ADDRESS_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_STATE_PROVINCE,
					new Object[] { PeopleConstants.MAX_ADDRESS_LENGTH }));
	}

	public void validateCityInBulk(String city, List<String> errors) {
		if (city != null && (!city.trim().matches(Validation.ADDRESS_REGEX))) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_STATE));
		}

		if (city != null && city.length() > PeopleConstants.MAX_ADDRESS_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_STATE_PROVINCE,
					new Object[] { PeopleConstants.MAX_ADDRESS_LENGTH }));
	}

	public void validateFirstName(String firstName, List<String> errors) {
		if (firstName != null && firstName.length() > PeopleConstants.MAX_NAME_LENGTH)
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_EXCEEDING_MAX_CHARACTER_LIMIT,
					new Object[] { PeopleConstants.MAX_NAME_LENGTH, PeopleConstants.FIELD_FIRST_NAME }));

	}

	public void validateLastName(String lastName, List<String> errors) {
		if (lastName != null && lastName.length() > PeopleConstants.MAX_NAME_LENGTH)
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_EXCEEDING_MAX_CHARACTER_LIMIT,
					new Object[] { PeopleConstants.MAX_NAME_LENGTH, PeopleConstants.FIELD_LAST_NAME }));
	}

	public void validateEmergencyContactName(String name, List<String> errors) {
		if (name != null && name.length() > PeopleConstants.MAX_NAME_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_NAME_LENGTH,
					new Object[] { PeopleConstants.MAX_NAME_LENGTH }));
	}

	public void validatePhoneNumberInBulk(String phone, List<String> errors) {
		if (phone != null && !Validations.isValidPhoneNumber(phone)) {
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_PHONE_NUMBER));
		}

		if (phone != null && phone.length() > PeopleConstants.MAX_PHONE_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_PHONE_NUMBER_LENGTH,
					new Object[] { PeopleConstants.MAX_PHONE_LENGTH }));
	}

	public void validateEmergencyContactNumberInBulk(String phone, List<String> errors) {
		if (!Validations.isValidPhoneNumber(phone)) {
			errors.add(messageUtil
				.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_EMERGENCY_CONTACT_PHONE_NUMBER));
		}
	}

	protected EmployeeBulkResponseDto createErrorResponse(EmployeeBulkDto employeeBulkDto, String message) {
		EmployeeBulkResponseDto bulkResponseDto = new EmployeeBulkResponseDto();
		bulkResponseDto.setEmail(employeeBulkDto.getWorkEmail() != null ? employeeBulkDto.getWorkEmail()
				: employeeBulkDto.getPersonalEmail());
		bulkResponseDto.setStatus(BulkItemStatus.ERROR);
		bulkResponseDto.setMessage(message);
		return bulkResponseDto;
	}

	protected List<EmployeeBulkDto> getValidEmployeeBulkDtoList(List<EmployeeBulkDto> employeeBulkDtoList) {
		return employeeBulkDtoList;
	}

	protected List<EmployeeBulkResponseDto> getTotalResultList(List<EmployeeBulkResponseDto> results,
			List<EmployeeBulkDto> overflowedEmployeeBulkDtoList) {
		if (!overflowedEmployeeBulkDtoList.isEmpty())
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_EMPLOYEE_BULK_LIMIT_EXCEEDED);

		return results;
	}

	/**
	 * This method is only available for Pro tenants.
	 */
	protected void updateSubscriptionQuantity(long quantity, boolean isIncrement) {
		log.info("updateSubscriptionQuantity: PRO feature {}, {}", quantity, isIncrement);
	}

	@Override
	public void modifySubscriptionQuantity(long quantity, boolean isIncrement) {
		updateSubscriptionQuantity(quantity, isIncrement);
	}

	/**
	 * Validate the current user count with the user limit. This method is only available
	 * for Pro tenants.
	 * @return eligibility for a new user upload.
	 */
	protected boolean checkUserCountExceeded() {
		return false;
	}

	protected boolean isCredentialSharingOnCreateEnabled() {
		return true;
	}

	protected boolean isTimeClockEnabled(Employee employee) {
		return true;
	}

	/**
	 * Retrieves a deep copy of the given employee. This method is only available for Pro
	 * tenants.
	 * @param currentEmployee The employee to create a deep copy from.
	 * @return A deep copy of the given employee as a CurrentEmployeeDto.
	 */
	protected CurrentEmployeeDto getEmployeeDeepCopy(Employee currentEmployee) {
		return null;
	}

	/**
	 * Adds a new timeline record when a new employee is created. This feature is
	 * available only for Pro tenants.
	 * @param savedEmployee The newly saved employee entity.
	 * @param employeeDetailsDto The details of the newly created employee.
	 */
	protected void addNewEmployeeTimeLineRecords(Employee savedEmployee, CreateEmployeeRequestDto employeeDetailsDto) {
		// This feature is available only for Pro tenants.
	}

	/**
	 * Adds a new timeline record for employees who are added via quick upload. This
	 * feature is available only for Pro tenants.
	 * @param savedEmployee The employee added through quick upload.
	 * @param employeeQuickAddDto The quick-add details of the employee.
	 */
	protected void addNewQuickUploadedEmployeeTimeLineRecords(Employee savedEmployee,
			EmployeeQuickAddDto employeeQuickAddDto) {
		// This feature is available only for Pro tenants.
	}

	/**
	 * Adds new timeline records for employees who are added via bulk upload. This feature
	 * is available only for Pro tenants.
	 * @param results The employees added through bulk upload.
	 */
	protected void addNewBulkUploadedEmployeeTimeLineRecords(List<EmployeeBulkResponseDto> results) {
		// This feature is available only for Pro tenants.
	}

	/**
	 * Adds a new timeline record when an existing employee's details are updated. This
	 * feature is available only for Pro tenants.
	 * @param currentEmployee The current state of the employee before the update.
	 * @param createEmployeeRequestDto The updated details of the employee.
	 */
	protected void addUpdatedEmployeeTimeLineRecords(CurrentEmployeeDto currentEmployee,
			CreateEmployeeRequestDto createEmployeeRequestDto) {
		// This feature is available only for Pro tenants.
	}

	private void handleGeneralException(EmployeeBulkDto employeeBulkDto, Exception e,
			List<EmployeeBulkResponseDto> results) {
		log.warn("addEmployeeBulk: exception occurred when saving : {}", e.getMessage());
		EmployeeBulkResponseDto bulkResponseDto = createErrorResponse(employeeBulkDto, e.getMessage());
		results.add(bulkResponseDto);
	}

	private void handleValidationException(EmployeeBulkDto employeeBulkDto, ValidationException e,
			List<EmployeeBulkResponseDto> results) {
		boolean isRowValidation = e
			.getMessageKey() == PeopleMessageConstant.PEOPLE_ERROR_USER_ENTITLEMENT_BULK_UPLOAD_VALIDATION_FAILED;
		List<String> errors = isRowValidation ? e.getValidationErrors() : List.of(e.getMessage());
		results.addAll(errors.stream().map(error -> createErrorResponse(employeeBulkDto, error)).toList());
	}

	private EmployeeBulkResponseDto createSuccessResponse(EmployeeBulkDto employeeBulkDto, String message) {
		EmployeeBulkResponseDto bulkResponseDto = new EmployeeBulkResponseDto();
		bulkResponseDto.setEmail(employeeBulkDto.getWorkEmail() != null ? employeeBulkDto.getWorkEmail()
				: employeeBulkDto.getPersonalEmail());
		bulkResponseDto.setStatus(BulkItemStatus.SUCCESS);
		bulkResponseDto.setMessage(message);
		return bulkResponseDto;
	}

	private void waitForTaskCompletion(List<CompletableFuture<Void>> tasks, ExecutorService executorService) {
		CompletableFuture<Void> allTasks = CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]));
		allTasks.thenRun(executorService::shutdown);
		allTasks.join();

		try {
			if (!executorService.awaitTermination(5, TimeUnit.MINUTES)) {
				log.error("addEmployeeBulk: ExecutorService Failed to terminate after 5 minutes");
				log.error("addEmployeeBulk: Forcefully shutting down ExecutorService");
				List<Runnable> pendingTasks = executorService.shutdownNow();
				log.error("addEmployeeBulk: Found {} pending tasks while forcefully shutting down",
						pendingTasks.size());
			}
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			log.error("addEmployeeBulk: Interrupted while waiting to terminate the ExecutorService", e);
		}
		catch (Exception e) {
			log.error("addEmployeeBulk: Error occurred while waiting to terminate the ExecutorService: {}",
					e.getMessage());
		}

		log.info("addEmployeeBulk: is executor shut down success : {}", executorService.isShutdown());
		log.info("addEmployeeBulk: all the tasks termination success after executor shut down : {}",
				executorService.isTerminated());
	}

	private int generateBulkErrorResponse(AtomicReference<ResponseEntityDto> outValues, int totalSize,
			List<EmployeeBulkResponseDto> results) {
		EmployeeBulkErrorResponseDto errorResponseDto = new EmployeeBulkErrorResponseDto();

		List<EmployeeBulkResponseDto> errorResults = results.stream()
			.filter(responseDto -> responseDto.getStatus() == BulkItemStatus.ERROR)
			.toList();

		int successCount = (int) results.stream()
			.filter(responseDto -> responseDto.getStatus() == BulkItemStatus.SUCCESS)
			.count();
		errorResponseDto.setBulkStatusSummary(new BulkStatusSummary(successCount, totalSize - successCount));
		errorResponseDto.setBulkRecordErrorLogs(errorResults);
		outValues.set(new ResponseEntityDto(false, errorResponseDto));

		return successCount;
	}

	private void createNewEmployeeFromBulk(EmployeeBulkDto employeeBulkDto, String tempPassword) {
		employeeBulkDto.setTimeZone(DateTimeUtils.toRegionZoneId(employeeBulkDto.getTimeZone()));
		PeopleUtil.normalizeBulkValues(employeeBulkDto);

		List<String> validationErrors = validateEmployeeBulkDto(employeeBulkDto);
		if (!validationErrors.isEmpty()) {
			throw new ValidationException(
					PeopleMessageConstant.PEOPLE_ERROR_USER_ENTITLEMENT_BULK_UPLOAD_VALIDATION_FAILED,
					validationErrors);
		}

		if (employeeBulkDto.getIdentificationNo() != null)
			employeeBulkDto.setIdentificationNo(employeeBulkDto.getIdentificationNo().toUpperCase());

		Employee employee = peopleMapper.employeeBulkDtoToEmployee(employeeBulkDto);
		EmployeeDetailsDto employeeDetailsDto = peopleMapper.employeeBulkDtoToEmployeeDetailsDto(employeeBulkDto);

		User user = employee.getUser();
		user.setEmail(employeeBulkDto.getWorkEmail());
		user.setIsActive(true);

		User firstUser = userDao.findById(1L)
			.orElseThrow(() -> new ModuleException(CommonMessageConstant.COMMON_ERROR_USER_NOT_FOUND));
		LoginMethod loginMethod = firstUser.getLoginMethod();

		if (loginMethod.equals(LoginMethod.GOOGLE)) {
			user.setIsPasswordChangedForTheFirstTime(true);
			user.setLoginMethod(LoginMethod.GOOGLE);
		}
		else {
			String encodedTempPassword = passwordEncoder.encode(tempPassword);

			AuthUtil.issueTempPassword(user, encodedTempPassword);
			user.setLoginMethod(LoginMethod.CREDENTIALS);
		}

		setBulkEmploymentType(employeeBulkDto, employee);
		setBulkManagers(employeeBulkDto, employeeDetailsDto);

		Set<EmployeeManager> managers = addNewManagers(employeeDetailsDto, employee);
		employee.setEmployeeManagers(managers);
		setBulkRequestAuthorizer(employeeBulkDto, employee);

		if (employeeBulkDto.getEmployeeEmergency() != null && (employeeBulkDto.getEmployeeEmergency().getName() != null
				|| employeeBulkDto.getEmployeeEmergency().getContactNo() != null)) {
			EmployeeEmergency employeeEmergency = peopleMapper
				.employeeBulkEmergencyDtoToEmployeeEmergency(employeeBulkDto.getEmployeeEmergency());
			employeeEmergency.setEmployee(employee);
			employee.setEmployeeEmergencies(List.of(employeeEmergency));
		}

		if (employeeDetailsDto.getEmployeePersonalInfo() != null) {
			EmployeePersonalInfo employeePersonalInfo = peopleMapper
				.employeePersonalInfoDtoToEmployeePersonalInfo(employeeDetailsDto.getEmployeePersonalInfo());
			employeePersonalInfo.setEmployee(employee);
			employee.setPersonalInfo(employeePersonalInfo);
		}

		employee.setAccountStatus(employeeBulkDto.getAccountStatus());

		setBulkEmployeeWorkLocation(employeeBulkDto, employee);
		setBulkEmployeeBusinessUnit(employeeBulkDto, employee);

		UserSettings userSettings = createNotificationSettingsForBulkUser(user);
		user.setSettings(userSettings);

		userDao.save(user);
		applicationEventPublisher.publishEvent(new UserCreatedEvent(this, user));

		rolesService.saveEmployeeRoles(employee);
		saveEmployeeProgression(employee, employeeBulkDto);

		if (employeeBulkDto.getTeams() != null && !employeeBulkDto.getTeams().isEmpty()) {
			saveEmployeeTeams(employee, employeeBulkDto);
		}

		if (employeeBulkDto.getEmployeePeriod() != null) {
			saveEmployeePeriod(employee, employeeBulkDto.getEmployeePeriod());
		}
	}

	private void saveEmployeeTeams(Employee employee, EmployeeBulkDto employeeBulkDto) {
		if (employeeBulkDto.getTeams() != null) {
			Set<EmployeeTeam> employeeTeams = getEmployeeTeamsByName(employeeBulkDto.getTeams(), employee);
			employeeTeamDao.saveAll(employeeTeams);
		}
	}

	private void saveEmployeeProgression(Employee employee, EmployeeBulkDto employeeBulkDto) {
		if (employeeBulkDto.getJobFamily() != null || employeeBulkDto.getJobTitle() != null
				|| employeeBulkDto.getEmployeeType() != null) {
			List<EmployeeProgression> employeeProgressions = new ArrayList<>();
			EmployeeProgression employeeProgression = new EmployeeProgression();

			JobFamily resolvedJobFamily = null;
			if (employeeBulkDto.getJobFamily() != null && !employeeBulkDto.getJobFamily().isEmpty()) {
				resolvedJobFamily = jobFamilyDao.getJobFamilyByName(employeeBulkDto.getJobFamily());

				if (resolvedJobFamily != null) {
					employee.setJobFamily(resolvedJobFamily);
					employeeProgression.setJobFamilyId(resolvedJobFamily.getJobFamilyId());
				}
			}

			if (employeeBulkDto.getJobTitle() != null && !employeeBulkDto.getJobTitle().isEmpty()
					&& resolvedJobFamily != null) {
				JobTitle jobTitle = jobFamilyDao.getJobTitleByNameAndJobFamily(employeeBulkDto.getJobTitle(),
						resolvedJobFamily.getJobFamilyId());

				if (jobTitle != null) {
					employee.setJobTitle(jobTitle);
					employeeProgression.setJobTitleId(jobTitle.getJobTitleId());
				}
			}

			if (employeeBulkDto.getEmployeeType() != null && !employeeBulkDto.getEmployeeType().isEmpty()) {
				employeeProgression.setEmploymentType(EmploymentType.valueOf(employeeBulkDto.getEmployeeType()));
			}

			if (employeeBulkDto.getEmployeeProgression() != null
					&& employeeBulkDto.getEmployeeProgression().getStartDate() != null) {
				employeeProgression
					.setStartDate(PeopleUtil.toBulkDate(employeeBulkDto.getEmployeeProgression().getStartDate()));
			}

			employeeProgression.setIsCurrent(true);
			employeeProgression.setEmployee(employee);
			employeeProgressions.add(employeeProgression);
			employee.setEmployeeProgressions(employeeProgressions);

			employeeDao.save(employee);
		}
	}

	private void validateMandatoryFields(EmployeeBulkDto employeeBulkDto, List<String> errors) {
		List<String> missedFields = new ArrayList<>();

		if (StringUtils.isBlank(employeeBulkDto.getFirstName())) {
			missedFields.add(PeopleConstants.FIELD_FIRST_NAME);
		}
		if (StringUtils.isBlank(employeeBulkDto.getLastName())) {
			missedFields.add(PeopleConstants.FIELD_LAST_NAME);
		}

		if (StringUtils.isBlank(employeeBulkDto.getWorkEmail())) {
			missedFields.add(PeopleConstants.FIELD_WORK_EMAIL);
		}

		for (String missedField : missedFields) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_MISSING_USER_BULK_MANDATORY_FIELDS,
					new Object[] { missedField }));
		}
	}

	public List<EmployeeDataExportResponseDto> exportEmployeeData(Page<Employee> employees,
			List<EmployeeTeamDto> teamList, List<Long> employeeIds) {
		List<EmployeeManagerDto> employeeManagerDtos = employeeDao.findManagersByEmployeeIds(employeeIds);
		List<EmployeeDataExportResponseDto> responseDtos = new ArrayList<>();
		for (Employee employee : employees.getContent()) {
			EmployeeDataExportResponseDto responseDto = peopleMapper.employeeToEmployeeDataExportResponseDto(employee);
			responseDto.setJobFamily(peopleMapper.jobFamilyToJobFamilyDto(employee.getJobFamily()));
			responseDto.setJobTitle(peopleMapper.jobTitleToJobTitleDto(employee.getJobTitle()));

			List<Team> teams = teamList.stream()
				.filter(e -> Objects.equals(e.getEmployeeId(), employee.getEmployeeId()))
				.map(EmployeeTeamDto::getTeam)
				.toList();

			responseDto.setTeamResponseDto(peopleMapper.teamListToTeamResponseDtoList(teams));

			List<Employee> managers = employeeManagerDtos.stream()
				.filter(e -> Objects.equals(e.getEmployeeId(), employee.getEmployeeId()))
				.map(EmployeeManagerDto::getManagers)
				.toList();
			responseDto.setManagers(peopleMapper.employeeListToEmployeeResponseDtoList(managers));
			Optional<EmployeePeriod> period = employeePeriodDao
				.findEmployeePeriodByEmployee_EmployeeIdAndIsActiveTrue(employee.getEmployeeId());
			period.ifPresent(employeePeriod -> responseDto
				.setEmployeePeriod(peopleMapper.employeePeriodToEmployeePeriodResponseDto(employeePeriod)));
			responseDtos.add(responseDto);
		}
		return responseDtos;
	}

	private TransactionTemplate getTransactionManagerTemplate() {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setPropagationBehavior(Propagation.REQUIRED.value());
		transactionTemplate.setIsolationLevel(Isolation.DEFAULT.value());
		return transactionTemplate;
	}

	private UserSettings createNotificationSettingsForBulkUser(User user) {
		log.info("createNotificationSettingsForBulkUser: execution started");
		UserSettings userSettings = new UserSettings();

		EmployeeRole employeeRole = rolesService.setupBulkEmployeeRoles(user.getEmployee());
		ObjectNode notificationsObjectNode = mapper.createObjectNode();

		boolean isLeaveRequestNotificationsEnabled = true;
		boolean isTimeEntryNotificationsEnabled = true;
		boolean isNudgeNotificationsEnabled = employeeRole.getIsSuperAdmin()
				|| employeeRole.getLeaveRole() == Role.LEAVE_MANAGER || employeeRole.getLeaveRole() == Role.LEAVE_ADMIN;

		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST.getKey(),
				isLeaveRequestNotificationsEnabled);
		notificationsObjectNode.put(NotificationSettingsType.TIME_ENTRY.getKey(), isTimeEntryNotificationsEnabled);
		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST_NUDGE.getKey(), isNudgeNotificationsEnabled);

		userSettings.setNotifications(notificationsObjectNode);
		userSettings.setUser(user);

		log.info("createNotificationSettingsForBulkUser: execution ended");
		return userSettings;
	}

	private UserSettings createNotificationSettings(EmployeeSystemPermissionsDto roleRequestDto, User user) {
		log.info("createNotificationSettings: execution started");
		UserSettings userSettings = user.getSettings();
		if (userSettings == null) {
			userSettings = new UserSettings();
		}

		ObjectNode notificationsObjectNode = mapper.createObjectNode();

		boolean isLeaveRequestNotificationsEnabled = true;
		boolean isTimeEntryNotificationsEnabled = true;
		boolean isNudgeNotificationsEnabled = roleRequestDto.getIsSuperAdmin()
				|| roleRequestDto.getLeaveRole() == Role.LEAVE_MANAGER
				|| roleRequestDto.getLeaveRole() == Role.LEAVE_ADMIN;

		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST.getKey(),
				isLeaveRequestNotificationsEnabled);
		notificationsObjectNode.put(NotificationSettingsType.TIME_ENTRY.getKey(), isTimeEntryNotificationsEnabled);
		notificationsObjectNode.put(NotificationSettingsType.LEAVE_REQUEST_NUDGE.getKey(), isNudgeNotificationsEnabled);

		userSettings.setNotifications(notificationsObjectNode);
		userSettings.setUser(user);

		log.info("createNotificationSettings: execution ended");
		return userSettings;
	}

	private void validateUserEmail(String workEmail, List<String> errors) {
		if (StringUtils.isBlank(workEmail)) {
			return;
		}

		if (workEmail.matches(Validation.EMAIL_REGEX)) {
			Optional<User> userBulkDtoUser = userDao.findByEmail(workEmail);
			if (userBulkDtoUser.isPresent()) {
				errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_USER_EMAIL_ALREADY_EXIST));
			}
		}
		else {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_INVALID_EMAIL));
		}

		if (workEmail.length() > PeopleConstants.MAX_EMAIL_LENGTH)
			errors.add(messageUtil.getMessage(CommonMessageConstant.COMMON_ERROR_VALIDATION_EMAIL_LENGTH,
					new Object[] { PeopleConstants.MAX_EMAIL_LENGTH }));

		try {
			enterpriseValidations(workEmail);
		}
		catch (Exception e) {
			errors.add(e.getMessage());
		}
	}

	private void validateUserSupervisor(String supervisorEmail, List<String> errors) {
		if (supervisorEmail != null) {
			Optional<User> managerUser = userDao.findByEmail(supervisorEmail);
			if (managerUser.isEmpty()) {
				errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_SUPERVISOR_NOT_FOUND));
			}
			else {
				if (Boolean.FALSE.equals(managerUser.get().getEmployee().getUser().getIsActive()))
					errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_SUPERVISOR_NOT_FOUND));
				else {
					Optional<Employee> primaryManagerEmployee = employeeDao.findById(managerUser.get().getUserId());
					if (primaryManagerEmployee.isEmpty()) {
						errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_SUPERVISOR_NOT_FOUND));
					}
				}
			}
		}
	}

	private void validateEnumInBulk(String value, Enum<?>[] allowedValues, PeopleMessageConstant errorKey,
			List<String> errors) {
		if (value != null && Arrays.stream(allowedValues).noneMatch(allowed -> allowed.name().equals(value))) {
			errors.add(messageUtil.getMessage(errorKey, new Object[] { PeopleUtil.joinEnumNames(allowedValues) }));
		}
	}

	private void validateDateInBulk(String value, PeopleMessageConstant errorKey, List<String> errors) {
		if (value != null && !DateTimeUtils.isValidYearMonthDayDate(value)) {
			errors.add(messageUtil.getMessage(errorKey));
		}
	}

	private void validateBulkDates(EmployeeBulkDto employeeBulkDto, List<String> errors) {
		validateDateInBulk(employeeBulkDto.getEmployeePersonalInfo().getBirthDate(),
				PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_BIRTH_DATE, errors);
		validateDateInBulk(employeeBulkDto.getJoinedDate(), PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_JOINED_DATE,
				errors);

		if (employeeBulkDto.getEmployeeProgression() != null) {
			validateDateInBulk(employeeBulkDto.getEmployeeProgression().getStartDate(),
					PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_CURRENT_EMPLOYMENT_START_DATE, errors);
		}

		if (employeeBulkDto.getEmployeePeriod() != null) {
			validateDateInBulk(employeeBulkDto.getEmployeePeriod().getStartDate(),
					PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_PROBATION_START_DATE, errors);
			validateDateInBulk(employeeBulkDto.getEmployeePeriod().getEndDate(),
					PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_PROBATION_END_DATE, errors);
		}
	}

	private void validateBulkEnums(EmployeeBulkDto employeeBulkDto, List<String> errors) {
		validateEnumInBulk(employeeBulkDto.getGender(), Gender.values(),
				PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_GENDER, errors);
		validateEnumInBulk(employeeBulkDto.getEmployeePersonalInfo().getMaritalStatus(), MaritalStatus.values(),
				PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_MARITAL_STATUS, errors);
		validateEnumInBulk(employeeBulkDto.getTitle(), Title.values(),
				PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_TITLE, errors);

		if (employeeBulkDto.getEmployeeEmergency() != null) {
			validateEnumInBulk(employeeBulkDto.getEmployeeEmergency().getEmergencyRelationship(),
					RelationshipTypes.values(), PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_EMERGENCY_RELATIONSHIP,
					errors);
		}
	}

	private void validateEmploymentAllocationInBulk(String employmentAllocation, List<String> errors) {
		if (employmentAllocation == null) {
			return;
		}
		if (Arrays.stream(EmploymentAllocation.values()).noneMatch(e -> e.name().equals(employmentAllocation))) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_EMPLOYMENT_ALLOCATION));
		}
	}

	private void validateCareerProgressionInBulk(EmployeeBulkDto employeeBulkDto, List<String> errors) {
		boolean hasEmploymentType = employeeBulkDto.getEmployeeType() != null
				&& !employeeBulkDto.getEmployeeType().isBlank();
		boolean hasJobFamily = employeeBulkDto.getJobFamily() != null && !employeeBulkDto.getJobFamily().isBlank();
		boolean hasJobTitle = employeeBulkDto.getJobTitle() != null && !employeeBulkDto.getJobTitle().isBlank();
		boolean hasStartDate = employeeBulkDto.getEmployeeProgression() != null
				&& employeeBulkDto.getEmployeeProgression().getStartDate() != null;

		validateEnumInBulk(employeeBulkDto.getEmployeeType(), EmploymentType.values(),
				PeopleMessageConstant.PEOPLE_ERROR_INVALID_BULK_EMPLOYMENT_TYPE, errors);

		boolean anyProvided = hasEmploymentType || hasJobFamily || hasJobTitle || hasStartDate;
		boolean allProvided = hasEmploymentType && hasJobFamily && hasJobTitle && hasStartDate;

		if (anyProvided && !allProvided) {
			List<String> missingFields = new ArrayList<>();
			if (!hasEmploymentType)
				missingFields.add(PeopleConstants.FIELD_EMPLOYMENT_TYPE);
			if (!hasJobFamily)
				missingFields.add(PeopleConstants.FIELD_JOB_FAMILY);
			if (!hasJobTitle)
				missingFields.add(PeopleConstants.FIELD_JOB_TITLE);
			if (!hasStartDate)
				missingFields.add(PeopleConstants.FIELD_CURRENT_EMPLOYMENT_START_DATE);
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_CAREER_PROGRESSION_FIELDS_EMPTY,
					new Object[] { String.join(", ", missingFields) }));
			return;
		}

		if (!allProvided) {
			return;
		}

		JobFamily jobFamily = jobFamilyDao.getJobFamilyByName(employeeBulkDto.getJobFamily());
		if (jobFamily == null) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_JOB_FAMILY_NOT_FOUND));
		}
		else {
			JobTitle jobTitle = jobFamilyDao.getJobTitleByNameAndJobFamily(employeeBulkDto.getJobTitle(),
					jobFamily.getJobFamilyId());
			if (jobTitle == null) {
				errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_JOB_TITLE_NOT_FOUND));
			}
		}
	}

	private Set<EmployeeManager> addNewManagers(EmployeeDetailsDto employeeDetailsDto, Employee finalEmployee) {
		Set<EmployeeManager> employeeManagers = new HashSet<>();

		if (employeeDetailsDto.getPrimaryManager() != null) {
			Employee manager = getManager(employeeDetailsDto.getPrimaryManager());

			if (manager != null) {
				addManagersToEmployee(manager, finalEmployee, employeeManagers, true);
			}

			if (employeeDetailsDto.getSecondaryManager() != null) {
				Employee secondaryManager = getManager(employeeDetailsDto.getSecondaryManager());
				if (manager != null && manager.equals(secondaryManager)) {
					throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_SECONDARY_MANAGER_DUPLICATE);
				}
				addManagersToEmployee(secondaryManager, finalEmployee, employeeManagers, false);
			}
		}

		return employeeManagers;
	}

	private void addManagersToEmployee(Employee manager, Employee finalEmployee, Set<EmployeeManager> employeeManagers,
			boolean directManager) {
		EmployeeManager employeeManager = createEmployeeManager(manager, finalEmployee, directManager);
		employeeManagers.add(employeeManager);
	}

	private Employee getManager(Long managerId) {
		return employeeDao.findEmployeeByEmployeeIdAndUserActiveNot(managerId, false)
			.orElseThrow(() -> new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_MANAGER_NOT_FOUND));
	}

	private EmployeeManager createEmployeeManager(Employee manager, Employee employee, boolean directManager) {
		EmployeeManager employeeManager = new EmployeeManager();
		employeeManager.setManager(manager);
		employeeManager.setEmployee(employee);
		employeeManager.setIsPrimaryManager(directManager);
		employeeManager.setManagerType(directManager ? ManagerType.PRIMARY : ManagerType.SECONDARY);
		return employeeManager;
	}

	private void saveEmployeePeriod(Employee finalEmployee, EmployeeBulkProbationPeriodDto probationPeriodDto) {
		EmployeePeriod employeePeriod = new EmployeePeriod();
		employeePeriod.setEmployee(finalEmployee);
		employeePeriod.setStartDate(PeopleUtil.toBulkDate(probationPeriodDto.getStartDate()));
		employeePeriod.setEndDate(PeopleUtil.toBulkDate(probationPeriodDto.getEndDate()));
		employeePeriod.setIsActive(true);
		employeePeriodDao.save(employeePeriod);
	}

	private Set<EmployeeTeam> getEmployeeTeamsByName(Set<String> teamName, Employee finalEmployee) {
		List<Team> teams = teamDao.findAllByTeamNameIn(teamName);

		if (teamName.size() != teams.size()) {
			log.info("addNewEmployee: Team ID(s) are not valid");
		}

		Set<EmployeeTeam> employeeTeams;
		if (!teams.isEmpty()) {
			employeeTeams = teams.parallelStream().map(team -> {
				EmployeeTeam employeeTeam = new EmployeeTeam();
				employeeTeam.setTeam(team);
				employeeTeam.setEmployee(finalEmployee);
				employeeTeam.setIsSupervisor(false);
				return employeeTeam;
			}).collect(Collectors.toSet());
		}
		else {
			throw new EntityNotFoundException(PeopleMessageConstant.PEOPLE_ERROR_TEAM_NOT_FOUND);
		}
		return employeeTeams;
	}

	private List<String> validateEmployeeBulkDto(EmployeeBulkDto employeeBulkDto) {
		List<String> errors = new ArrayList<>();

		validateMandatoryFields(employeeBulkDto, errors);

		if (employeeBulkDto.getTimeZone() != null && !employeeBulkDto.getTimeZone().isBlank()
				&& !DateTimeUtils.isValidTimeZone(employeeBulkDto.getTimeZone())) {
			errors.add(messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_INVALID_TIMEZONE));
		}

		if (employeeBulkDto.getIdentificationNo() != null)
			validateIdentificationNo(employeeBulkDto.getIdentificationNo(), errors);

		validateFirstName(employeeBulkDto.getFirstName(), errors);
		validateLastName(employeeBulkDto.getLastName(), errors);
		validateUserEmail(employeeBulkDto.getWorkEmail(), errors);
		validateUserSupervisor(employeeBulkDto.getPrimaryManager(), errors);
		validateRequestAuthorizerInBulk(employeeBulkDto, errors);
		validateCareerProgressionInBulk(employeeBulkDto, errors);
		validateEmploymentAllocationInBulk(employeeBulkDto.getEmploymentAllocation(), errors);
		validateBulkDates(employeeBulkDto, errors);
		validateBulkEnums(employeeBulkDto, errors);
		validateStateInBulk(employeeBulkDto.getEmployeePersonalInfo().getState(), errors);

		if (employeeBulkDto.getEmployeeEmergency() != null) {
			validateEmergencyContactName(employeeBulkDto.getEmployeeEmergency().getName(), errors);
			validatePhoneNumberInBulk(employeeBulkDto.getEmployeeEmergency().getContactNo(), errors);
		}
		if (employeeBulkDto.getPhone() != null)
			validatePhoneNumberInBulk(employeeBulkDto.getPhone(), errors);
		if (employeeBulkDto.getEmployeeEmergency() != null
				&& employeeBulkDto.getEmployeeEmergency().getContactNo() != null)
			validateEmergencyContactNumberInBulk(employeeBulkDto.getEmployeeEmergency().getContactNo(), errors);
		if (employeeBulkDto.getEmployeePersonalInfo().getNin() != null)
			validateNIN(employeeBulkDto.getEmployeePersonalInfo().getNin(), errors);
		if (employeeBulkDto.getAddressLine1() != null)
			validateAddressInBulk(employeeBulkDto.getAddressLine1(), errors);
		if (employeeBulkDto.getAddressLine2() != null)
			validateAddressInBulk(employeeBulkDto.getAddressLine2(), errors);
		validateCityInBulk(employeeBulkDto.getEmployeePersonalInfo().getCity(), errors);
		validatePassportNumber(employeeBulkDto.getEmployeePersonalInfo().getPassportNo(), errors);
		if (employeeBulkDto.getEmployeePersonalInfo().getSsn() != null) {
			validateSocialSecurityNumber(employeeBulkDto.getEmployeePersonalInfo().getSsn(), errors);
		}

		validateWorkLocationInBulk(employeeBulkDto.getWorkLocation(), errors);
		validateBusinessUnitInBulk(employeeBulkDto.getBusinessUnit(), errors);
		validatePayrollIdInBulk(employeeBulkDto.getPayrollId(), errors);
		validateTinInBulk(employeeBulkDto.getTin(), errors);

		return errors;
	}

	private List<EmployeeBulkDto> getOverFlowedEmployeeBulkDtoList(List<EmployeeBulkDto> employeeBulkDtoList,
			List<EmployeeBulkDto> validList) {
		return employeeBulkDtoList.stream().filter(e -> !validList.contains(e)).toList();
	}

	private List<CompletableFuture<Void>> createEmployeeTasks(List<EmployeeBulkDto> employeeBulkDtoList,
			ExecutorService executorService, List<EmployeeBulkResponseDto> results) {
		List<CompletableFuture<Void>> tasks = new ArrayList<>();
		List<List<EmployeeBulkDto>> chunkedEmployeeBulkData = CommonModuleUtils.chunkData(employeeBulkDtoList);
		TransactionTemplate transactionTemplate = getTransactionManagerTemplate();

		String tenant = bulkContextService.getContext();

		for (List<EmployeeBulkDto> employeeBulkChunkDtoList : chunkedEmployeeBulkData) {
			for (EmployeeBulkDto employeeBulkDto : employeeBulkChunkDtoList) {
				tasks.add(createEmployeeTask(employeeBulkDto, transactionTemplate, results, executorService, tenant));
			}
		}

		return tasks;
	}

	private CompletableFuture<Void> createEmployeeTask(EmployeeBulkDto employeeBulkDto,
			TransactionTemplate transactionTemplate, List<EmployeeBulkResponseDto> results,
			ExecutorService executorService, String tenant) {
		return CompletableFuture.runAsync(() -> {
			try {
				bulkContextService.setContext(tenant);
				String tempPassword = CommonModuleUtils.generateSecureRandomPassword();
				saveEmployeeInTransaction(employeeBulkDto, transactionTemplate, tempPassword);
				EmployeeBulkResponseDto bulkResponseDto = createSuccessResponse(employeeBulkDto,
						messageUtil.getMessage(PeopleMessageConstant.PEOPLE_SUCCESS_EMPLOYEE_ADDED));
				bulkResponseDto.setTempPassword(tempPassword);
				results.add(bulkResponseDto);
			}
			catch (DataIntegrityViolationException e) {
				handleDataIntegrityException(employeeBulkDto, e, results);
			}
			catch (ValidationException e) {
				handleValidationException(employeeBulkDto, e, results);
			}
			catch (Exception e) {
				handleGeneralException(employeeBulkDto, e, results);
			}
		}, executorService);
	}

	private void saveEmployeeInTransaction(EmployeeBulkDto employeeBulkDto, TransactionTemplate transactionTemplate,
			String tempPassword) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			protected void doInTransactionWithoutResult(@NonNull TransactionStatus status) {
				createNewEmployeeFromBulk(employeeBulkDto, tempPassword);
			}
		});
	}

	private void handleSuccessResponse(EmployeeBulkDto employeeBulkDto, String message,
			List<EmployeeBulkResponseDto> results) {
		log.warn("bulk employee added successfully : {}", employeeBulkDto.getWorkEmail());
		EmployeeBulkResponseDto bulkResponseDto = createSuccessResponse(employeeBulkDto, message);
		results.add(bulkResponseDto);
	}

	private void handleDataIntegrityException(EmployeeBulkDto employeeBulkDto, DataIntegrityViolationException e,
			List<EmployeeBulkResponseDto> results) {
		log.warn("addEmployeeBulk: data integrity violation exception occurred when saving : {}", e.getMessage());
		EmployeeBulkResponseDto bulkResponseDto = createErrorResponse(employeeBulkDto, e.getMessage());
		bulkResponseDto.setMessage(e.getMessage().contains("unique")
				? messageUtil.getMessage(PeopleMessageConstant.PEOPLE_ERROR_DUPLICATE_IDENTIFICATION_NO)
				: e.getMessage());
		results.add(bulkResponseDto);
	}

	@Override
	public void updateUserStatus(Long userId, AccountStatus status, boolean isDelete) {
		log.info("updateUserStatus: execution started");

		User user = userDao.findById(userId)
			.orElseThrow(() -> new ModuleException(CommonMessageConstant.COMMON_ERROR_USER_NOT_FOUND));
		Employee employee = user.getEmployee();

		if (status.equals(AccountStatus.TERMINATED) && employee.getAccountStatus() == AccountStatus.PENDING) {
			throw new ModuleException(PeopleMessageConstant.PEOPLE_ERROR_CANNOT_TERMINATE_PENDING_EMPLOYEE);
		}

		if (status.equals(AccountStatus.ACTIVE) && Boolean.FALSE.equals(user.getIsActive())) {
			employee.setAccountStatus(status);
			employee.setTerminationDate(null);
			user.setIsActive(true);

			userDao.save(user);
			applicationEventPublisher.publishEvent(new UserReactivatedEvent(this, user));
			updateSubscriptionQuantity(1L, true);
			userVersionService.upgradeUserVersion(user.getUserId(), VersionType.MAJOR);
			invalidateUserCache();
			invalidateUserAuthPicCache();
			log.info("updateUserStatus: execution ended - user activated");
			return;
		}

		if (status.equals(AccountStatus.ACTIVE) && Boolean.TRUE.equals(user.getIsActive())) {
			log.info("updateUserStatus: user is already active, no action needed");
			return;
		}

		if (!status.equals(AccountStatus.ACTIVE) && !Boolean.TRUE.equals(user.getIsActive())) {
			throw new ModuleException(CommonMessageConstant.COMMON_ERROR_USER_ACCOUNT_DEACTIVATED);
		}

		if (!teamDao.findTeamsManagedByUser(user.getUserId(), true).isEmpty()) {
			throw new ModuleException(CommonMessageConstant.COMMON_ERROR_TEAM_EMPLOYEE_SUPERVISING_TEAMS);
		}

		if (employeeDao.countEmployeesByPrimaryManagerId(user.getUserId()) > 0) {
			throw new ModuleException(CommonMessageConstant.COMMON_ERROR_EMPLOYEE_SUPERVISING_EMPLOYEES);
		}

		// clears team relationships
		if (!employee.getEmployeeTeams().isEmpty()) {
			employee.getEmployeeTeams().clear();
		}

		// clears manager relationships
		if (!employee.getEmployeeManagers().isEmpty()) {
			employee.getEmployeeManagers().clear();
		}
		employee.setRequestAuthorizer(null);

		// deletes other manager relationships
		List<EmployeeManager> managedEmployees = employeeManagerDao.findByManager(employee);
		if (!managedEmployees.isEmpty()) {
			employeeManagerDao.deleteAll(managedEmployees);
		}

		clearRequestAuthorizerAssignments(employee);

		employee.setJobTitle(null);
		employee.setJobFamily(null);
		employee.setAccountStatus(status);
		employee.setTerminationDate(timeZoneService.currentOrganizationDate());

		user.setIsActive(false);

		if (isDelete) {
			user.setEmail(DateTimeUtils.concatPrefixWithTimestamp(PeopleConstants.DELETED_PREFIX) + user.getEmail());
		}
		else {
			peopleEmailService.sendUserTerminationEmail(user);
		}

		userDao.save(user);
		applicationEventPublisher.publishEvent(new UserDeactivatedEvent(this, user));

		updateSubscriptionQuantity(1L, false);
		userVersionService.upgradeUserVersion(user.getUserId(), VersionType.MAJOR);
		invalidateUserCache();
		invalidateUserAuthPicCache();
	}

	/**
	 * Applies role-based restrictions to EmployeeDetailedResponseDto. Used by /me
	 * endpoint and directory list to strip sensitive fields based on the current user's
	 * role.
	 */
	protected void applyRoleBasedRestrictionsToDetailedDto(EmployeeDetailedResponseDto dto) {
		Set<String> userRoles = userService.getCurrentUserRoles();

		String roleSuperAdmin = AuthConstants.AUTH_ROLE + Role.SUPER_ADMIN.name();
		String rolePeopleAdmin = AuthConstants.AUTH_ROLE + Role.PEOPLE_ADMIN.name();
		String rolePeopleManager = AuthConstants.AUTH_ROLE + Role.PEOPLE_MANAGER.name();

		if (userRoles.contains(roleSuperAdmin) || userRoles.contains(rolePeopleAdmin)
				|| userRoles.contains(rolePeopleManager)) {
			return;
		}

		// Regular employee: hide system permissions
		dto.setEmployeeRole(null);
	}

}
