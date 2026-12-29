package com.skapp.community.peopleplanner.repository.impl;

import com.skapp.community.common.model.Auditable_;
import com.skapp.community.common.model.User;
import com.skapp.community.common.model.User_;
import com.skapp.community.common.model.WorkLocation;
import com.skapp.community.common.model.WorkLocation_;
import com.skapp.community.common.type.CriteriaBuilderSqlFunction;
import com.skapp.community.common.type.Role;
import com.skapp.community.leaveplanner.model.LeaveRequest;
import com.skapp.community.leaveplanner.model.LeaveRequest_;
import com.skapp.community.leaveplanner.payload.AdminOnLeaveDto;
import com.skapp.community.leaveplanner.payload.EmployeeLeaveRequestDto;
import com.skapp.community.leaveplanner.payload.EmployeesOnLeaveFilterDto;
import com.skapp.community.leaveplanner.type.LeaveRequestStatus;
import com.skapp.community.leaveplanner.type.ManagerType;
import com.skapp.community.peopleplanner.constant.PeopleConstants;
import com.skapp.community.peopleplanner.model.Employee;
import com.skapp.community.peopleplanner.model.EmployeeManager;
import com.skapp.community.peopleplanner.model.EmployeeManager_;
import com.skapp.community.peopleplanner.model.EmployeePersonalInfo;
import com.skapp.community.peopleplanner.model.EmployeePersonalInfo_;
import com.skapp.community.peopleplanner.model.EmployeeRole;
import com.skapp.community.peopleplanner.model.EmployeeRole_;
import com.skapp.community.peopleplanner.model.EmployeeTeam;
import com.skapp.community.peopleplanner.model.EmployeeTeam_;
import com.skapp.community.peopleplanner.model.Employee_;
import com.skapp.community.peopleplanner.model.JobFamily_;
import com.skapp.community.peopleplanner.model.Team;
import com.skapp.community.peopleplanner.model.Team_;
import com.skapp.community.peopleplanner.payload.request.EmployeeExportFilterDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeFilterDto;
import com.skapp.community.peopleplanner.payload.request.EmployeeFilterDtoV2;
import com.skapp.community.peopleplanner.payload.request.PermissionFilterDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeCountDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeEmailIdDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeManagerDto;
import com.skapp.community.peopleplanner.payload.response.EmployeeTeamDto;
import com.skapp.community.peopleplanner.payload.response.PrimarySecondaryOrTeamSupervisorResponseDto;
import com.skapp.community.peopleplanner.repository.EmployeeRepository;
import com.skapp.community.peopleplanner.type.AccountStatus;
import com.skapp.community.peopleplanner.type.BirthdayNotificationScope;
import com.skapp.community.peopleplanner.type.EmployeeSort;
import com.skapp.community.peopleplanner.type.EmploymentAllocation;
import com.skapp.community.peopleplanner.type.EmploymentType;
import com.skapp.community.peopleplanner.type.Gender;
import com.skapp.community.peopleplanner.util.PeopleUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class EmployeeRepositoryImpl implements EmployeeRepository {

	private final EntityManager entityManager;

	@Override
	public Optional<Employee> findEmployeeByEmployeeIdAndUserActiveNot(Long employeeId, boolean activeState) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();
		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.equal(root.get(Employee_.employeeId), employeeId));
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), activeState));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		return query.getResultList().stream().findFirst();
	}

	@Override
	public Page<Employee> findEmployees(EmployeeFilterDto employeeFilterDto, Pageable page) {
		return findFilteredEmployees(employeeFilterDto, null, page);
	}

	@Override
	public Page<Employee> findEmployeesAmong(EmployeeFilterDto employeeFilterDto, List<Long> employeeIds,
			Pageable page) {
		return findFilteredEmployees(employeeFilterDto, employeeIds, page);
	}

	private Page<Employee> findFilteredEmployees(EmployeeFilterDto employeeFilterDto, List<Long> employeeIds,
			Pageable page) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, User> userJoin = root.join(Employee_.user);
		Join<Employee, EmployeePersonalInfo> personalInfoJoin = root.join((Employee_.personalInfo), JoinType.LEFT);
		Join<Employee, EmployeeRole> roleJoin = root.join((Employee_.employeeRole));

		List<Predicate> predicates = new ArrayList<>();

		predicates.add(criteriaBuilder.notEqual(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.DELETED));
		predicates.add(criteriaBuilder.or(roleJoin.get(EmployeeRole_.PM_ROLE).isNull(),
				criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE)));

		if (employeeIds != null) {
			predicates.add(employeeIds.isEmpty() ? criteriaBuilder.disjunction()
					: root.get(Employee_.employeeId).in(employeeIds));
		}

		if (employeeFilterDto.getRole() != null && !employeeFilterDto.getRole().isEmpty()) {
			predicates
				.add(root.get(Employee_.JOB_FAMILY).get(JobFamily_.JOB_FAMILY_ID).in(employeeFilterDto.getRole()));
		}

		if (employeeFilterDto.getTeam() != null && !employeeFilterDto.getTeam().isEmpty()) {
			Join<Employee, EmployeeTeam> employeeTeam = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeam.get(EmployeeTeam_.TEAM).get(Team_.TEAM_ID).in(employeeFilterDto.getTeam()));
		}

		if (employeeFilterDto.getNationality() != null && !employeeFilterDto.getNationality().isEmpty()) {
			predicates
				.add(personalInfoJoin.get(EmployeePersonalInfo_.NATIONALITY).in(employeeFilterDto.getNationality()));
		}

		if (employeeFilterDto.getGender() != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.GENDER), employeeFilterDto.getGender()));
		}

		if (employeeFilterDto.getEmploymentTypes() != null && !employeeFilterDto.getEmploymentTypes().isEmpty()) {
			predicates.add(root.get(Employee_.EMPLOYMENT_TYPE).in(employeeFilterDto.getEmploymentTypes()));
		}

		if (employeeFilterDto.getAccountStatus() != null && !employeeFilterDto.getAccountStatus().isEmpty()) {
			predicates.add(root.get(Employee_.ACCOUNT_STATUS).in(employeeFilterDto.getAccountStatus()));
		}

		if (employeeFilterDto.getEmploymentAllocations() != null
				&& !employeeFilterDto.getEmploymentAllocations().isEmpty()) {
			predicates.add(root.get(Employee_.EMPLOYMENT_ALLOCATION).in(employeeFilterDto.getEmploymentAllocations()));
		}

		if (employeeFilterDto.getWorkLocationIds() != null && !employeeFilterDto.getWorkLocationIds().isEmpty()) {
			Join<Employee, WorkLocation> workLocationJoin = root.join(Employee_.workLocation, JoinType.LEFT);
			Predicate workLocationPredicate = workLocationJoin.get(WorkLocation_.workLocationId)
				.in(employeeFilterDto.getWorkLocationIds());
			if (employeeFilterDto.getWorkLocationIds().contains(PeopleConstants.UNASSIGNED_WORK_LOCATION_ID)) {
				workLocationPredicate = criteriaBuilder.or(workLocationPredicate,
						workLocationJoin.get(WorkLocation_.workLocationId).isNull());
			}
			predicates.add(workLocationPredicate);
		}

		if (employeeFilterDto.getSearchKeyword() != null && !employeeFilterDto.getSearchKeyword().isEmpty()) {
			predicates.add(findByEmailName(employeeFilterDto.getSearchKeyword(), criteriaBuilder, root, userJoin));
		}

		if (employeeFilterDto.getPermissions() != null && !employeeFilterDto.getPermissions().isEmpty()) {
			Predicate attendanceRolePredicate = roleJoin.get(EmployeeRole_.ATTENDANCE_ROLE)
				.in(employeeFilterDto.getPermissions());
			Predicate peopleRolePredicate = roleJoin.get(EmployeeRole_.PEOPLE_ROLE)
				.in(employeeFilterDto.getPermissions());
			Predicate leaveRolePredicate = roleJoin.get(EmployeeRole_.LEAVE_ROLE)
				.in(employeeFilterDto.getPermissions());

			Predicate rolePredicate = criteriaBuilder.or(attendanceRolePredicate, peopleRolePredicate,
					leaveRolePredicate);
			predicates.add(rolePredicate);
			predicates.add(criteriaBuilder.equal(roleJoin.get(EmployeeRole_.IS_SUPER_ADMIN), false));
		}

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);

		if (employeeFilterDto.getSearchKeyword() != null && !employeeFilterDto.getSearchKeyword().isEmpty()) {
			List<Order> orderList = new ArrayList<>();
			Order sortingOrder = criteriaBuilder.asc(criteriaBuilder.selectCase()
				.when(criteriaBuilder.like(root.get(Employee_.FIRST_NAME),
						PeopleUtil.getSearchString(employeeFilterDto.getSearchKeyword())), 1)
				.when(criteriaBuilder.like(root.get(Employee_.LAST_NAME),
						PeopleUtil.getSearchString(employeeFilterDto.getSearchKeyword())), 2)
				.when(criteriaBuilder.like(userJoin.get(User_.EMAIL),
						PeopleUtil.getSearchString(employeeFilterDto.getSearchKeyword())), 3)
				.otherwise(4));
			orderList.add(sortingOrder);
			orderList.addAll(QueryUtils.toOrders(page.getSort(), root, criteriaBuilder));
			criteriaQuery.orderBy(orderList);
		}
		else {
			criteriaQuery.distinct(true);
			criteriaQuery.orderBy(QueryUtils.toOrders(page.getSort(), root, criteriaBuilder));
		}

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);

		int totalRows = query.getResultList().size();
		query.setFirstResult(page.getPageNumber() * page.getPageSize());
		query.setMaxResults(page.getPageSize());

		return new PageImpl<>(query.getResultList(), page, totalRows);
	}

	@Override
	public List<Employee> findEmployees(List<Long> employeeIds, String searchTerm, Set<AccountStatus> accountStatuses) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, User> userJoin = root.join(Employee_.user, JoinType.LEFT);
		Join<Employee, EmployeeRole> roleJoin = root.join((Employee_.employeeRole));

		List<Predicate> predicates = new ArrayList<>();

		predicates.add(criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE));

		if (accountStatuses != null && !accountStatuses.isEmpty()) {
			predicates.add(root.get(Employee_.accountStatus).in(accountStatuses));
		}

		if (searchTerm != null && !searchTerm.trim().isEmpty()) {
			String searchPattern = "%" + searchTerm.trim().toLowerCase() + "%";

			List<Predicate> searchPredicates = new ArrayList<>();
			searchPredicates
				.add(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.firstName)), searchPattern));

			searchPredicates
				.add(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.lastName)), searchPattern));

			searchPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(userJoin.get(User_.email)), searchPattern));

			predicates.add(criteriaBuilder.or(searchPredicates.toArray(new Predicate[0])));
		}
		else if (employeeIds != null && !employeeIds.isEmpty()) {
			predicates.add(root.get(Employee_.employeeId).in(employeeIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(root);
		criteriaQuery.distinct(true);
		criteriaQuery.orderBy(criteriaBuilder.asc(root.get(Employee_.firstName)),
				criteriaBuilder.asc(root.get(Employee_.lastName)));

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		return query.getResultList();
	}

	@Override
	public List<Employee> findEmployeesIncludingGuests(List<Long> employeeIds, String searchTerm,
			Set<AccountStatus> accountStatuses) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, User> userJoin = root.join(Employee_.user, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();

		if (accountStatuses != null && !accountStatuses.isEmpty()) {
			predicates.add(root.get(Employee_.accountStatus).in(accountStatuses));
		}

		if (searchTerm != null && !searchTerm.trim().isEmpty()) {
			String searchPattern = "%" + searchTerm.trim().toLowerCase() + "%";

			List<Predicate> searchPredicates = new ArrayList<>();
			searchPredicates
				.add(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.firstName)), searchPattern));

			searchPredicates
				.add(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.lastName)), searchPattern));

			searchPredicates.add(criteriaBuilder.like(criteriaBuilder.lower(userJoin.get(User_.email)), searchPattern));

			predicates.add(criteriaBuilder.or(searchPredicates.toArray(new Predicate[0])));
		}
		else if (employeeIds != null && !employeeIds.isEmpty()) {
			predicates.add(root.get(Employee_.employeeId).in(employeeIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(root);
		criteriaQuery.distinct(true);
		criteriaQuery.orderBy(criteriaBuilder.asc(root.get(Employee_.firstName)),
				criteriaBuilder.asc(root.get(Employee_.lastName)));

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		return query.getResultList();
	}

	@Override
	public List<Employee> findEmployeesForExport(EmployeeExportFilterDto employeeExportFilterDto) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		root.fetch(Employee_.personalInfo, JoinType.LEFT);
		root.fetch(Employee_.employeeEmergencies, JoinType.LEFT);
		Join<Employee, User> userJoin = root.join(Employee_.user);
		Join<Employee, EmployeePersonalInfo> personalInfoJoin = root.join(Employee_.personalInfo, JoinType.LEFT);
		Join<Employee, EmployeeRole> roleJoin = root.join((Employee_.employeeRole));

		List<Predicate> predicates = new ArrayList<>();

		predicates.add(criteriaBuilder.notEqual(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.DELETED));
		predicates.add(criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE));

		if (employeeExportFilterDto.getRole() != null && !employeeExportFilterDto.getRole().isEmpty()) {
			predicates.add(
					root.get(Employee_.JOB_FAMILY).get(JobFamily_.JOB_FAMILY_ID).in(employeeExportFilterDto.getRole()));
		}

		if (employeeExportFilterDto.getTeam() != null && !employeeExportFilterDto.getTeam().isEmpty()) {
			Join<Employee, EmployeeTeam> employeeTeam = root.join(Employee_.employeeTeams);
			predicates
				.add(employeeTeam.get(EmployeeTeam_.TEAM).get(Team_.TEAM_ID).in(employeeExportFilterDto.getTeam()));
		}

		if (employeeExportFilterDto.getNationality() != null && !employeeExportFilterDto.getNationality().isEmpty()) {
			predicates.add(personalInfoJoin.get(EmployeePersonalInfo_.NATIONALITY)
				.in(employeeExportFilterDto.getNationality()));
		}

		if (employeeExportFilterDto.getGender() != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.GENDER), employeeExportFilterDto.getGender()));
		}

		if (employeeExportFilterDto.getEmploymentTypes() != null
				&& !employeeExportFilterDto.getEmploymentTypes().isEmpty()) {
			predicates.add(root.get(Employee_.EMPLOYMENT_TYPE).in(employeeExportFilterDto.getEmploymentTypes()));
		}

		if (employeeExportFilterDto.getAccountStatus() != null
				&& !employeeExportFilterDto.getAccountStatus().isEmpty()) {
			predicates.add(root.get(Employee_.ACCOUNT_STATUS).in(employeeExportFilterDto.getAccountStatus()));
		}

		if (employeeExportFilterDto.getEmploymentAllocations() != null
				&& !employeeExportFilterDto.getEmploymentAllocations().isEmpty()) {
			predicates
				.add(root.get(Employee_.EMPLOYMENT_ALLOCATION).in(employeeExportFilterDto.getEmploymentAllocations()));
		}

		if (employeeExportFilterDto.getSearchKeyword() != null
				&& !employeeExportFilterDto.getSearchKeyword().isEmpty()) {
			predicates
				.add(findByEmailName(employeeExportFilterDto.getSearchKeyword(), criteriaBuilder, root, userJoin));
		}

		if (employeeExportFilterDto.getPermissions() != null && !employeeExportFilterDto.getPermissions().isEmpty()) {
			Predicate attendanceRolePredicate = roleJoin.get(EmployeeRole_.ATTENDANCE_ROLE)
				.in(employeeExportFilterDto.getPermissions());
			Predicate peopleRolePredicate = roleJoin.get(EmployeeRole_.PEOPLE_ROLE)
				.in(employeeExportFilterDto.getPermissions());
			Predicate leaveRolePredicate = roleJoin.get(EmployeeRole_.LEAVE_ROLE)
				.in(employeeExportFilterDto.getPermissions());
			Predicate pmRolePredicate = roleJoin.get(EmployeeRole_.PM_ROLE)
				.in(employeeExportFilterDto.getPermissions());

			Predicate rolePredicate = criteriaBuilder.or(attendanceRolePredicate, peopleRolePredicate,
					leaveRolePredicate, pmRolePredicate);
			predicates.add(rolePredicate);
			predicates.add(criteriaBuilder.equal(roleJoin.get(EmployeeRole_.IS_SUPER_ADMIN), false));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));

		List<Order> orderList = new ArrayList<>();
		if (employeeExportFilterDto.getSearchKeyword() != null
				&& !employeeExportFilterDto.getSearchKeyword().isEmpty()) {
			Order sortingOrder = criteriaBuilder.asc(criteriaBuilder.selectCase()
				.when(criteriaBuilder.like(root.get(Employee_.FIRST_NAME),
						PeopleUtil.getSearchString(employeeExportFilterDto.getSearchKeyword())), 1)
				.when(criteriaBuilder.like(root.get(Employee_.LAST_NAME),
						PeopleUtil.getSearchString(employeeExportFilterDto.getSearchKeyword())), 2)
				.when(criteriaBuilder.like(userJoin.get(User_.EMAIL),
						PeopleUtil.getSearchString(employeeExportFilterDto.getSearchKeyword())), 3)
				.otherwise(4));
			orderList.add(sortingOrder);
		}

		if (employeeExportFilterDto.getSortKey() != null && employeeExportFilterDto.getSortOrder() != null) {
			if (employeeExportFilterDto.getSortKey() == EmployeeSort.NAME) {
				if (employeeExportFilterDto.getSortOrder() == Sort.Direction.ASC) {
					orderList.add(criteriaBuilder.asc(root.get(Employee_.FIRST_NAME)));
					orderList.add(criteriaBuilder.asc(root.get(Employee_.LAST_NAME)));
				}
				else {
					orderList.add(criteriaBuilder.desc(root.get(Employee_.FIRST_NAME)));
					orderList.add(criteriaBuilder.desc(root.get(Employee_.LAST_NAME)));
				}
			}
			else {
				if (employeeExportFilterDto.getSortOrder() == Sort.Direction.ASC) {
					orderList.add(criteriaBuilder.asc(root.get(employeeExportFilterDto.getSortKey().toString())));
				}
				else {
					orderList.add(criteriaBuilder.desc(root.get(employeeExportFilterDto.getSortKey().toString())));
				}
			}
		}

		criteriaQuery.distinct(true);
		criteriaQuery.orderBy(orderList);

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);

		return query.getResultList();
	}

	@Override
	public List<EmployeeTeamDto> findTeamsByEmployees(List<Long> employeeIDs) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<EmployeeTeamDto> criteriaQuery = criteriaBuilder.createQuery(EmployeeTeamDto.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, EmployeeTeam> employeeTeam = root.join(Employee_.employeeTeams);
		Join<EmployeeTeam, Team> team = employeeTeam.join(EmployeeTeam_.TEAM);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(root.get(Employee_.EMPLOYEE_ID).in(employeeIDs));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);
		criteriaQuery.multiselect(root.get(Employee_.EMPLOYEE_ID), team);
		TypedQuery<EmployeeTeamDto> typedQuery = entityManager.createQuery(criteriaQuery);
		return typedQuery.getResultList();
	}

	@Override
	public List<EmployeeManagerDto> findManagersByEmployeeIds(List<Long> employeeId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<EmployeeManagerDto> criteriaQuery = criteriaBuilder.createQuery(EmployeeManagerDto.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, EmployeeManager> managers = root.join(Employee_.employeeManagers);
		Join<EmployeeManager, Employee> manEmp = managers.join(EmployeeManager_.MANAGER);
		Join<Employee, User> userJoin = root.join(Employee_.user);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add((root.get(Employee_.employeeId).in(employeeId)));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);
		criteriaQuery.multiselect(root.get(Employee_.employeeId), manEmp);
		TypedQuery<EmployeeManagerDto> typedQuery = entityManager.createQuery(criteriaQuery);
		return typedQuery.getResultList();
	}

	@Override
	public EmployeeCountDto getLoginPendingEmployeeCount() {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, User> userJoin = root.join(Employee_.user);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(criteriaBuilder.equal(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.PENDING));
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));

		buildEnterprisePredicates(criteriaBuilder, root, predicates);

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);

		return new EmployeeCountDto(query.getSingleResult());
	}

	@Override
	public List<Employee> findEmployeeByNameEmail(String keyword, PermissionFilterDto permissionFilterDto) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);
		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.EMPLOYEE_ROLE, JoinType.LEFT);

		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add(PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, roleJoin));

		if (keyword != null && !keyword.trim().isEmpty()) {
			predicates.add(findByEmailName(keyword, criteriaBuilder, root, userJoin));
		}

		if (permissionFilterDto != null && permissionFilterDto.getUserRole() != null) {
			int minAttendancePrivilege = 0;
			int minLeavePrivilege = 0;
			int minPeoplePrivilege = 0;

			switch (permissionFilterDto.getUserRole()) {
				case EMPLOYEES -> {
					minAttendancePrivilege = 1;
					minLeavePrivilege = 1;
					minPeoplePrivilege = 1;
				}
				case MANAGERS -> {
					minAttendancePrivilege = 2;
					minLeavePrivilege = 2;
					minPeoplePrivilege = 2;
				}
				case SUPER_ADMIN -> {
					minAttendancePrivilege = 3;
					minLeavePrivilege = 3;
					minPeoplePrivilege = 3;
				}
			}

			predicates.add(criteriaBuilder
				.greaterThanOrEqualTo(criteriaBuilder.selectCase(roleJoin.get(EmployeeRole_.attendanceRole))
					.when(Role.ATTENDANCE_ADMIN, 3)
					.when(Role.ATTENDANCE_MANAGER, 2)
					.when(Role.ATTENDANCE_EMPLOYEE, 1)
					.otherwise(0)
					.as(Integer.class), criteriaBuilder.literal(minAttendancePrivilege)));

			predicates.add(criteriaBuilder
				.greaterThanOrEqualTo(criteriaBuilder.selectCase(roleJoin.get(EmployeeRole_.leaveRole))
					.when(Role.LEAVE_ADMIN, 3)
					.when(Role.LEAVE_MANAGER, 2)
					.when(Role.LEAVE_EMPLOYEE, 1)
					.otherwise(0)
					.as(Integer.class), criteriaBuilder.literal(minLeavePrivilege)));

			predicates.add(criteriaBuilder
				.greaterThanOrEqualTo(criteriaBuilder.selectCase(roleJoin.get(EmployeeRole_.peopleRole))
					.when(Role.PEOPLE_ADMIN, 3)
					.when(Role.PEOPLE_MANAGER, 2)
					.when(Role.PEOPLE_EMPLOYEE, 1)
					.otherwise(0)
					.as(Integer.class), criteriaBuilder.literal(minPeoplePrivilege)));
		}

		if (permissionFilterDto != null && permissionFilterDto.getSelectedEmployeeId() != null) {
			predicates.add(notExistingSupervisorPredicate(permissionFilterDto.getSelectedEmployeeId(), criteriaBuilder,
					criteriaQuery, root));
		}

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);

		List<Order> orderList = new ArrayList<>();
		if (keyword != null && !keyword.trim().isEmpty()) {
			Order sortingOrder = criteriaBuilder.asc(criteriaBuilder.selectCase()
				.when(criteriaBuilder.like(root.get("firstName"), PeopleUtil.getSearchString(keyword)), 1)
				.when(criteriaBuilder.like(root.get("lastName"), PeopleUtil.getSearchString(keyword)), 2)
				.when(criteriaBuilder.like(userJoin.get("email"), PeopleUtil.getSearchString(keyword)), 3)
				.otherwise(4));
			orderList.add(sortingOrder);
		}
		else {
			orderList.add(criteriaBuilder.asc(root.get(Employee_.FIRST_NAME)));
		}
		criteriaQuery.orderBy(orderList);

		TypedQuery<Employee> typedQuery = entityManager.createQuery(criteriaQuery);
		if (permissionFilterDto != null && permissionFilterDto.getLimit() != null) {
			typedQuery.setMaxResults(permissionFilterDto.getLimit());
		}
		return typedQuery.getResultList();
	}

	@Override
	public Employee findEmployeeByEmail(String email) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, User> userJoin = root.join(Employee_.user);

		Predicate emailPredicate = criteriaBuilder.equal(userJoin.get(User_.email), email);
		criteriaQuery.where(emailPredicate);

		TypedQuery<Employee> typedQuery = entityManager.createQuery(criteriaQuery);

		List<Employee> results = typedQuery.getResultList();
		return results.isEmpty() ? null : results.getFirst();
	}

	@Override
	public AdminOnLeaveDto findAllEmployeesOnLeave(EmployeesOnLeaveFilterDto filterDto, Long currentUserId,
			boolean isLeaveAdmin) {
		if (filterDto.getTeamIds() == null || filterDto.getTeamIds().isEmpty()) {
			return new AdminOnLeaveDto(0L, 0L);
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<AdminOnLeaveDto> criteriaQuery = criteriaBuilder.createQuery(AdminOnLeaveDto.class);
		Root<LeaveRequest> root = criteriaQuery.from(LeaveRequest.class);

		Join<LeaveRequest, Employee> employee = root.join(LeaveRequest_.employee);
		List<Predicate> predicates = new ArrayList<>();

		Subquery<Long> totalEmployeesSubquery = criteriaQuery.subquery(Long.class);
		Root<Employee> totalEmployeeRoot = totalEmployeesSubquery.from(Employee.class);
		Join<Employee, User> userJoin = totalEmployeeRoot.join(Employee_.user);
		Join<Employee, EmployeeRole> totalEmployeeRoleJoin = totalEmployeeRoot.join(Employee_.employeeRole,
				JoinType.LEFT);

		Subquery<Long> employeesOnLeaveSubquery = criteriaQuery.subquery(Long.class);
		Root<LeaveRequest> leaveRoot = employeesOnLeaveSubquery.from(LeaveRequest.class);
		employeesOnLeaveSubquery.select(leaveRoot.get(LeaveRequest_.employee).get(Employee_.employeeId))
			.where(criteriaBuilder.and(
					criteriaBuilder.lessThanOrEqualTo(leaveRoot.get(LeaveRequest_.startDate), filterDto.getDate()),
					criteriaBuilder.greaterThanOrEqualTo(leaveRoot.get(LeaveRequest_.endDate), filterDto.getDate()),
					leaveRoot.get(LeaveRequest_.status).in(LeaveRequestStatus.APPROVED, LeaveRequestStatus.PENDING)));

		if (filterDto.getTeamIds().contains(-1L)) {
			if (isLeaveAdmin) {
				totalEmployeesSubquery.select(criteriaBuilder.countDistinct(totalEmployeeRoot))
					.where(criteriaBuilder.and(criteriaBuilder.equal(userJoin.get(User_.isActive), true),
							PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, totalEmployeeRoleJoin),
							criteriaBuilder
								.not(totalEmployeeRoot.get(Employee_.employeeId).in(employeesOnLeaveSubquery))));
			}
			else {
				Subquery<Long> managedEmployeesSubquery = criteriaQuery.subquery(Long.class);
				Root<EmployeeManager> managerRoot = managedEmployeesSubquery.from(EmployeeManager.class);
				managedEmployeesSubquery.select(managerRoot.get(EmployeeManager_.employee).get(Employee_.employeeId))
					.where(criteriaBuilder.equal(managerRoot.get(EmployeeManager_.manager).get(Employee_.employeeId),
							currentUserId));

				Subquery<Long> supervisedTeamsSubquery = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> supervisorTeamRoot = supervisedTeamsSubquery.from(EmployeeTeam.class);
				supervisedTeamsSubquery.select(supervisorTeamRoot.get(EmployeeTeam_.team).get(Team_.teamId))
					.where(criteriaBuilder.and(criteriaBuilder
						.equal(supervisorTeamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId), currentUserId),
							criteriaBuilder.isTrue(supervisorTeamRoot.get(EmployeeTeam_.isSupervisor))));

				Subquery<Long> teamMembersSubquery = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> teamRoot = teamMembersSubquery.from(EmployeeTeam.class);
				teamMembersSubquery.select(teamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId))
					.where(teamRoot.get(EmployeeTeam_.team).get(Team_.teamId).in(supervisedTeamsSubquery));

				Subquery<Long> employeesSubquery = criteriaQuery.subquery(Long.class);
				Root<Employee> employeeRoot = employeesSubquery.from(Employee.class);
				employeesSubquery.select(employeeRoot.get(Employee_.employeeId))
					.where(criteriaBuilder.or(employeeRoot.get(Employee_.employeeId).in(managedEmployeesSubquery),
							employeeRoot.get(Employee_.employeeId).in(teamMembersSubquery)));

				predicates.add(employee.get(Employee_.employeeId).in(employeesSubquery));

				totalEmployeesSubquery.select(criteriaBuilder.countDistinct(totalEmployeeRoot))
					.where(criteriaBuilder.and(criteriaBuilder.equal(userJoin.get(User_.isActive), true),
							PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, totalEmployeeRoleJoin),
							totalEmployeeRoot.get(Employee_.employeeId).in(employeesSubquery), criteriaBuilder
								.not(totalEmployeeRoot.get(Employee_.employeeId).in(employeesOnLeaveSubquery))));
			}
		}
		else {
			Join<Employee, EmployeeTeam> employeeTeamJoin = employee.join(Employee_.employeeTeams);
			Join<Employee, EmployeeTeam> totalEmployeeTeamJoin = totalEmployeeRoot.join(Employee_.employeeTeams);

			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(filterDto.getTeamIds()));

			totalEmployeesSubquery.select(criteriaBuilder.countDistinct(totalEmployeeRoot))
				.where(criteriaBuilder.and(
						totalEmployeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(filterDto.getTeamIds()),
						criteriaBuilder.equal(userJoin.get(User_.isActive), true),
						PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, totalEmployeeRoleJoin),
						criteriaBuilder.not(totalEmployeeRoot.get(Employee_.employeeId).in(employeesOnLeaveSubquery))));
		}

		if (filterDto.getDate() != null) {
			predicates.add(criteriaBuilder.and(
					criteriaBuilder.lessThanOrEqualTo(root.get(LeaveRequest_.startDate), filterDto.getDate()),
					criteriaBuilder.greaterThanOrEqualTo(root.get(LeaveRequest_.endDate), filterDto.getDate())));
		}

		predicates.add(root.get(LeaveRequest_.STATUS).in(LeaveRequestStatus.APPROVED, LeaveRequestStatus.PENDING));

		criteriaQuery.where(predicates.toArray(new Predicate[0]));

		criteriaQuery.multiselect(criteriaBuilder.countDistinct(employee), totalEmployeesSubquery);

		return entityManager.createQuery(criteriaQuery).getSingleResult();
	}

	@Override
	public List<Long> findEmployeeIdsByManagerId(Long managerId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, EmployeeManager> empJoin = root.join(Employee_.employeeManagers);
		Join<EmployeeManager, Employee> empMan = empJoin.join(EmployeeManager_.manager);
		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add(criteriaBuilder.equal(empMan.get(Employee_.employeeId), managerId));
		predicates.add(criteriaBuilder.notEqual(empJoin.get(EmployeeManager_.MANAGER_TYPE), ManagerType.INFORMANT));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);
		criteriaQuery.select(root.get(Employee_.employeeId));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);

		return query.getResultList();
	}

	@Override
	public List<Employee> findManagersByEmployeeIdAndLoggedInManagerId(@NonNull Long employeeId, Long managerId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> query = cb.createQuery(Employee.class);

		Root<EmployeeManager> root = query.from(EmployeeManager.class);

		Join<EmployeeManager, Employee> managerJoin = root.join(EmployeeManager_.manager);
		Join<Employee, User> userJoin = managerJoin.join(Employee_.user);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.equal(root.get(EmployeeManager_.employee).get(Employee_.employeeId), employeeId));
		predicates.add(cb.equal(managerJoin.get(Employee_.employeeId), managerId));
		predicates.add(cb.notEqual(userJoin.get(User_.isActive), false));

		query.select(managerJoin).distinct(true).where(predicates.toArray(new Predicate[0]));

		return entityManager.createQuery(query).getResultList();
	}

	@Override
	public boolean existsManagerForEmployee(Long employeeId, Long managerId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> query = cb.createQuery(Long.class);

		Root<EmployeeManager> root = query.from(EmployeeManager.class);

		Join<EmployeeManager, Employee> managerJoin = root.join(EmployeeManager_.manager);
		Join<Employee, User> userJoin = managerJoin.join(Employee_.user);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.equal(root.get(EmployeeManager_.employee).get(Employee_.employeeId), employeeId));
		predicates.add(cb.equal(managerJoin.get(Employee_.employeeId), managerId));
		predicates.add(cb.notEqual(userJoin.get(User_.isActive), false));

		query.select(cb.count(root)).where(predicates.toArray(new Predicate[0]));

		return entityManager.createQuery(query).getSingleResult() > 0;
	}

	@Override
	public List<EmployeeLeaveRequestDto> getEmployeesOnLeaveByTeam(EmployeesOnLeaveFilterDto filterDto,
			Long currentUserId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<EmployeeLeaveRequestDto> criteriaQuery = criteriaBuilder
			.createQuery(EmployeeLeaveRequestDto.class);
		Root<LeaveRequest> root = criteriaQuery.from(LeaveRequest.class);

		List<Predicate> predicates = new ArrayList<>();

		// Role-based subquery
		Subquery<String> leaveRoleSubquery = criteriaQuery.subquery(String.class);
		Root<EmployeeRole> employeeRoleRoot = leaveRoleSubquery.from(EmployeeRole.class);
		leaveRoleSubquery.select(employeeRoleRoot.get(EmployeeRole_.leaveRole).as(String.class))
			.where(criteriaBuilder.equal(employeeRoleRoot.get(EmployeeRole_.employee).get(Employee_.employeeId),
					currentUserId));

		Predicate isAdminPredicate = criteriaBuilder.equal(leaveRoleSubquery,
				criteriaBuilder.literal(Role.LEAVE_ADMIN.name()));

		// Initialize employeeJoin with a default value
		Join<LeaveRequest, Employee> employeeJoin = root.join(LeaveRequest_.employee);

		if (filterDto.getTeamIds() != null && !filterDto.getTeamIds().isEmpty()
				&& filterDto.getTeamIds().contains(-1L)) {
			// Handle `LEAVE_MANAGER` logic: Managed and supervised employees
			Subquery<Long> managedEmployeesSubquery = criteriaQuery.subquery(Long.class);
			Root<EmployeeManager> managerRoot = managedEmployeesSubquery.from(EmployeeManager.class);
			managedEmployeesSubquery.select(managerRoot.get(EmployeeManager_.employee).get(Employee_.employeeId))
				.where(criteriaBuilder.equal(managerRoot.get(EmployeeManager_.manager).get(Employee_.employeeId),
						currentUserId));

			Subquery<Long> supervisedTeamsSubquery = criteriaQuery.subquery(Long.class);
			Root<EmployeeTeam> supervisorTeamRoot = supervisedTeamsSubquery.from(EmployeeTeam.class);
			supervisedTeamsSubquery.select(supervisorTeamRoot.get(EmployeeTeam_.team).get(Team_.teamId))
				.where(criteriaBuilder.equal(supervisorTeamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId),
						currentUserId));

			Subquery<Long> teamMembersSubquery = criteriaQuery.subquery(Long.class);
			Root<EmployeeTeam> teamRoot = teamMembersSubquery.from(EmployeeTeam.class);
			teamMembersSubquery.select(teamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId))
				.where(teamRoot.get(EmployeeTeam_.team).get(Team_.teamId).in(supervisedTeamsSubquery));

			predicates.add(criteriaBuilder.or(isAdminPredicate,
					employeeJoin.get(Employee_.employeeId).in(managedEmployeesSubquery),
					employeeJoin.get(Employee_.employeeId).in(teamMembersSubquery)));
		}
		else if (filterDto.getTeamIds() != null && !filterDto.getTeamIds().isEmpty()) {
			// Filter by specific team IDs
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(LeaveRequest_.employee)
				.join(Employee_.employeeTeams);
			predicates.add(criteriaBuilder.and(criteriaBuilder.not(isAdminPredicate),
					employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(filterDto.getTeamIds())));
		}
		else {
			// Default to role-based filtering
			predicates.add(isAdminPredicate);
		}

		// Apply date filter
		if (filterDto.getDate() != null) {
			predicates.add(criteriaBuilder.equal(root.get(LeaveRequest_.startDate), filterDto.getDate()));
		}

		// Apply status filter
		predicates.add(root.get(LeaveRequest_.STATUS).in(LeaveRequestStatus.APPROVED, LeaveRequestStatus.PENDING));

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.multiselect(employeeJoin, root).distinct(true);

		TypedQuery<EmployeeLeaveRequestDto> typedQuery = entityManager.createQuery(criteriaQuery);
		return typedQuery.getResultList();
	}

	@Override
	public List<Employee> findInformantManagersByEmployeeID(Long employeeId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, EmployeeManager> managers = root.join(Employee_.employeeManagers);
		Join<EmployeeManager, Employee> manEmp = managers.join(EmployeeManager_.employee);
		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add(criteriaBuilder.equal(manEmp.get(Employee_.employeeId), employeeId));
		predicates.add(criteriaBuilder.equal(managers.get(EmployeeManager_.MANAGER_TYPE), ManagerType.INFORMANT));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		return query.getResultList();
	}

	@Override
	public Long countByIsActiveAndTeams(List<Long> teamIds, AccountStatus accountStatus) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.equal(userJoin.get(User_.isActive), true));
		predicates.add(criteriaBuilder.equal(root.get(Employee_.accountStatus), accountStatus));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public Long countByIsActiveAndTeamsAndCreatedAt(boolean isActive, List<Long> teamIds, int currentYear) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Expression<Integer> joinYear = criteriaBuilder.function("YEAR", Integer.class, root.get(Employee_.JOIN_DATE));
		Expression<Integer> terminationYear = criteriaBuilder.function("YEAR", Integer.class,
				root.get(Employee_.TERMINATION_DATE));

		if (isActive) {
			predicates.add(criteriaBuilder.equal(joinYear, currentYear));
			predicates.add(criteriaBuilder.or(criteriaBuilder.isNull(root.get(Employee_.TERMINATION_DATE)),
					criteriaBuilder.notEqual(terminationYear, currentYear)));
		}
		else {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.accountStatus), AccountStatus.TERMINATED));
			predicates.add(criteriaBuilder.and(criteriaBuilder.isNotNull(root.get(Employee_.TERMINATION_DATE)),
					criteriaBuilder.equal(terminationYear, currentYear)));
		}

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public Double findAverageAgeOfActiveEmployeesByTeamIds(List<Long> teamIds) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0.0;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> sumQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> sumRoot = sumQuery.from(Employee.class);
		List<Predicate> sumPredicates = new ArrayList<>();

		Join<Employee, User> sumUserJoin = sumRoot.join(Employee_.user);
		Join<Employee, EmployeePersonalInfo> sumPersonalInfoJoin = sumRoot.join(Employee_.personalInfo);

		sumPredicates.add(criteriaBuilder.equal(sumUserJoin.get(User_.isActive), true));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> sumEmployeeTeamJoin = sumRoot.join(Employee_.employeeTeams);
			sumPredicates.add(sumEmployeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		Predicate sumBirthDateIsNotNull = criteriaBuilder
			.isNotNull(sumPersonalInfoJoin.get(EmployeePersonalInfo_.birthDate));
		sumPredicates.add(sumBirthDateIsNotNull);

		Expression<Integer> sumBirthYear = criteriaBuilder.function("YEAR", Integer.class,
				sumPersonalInfoJoin.get(EmployeePersonalInfo_.birthDate));
		Expression<Integer> sumCurrentYear = criteriaBuilder.function("YEAR", Integer.class,
				criteriaBuilder.currentDate());
		Expression<Integer> sumAge = criteriaBuilder.diff(sumCurrentYear, sumBirthYear);

		sumQuery.select(criteriaBuilder.coalesce(criteriaBuilder.sum(criteriaBuilder.toLong(sumAge)), 0L));
		sumQuery.where(sumPredicates.toArray(new Predicate[0]));

		TypedQuery<Long> sumQueryResult = entityManager.createQuery(sumQuery);
		Long totalAge = sumQueryResult.getSingleResult();

		CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> countRoot = countQuery.from(Employee.class);
		List<Predicate> countPredicates = new ArrayList<>();

		Join<Employee, User> countUserJoin = countRoot.join(Employee_.user);
		Join<Employee, EmployeePersonalInfo> countPersonalInfoJoin = countRoot.join(Employee_.personalInfo);

		countPredicates.add(criteriaBuilder.equal(countUserJoin.get(User_.isActive), true));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> countEmployeeTeamJoin = countRoot.join(Employee_.employeeTeams);
			countPredicates.add(countEmployeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		Predicate countBirthDateIsNotNull = criteriaBuilder
			.isNotNull(countPersonalInfoJoin.get(EmployeePersonalInfo_.birthDate));
		countPredicates.add(countBirthDateIsNotNull);

		countQuery.select(criteriaBuilder.count(countRoot));
		countQuery.where(countPredicates.toArray(new Predicate[0]));

		TypedQuery<Long> countQueryResult = entityManager.createQuery(countQuery);
		Long numberOfEmployeesWithBirthDates = countQueryResult.getSingleResult();

		if (numberOfEmployeesWithBirthDates == 0) {
			return 0.0;
		}
		else {
			return totalAge.doubleValue() / numberOfEmployeesWithBirthDates;
		}
	}

	@Override
	public Long countTerminatedEmployeesByStartDateAndEndDateAndTeams(LocalDate startDate, LocalDate endDate,
			List<Long> teamIds) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);

		predicates.add(criteriaBuilder.equal(userJoin.get(User_.isActive), false));
		predicates.add(criteriaBuilder.equal(root.get(Employee_.accountStatus), AccountStatus.TERMINATED));

		Expression<LocalDate> terminationDate = root.get(Employee_.terminationDate);
		predicates.add(criteriaBuilder.isNotNull(terminationDate));
		predicates.add(criteriaBuilder.between(terminationDate, startDate, endDate));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public Long countByCreateDateRangeAndTeams(LocalDate endDate, List<Long> teamIds) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Expression<LocalDate> createdDateAsLocalDate = criteriaBuilder.function("DATE", LocalDate.class,
				root.get(Auditable_.createdDate));
		predicates.add(criteriaBuilder.lessThanOrEqualTo(createdDateAsLocalDate, endDate));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(new ArrayList<>(teamIds)));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public Long countByIsActiveAndTeamsAndGender(boolean isActive, List<Long> teamIds, Gender gender) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);

		predicates.add(criteriaBuilder.equal(userJoin.get(User_.isActive), true));
		predicates.add(criteriaBuilder.equal(root.get(Employee_.GENDER), gender));

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public Long countByEmploymentTypeAndEmploymentAllocationAndTeams(EmploymentType employmentType,
			EmploymentAllocation employmentAllocation, List<Long> teamIds) {
		if (teamIds != null && teamIds.isEmpty()) {
			return 0L;
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.equal(userJoin.get(User_.isActive), true));

		if (employmentType != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.EMPLOYMENT_TYPE), employmentType));
		}

		if (employmentAllocation != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.EMPLOYMENT_ALLOCATION), employmentAllocation));
		}

		if (teamIds != null && !teamIds.contains(-1L)) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.distinct(true);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);
		return query.getSingleResult();
	}

	@Override
	public List<Employee> findByNameAndIsActiveAndTeam(String employeeName, Boolean isActive, Long teamId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);

		predicates.add(criteriaBuilder.equal(userJoin.get(User_.isActive), isActive));

		if (employeeName != null) {
			employeeName = PeopleUtil.getSearchString(employeeName);
			String lowerEmployeeName = employeeName.toLowerCase();

			predicates.add(criteriaBuilder.or(
					criteriaBuilder.like(criteriaBuilder.lower(criteriaBuilder.concat(
							criteriaBuilder.concat(root.get(Employee_.firstName), " "), root.get(Employee_.lastName))),
							lowerEmployeeName),
					criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.lastName)), lowerEmployeeName)));
		}

		if (teamId != null) {
			Join<Employee, EmployeeTeam> employeeTeamJoin = root.join(Employee_.employeeTeams);
			predicates.add(criteriaBuilder.equal(employeeTeamJoin.get(EmployeeTeam_.team).get(Team_.teamId), teamId));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));

		List<Order> orderList = new ArrayList<>();
		orderList.add(criteriaBuilder.asc(criteriaBuilder.selectCase()
			.when(criteriaBuilder.like(root.get(Employee_.firstName), employeeName), 1)
			.when(criteriaBuilder.like(root.get(Employee_.lastName), employeeName), 2)
			.otherwise(3)));

		orderList.add(criteriaBuilder.asc(root.get(Employee_.firstName)));
		orderList.add(criteriaBuilder.asc(root.get(Employee_.lastName)));
		criteriaQuery.orderBy(orderList);

		TypedQuery<Employee> typedQuery = entityManager.createQuery(criteriaQuery);
		return typedQuery.getResultList();
	}

	@Override
	public Long countEmployeesByManagerId(Long managerId) {
		return countEmployeesByManagerIdAndType(managerId, null);
	}

	@Override
	public Long countEmployeesByPrimaryManagerId(Long managerId) {
		return countEmployeesByManagerIdAndType(managerId, ManagerType.PRIMARY);
	}

	private Long countEmployeesByManagerIdAndType(Long managerId, ManagerType managerType) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, EmployeeManager> empJoin = root.join(Employee_.employeeManagers);
		Join<EmployeeManager, Employee> empMan = empJoin.join(EmployeeManager_.manager);
		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add(criteriaBuilder.equal(empMan.get(Employee_.employeeId), managerId));

		if (managerType != null) {
			predicates.add(criteriaBuilder.equal(empJoin.get(EmployeeManager_.MANAGER_TYPE), managerType));
		}

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);
		criteriaQuery.select(criteriaBuilder.count(root));

		TypedQuery<Long> query = entityManager.createQuery(criteriaQuery);

		return query.getSingleResult();
	}

	@Override
	public List<Employee> findEmployeeByName(String keyword) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> userJoin = root.join(Employee_.user);
		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));

		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.employeeRole, JoinType.LEFT);
		predicates.add(PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, roleJoin));

		String searchString = PeopleUtil.getSearchString(keyword);
		predicates.add(criteriaBuilder.or(
				criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.FIRST_NAME)), searchString),
				criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.LAST_NAME)), searchString),
				criteriaBuilder.like(criteriaBuilder.lower(criteriaBuilder.concat(
						criteriaBuilder.concat(root.get(Employee_.FIRST_NAME), " "), root.get(Employee_.LAST_NAME))),
						searchString)));

		Predicate[] predArray = new Predicate[predicates.size()];
		predicates.toArray(predArray);
		criteriaQuery.where(predArray);
		criteriaQuery.select(root).distinct(true);
		TypedQuery<Employee> typedQuery = entityManager.createQuery(criteriaQuery);
		return typedQuery.getResultList();
	}

	@Override
	public List<Employee> findEmployeesByEmailsIgnoreCase(Set<String> lowerCaseEmails) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, User> user = (Join<Employee, User>) root.fetch(Employee_.user);
		root.fetch(Employee_.employeeRole, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(criteriaBuilder.lower(user.get(User_.email)).in(lowerCaseEmails));
		predicates.add(criteriaBuilder.notEqual(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.DELETED));

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(root).distinct(true);
		return entityManager.createQuery(criteriaQuery).getResultList();
	}

	@Override
	public PrimarySecondaryOrTeamSupervisorResponseDto isPrimarySecondaryOrTeamSupervisor(Long employeeId,
			Long currentEmployeeId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<Tuple> managerQuery = cb.createTupleQuery();
		Root<EmployeeManager> root = managerQuery.from(EmployeeManager.class);

		Expression<Boolean> isPrimary = cb.equal(root.get(EmployeeManager_.managerType), ManagerType.PRIMARY);
		Expression<Boolean> isSecondary = cb.equal(root.get(EmployeeManager_.managerType), ManagerType.SECONDARY);

		managerQuery
			.select(cb.tuple(cb.selectCase().when(isPrimary, true).otherwise(false),
					cb.selectCase().when(isSecondary, true).otherwise(false)))
			.where(cb.equal(root.get(EmployeeManager_.employee).get(Employee_.employeeId), employeeId),
					cb.equal(root.get(EmployeeManager_.manager).get(Employee_.employeeId), currentEmployeeId));

		TypedQuery<Tuple> managerTypedQuery = entityManager.createQuery(managerQuery);
		Tuple managerResult = managerTypedQuery.getResultList().stream().findFirst().orElse(null);

		boolean isPrimaryManager = false;
		boolean isSecondaryManager = false;

		if (managerResult != null) {
			isPrimaryManager = Boolean.TRUE.equals(managerResult.get(0, Boolean.class));
			isSecondaryManager = Boolean.TRUE.equals(managerResult.get(1, Boolean.class));
		}

		CriteriaQuery<Long> teamQuery = cb.createQuery(Long.class);
		Root<EmployeeTeam> supervisorRoot = teamQuery.from(EmployeeTeam.class);
		Join<EmployeeTeam, Team> teamJoin = supervisorRoot.join(EmployeeTeam_.team);

		Subquery<Long> memberTeamsSubquery = teamQuery.subquery(Long.class);
		Root<EmployeeTeam> memberRoot = memberTeamsSubquery.from(EmployeeTeam.class);
		memberTeamsSubquery.select(memberRoot.get(EmployeeTeam_.team).get(Team_.teamId))
			.where(cb.equal(memberRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId), employeeId));

		teamQuery.select(cb.literal(1L))
			.where(cb.equal(supervisorRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId), currentEmployeeId),
					cb.isTrue(supervisorRoot.get(EmployeeTeam_.isSupervisor)),
					teamJoin.get(Team_.teamId).in(memberTeamsSubquery));

		TypedQuery<Long> teamTypedQuery = entityManager.createQuery(teamQuery);
		boolean isTeamSupervisor = !teamTypedQuery.setMaxResults(1).getResultList().isEmpty();

		return new PrimarySecondaryOrTeamSupervisorResponseDto(isPrimaryManager, isSecondaryManager, isTeamSupervisor);
	}

	@Override
	public PrimarySecondaryOrTeamSupervisorResponseDto isPrimaryOrSecondarySupervisor(Long employeeId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<Tuple> managerQuery = cb.createTupleQuery();
		Root<EmployeeManager> root = managerQuery.from(EmployeeManager.class);

		Expression<Boolean> isPrimary = cb.equal(root.get(EmployeeManager_.managerType), ManagerType.PRIMARY);
		Expression<Boolean> isSecondary = cb.equal(root.get(EmployeeManager_.managerType), ManagerType.SECONDARY);

		managerQuery
			.select(cb.tuple(cb.selectCase().when(isPrimary, true).otherwise(false),
					cb.selectCase().when(isSecondary, true).otherwise(false)))
			.where(cb.equal(root.get(EmployeeManager_.manager).get(Employee_.employeeId), employeeId));

		TypedQuery<Tuple> managerTypedQuery = entityManager.createQuery(managerQuery);
		Tuple managerResult = managerTypedQuery.getResultList().stream().findFirst().orElse(null);

		boolean isPrimaryManager = false;
		boolean isSecondaryManager = false;

		if (managerResult != null) {
			isPrimaryManager = Boolean.TRUE.equals(managerResult.get(0, Boolean.class));
			isSecondaryManager = Boolean.TRUE.equals(managerResult.get(1, Boolean.class));
		}

		CriteriaQuery<Long> teamQuery = cb.createQuery(Long.class);
		Root<EmployeeTeam> teamRoot = teamQuery.from(EmployeeTeam.class);

		teamQuery.select(cb.literal(1L))
			.where(cb.equal(teamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId), employeeId),
					cb.isTrue(teamRoot.get(EmployeeTeam_.isSupervisor)));

		TypedQuery<Long> teamTypedQuery = entityManager.createQuery(teamQuery);
		boolean isTeamSupervisor = !teamTypedQuery.setMaxResults(1).getResultList().isEmpty();

		return new PrimarySecondaryOrTeamSupervisorResponseDto(isPrimaryManager, isSecondaryManager, isTeamSupervisor);
	}

	@Override
	public Page<Employee> findEmployeesV2(EmployeeFilterDtoV2 employeeFilterDto, Pageable pageable) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		Join<Employee, User> userJoin = root.join(Employee_.user);

		List<Predicate> predicates = buildPredicates(employeeFilterDto, criteriaBuilder, criteriaQuery, root, userJoin);
		criteriaQuery.where(predicates.toArray(new Predicate[0]));

		List<Order> orderList = new ArrayList<>();

		String searchKeyword = employeeFilterDto.getSearchKeyword();
		if (searchKeyword != null && !searchKeyword.isEmpty()) {
			String searchPattern = PeopleUtil.getSearchString(searchKeyword);
			Order sortingOrder = criteriaBuilder.asc(criteriaBuilder.selectCase()
				.when(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.FIRST_NAME)), searchPattern), 1)
				.when(criteriaBuilder.like(criteriaBuilder.lower(root.get(Employee_.LAST_NAME)), searchPattern), 2)
				.otherwise(3));
			orderList.add(sortingOrder);
		}

		if (employeeFilterDto.getSortOrder() == Sort.Direction.ASC) {
			orderList.add(criteriaBuilder.asc(root.get(Employee_.FIRST_NAME)));
			orderList.add(criteriaBuilder.asc(root.get(Employee_.LAST_NAME)));
		}
		else {
			orderList.add(criteriaBuilder.desc(root.get(Employee_.FIRST_NAME)));
			orderList.add(criteriaBuilder.desc(root.get(Employee_.LAST_NAME)));
		}

		criteriaQuery.orderBy(orderList);

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		long offset = pageable.getOffset();
		int pageSize = pageable.getPageSize();
		query.setFirstResult((int) offset);
		query.setMaxResults(pageSize);

		List<Employee> resultList = query.getResultList();

		long totalRows;
		if (!resultList.isEmpty() && resultList.size() < pageSize) {
			totalRows = offset + resultList.size();
		}
		else {
			CriteriaQuery<Long> countQuery = criteriaBuilder.createQuery(Long.class);
			Root<Employee> countRoot = countQuery.from(Employee.class);
			Join<Employee, User> countUserJoin = countRoot.join(Employee_.user);

			List<Predicate> countPredicates = buildPredicates(employeeFilterDto, criteriaBuilder, countQuery, countRoot,
					countUserJoin);
			countQuery.where(countPredicates.toArray(new Predicate[0]));
			countQuery.select(criteriaBuilder.count(countRoot));

			totalRows = entityManager.createQuery(countQuery).getSingleResult();
		}

		return new PageImpl<>(resultList, pageable, totalRows);
	}

	private List<Predicate> buildPredicates(EmployeeFilterDtoV2 employeeFilterDto, CriteriaBuilder criteriaBuilder,
			CriteriaQuery<?> criteriaQuery, Root<Employee> root, Join<Employee, User> userJoin) {
		List<Predicate> predicates = new ArrayList<>();

		predicates.add(criteriaBuilder.notEqual(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.DELETED));

		boolean hasPermissionsFilter = employeeFilterDto.getPermissions() != null
				&& !employeeFilterDto.getPermissions().isEmpty();

		if (employeeFilterDto.getRole() != null && !employeeFilterDto.getRole().isEmpty()) {
			predicates
				.add(root.get(Employee_.JOB_FAMILY).get(JobFamily_.JOB_FAMILY_ID).in(employeeFilterDto.getRole()));
		}

		if (employeeFilterDto.getTeam() != null && !employeeFilterDto.getTeam().isEmpty()) {
			Subquery<Long> teamSubquery = criteriaQuery.subquery(Long.class);
			Root<EmployeeTeam> teamRoot = teamSubquery.from(EmployeeTeam.class);
			teamSubquery.select(criteriaBuilder.literal(1L));
			teamSubquery.where(criteriaBuilder.equal(teamRoot.get(EmployeeTeam_.employee), root),
					teamRoot.get(EmployeeTeam_.TEAM).get(Team_.TEAM_ID).in(employeeFilterDto.getTeam()));
			predicates.add(criteriaBuilder.exists(teamSubquery));
		}

		if (employeeFilterDto.getNationality() != null && !employeeFilterDto.getNationality().isEmpty()) {
			Join<Employee, EmployeePersonalInfo> personalInfoJoin = root.join(Employee_.personalInfo, JoinType.LEFT);
			predicates
				.add(personalInfoJoin.get(EmployeePersonalInfo_.NATIONALITY).in(employeeFilterDto.getNationality()));
		}

		if (employeeFilterDto.getGender() != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.GENDER), employeeFilterDto.getGender()));
		}

		if (employeeFilterDto.getEmploymentTypes() != null && !employeeFilterDto.getEmploymentTypes().isEmpty()) {
			predicates.add(root.get(Employee_.EMPLOYMENT_TYPE).in(employeeFilterDto.getEmploymentTypes()));
		}

		if (employeeFilterDto.getAccountStatus() != null && !employeeFilterDto.getAccountStatus().isEmpty()) {
			predicates.add(root.get(Employee_.ACCOUNT_STATUS).in(employeeFilterDto.getAccountStatus()));
		}

		if (employeeFilterDto.getEmploymentAllocations() != null
				&& !employeeFilterDto.getEmploymentAllocations().isEmpty()) {
			predicates.add(root.get(Employee_.EMPLOYMENT_ALLOCATION).in(employeeFilterDto.getEmploymentAllocations()));
		}

		if (employeeFilterDto.getSearchKeyword() != null && !employeeFilterDto.getSearchKeyword().isEmpty()) {
			predicates.add(findByEmailName(employeeFilterDto.getSearchKeyword(), criteriaBuilder, root, userJoin));
		}

		if (hasPermissionsFilter) {
			Subquery<Long> roleSubquery = criteriaQuery.subquery(Long.class);
			Root<EmployeeRole> roleRoot = roleSubquery.from(EmployeeRole.class);
			roleSubquery.select(criteriaBuilder.literal(1L));

			Predicate attendanceRolePredicate = roleRoot.get(EmployeeRole_.ATTENDANCE_ROLE)
				.in(employeeFilterDto.getPermissions());
			Predicate peopleRolePredicate = roleRoot.get(EmployeeRole_.PEOPLE_ROLE)
				.in(employeeFilterDto.getPermissions());
			Predicate leaveRolePredicate = roleRoot.get(EmployeeRole_.LEAVE_ROLE)
				.in(employeeFilterDto.getPermissions());

			List<Predicate> rolePredicates = new ArrayList<>(
					List.of(attendanceRolePredicate, peopleRolePredicate, leaveRolePredicate));
			buildEnterprisePredicatesV2(criteriaBuilder, criteriaQuery, root, predicates, employeeFilterDto, roleRoot,
					rolePredicates);

			Predicate rolePredicate = criteriaBuilder.or(rolePredicates.toArray(new Predicate[0]));

			roleSubquery.where(criteriaBuilder.equal(roleRoot.get(EmployeeRole_.employee), root), rolePredicate,
					criteriaBuilder.equal(roleRoot.get(EmployeeRole_.IS_SUPER_ADMIN), false));
			predicates.add(criteriaBuilder.exists(roleSubquery));
		}
		else {
			buildEnterprisePredicatesV2(criteriaBuilder, criteriaQuery, root, predicates, employeeFilterDto, null,
					null);
		}

		return predicates;
	}

	protected void buildEnterprisePredicatesV2(CriteriaBuilder criteriaBuilder, CriteriaQuery<?> criteriaQuery,
			Root<Employee> root, List<Predicate> predicates, EmployeeFilterDtoV2 employeeFilterDto,
			Root<EmployeeRole> roleRoot, List<Predicate> rolePredicates) {
		Subquery<Long> roleSubquery = criteriaQuery.subquery(Long.class);
		Root<EmployeeRole> pmRoleRoot = roleSubquery.from(EmployeeRole.class);
		roleSubquery.select(criteriaBuilder.literal(1L));
		roleSubquery.where(criteriaBuilder.equal(pmRoleRoot.get(EmployeeRole_.employee), root),
				criteriaBuilder.notEqual(pmRoleRoot.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE));
		predicates.add(criteriaBuilder.exists(roleSubquery));

		if (roleRoot != null && rolePredicates != null) {
			rolePredicates.add(roleRoot.get(EmployeeRole_.ESIGN_ROLE).in(employeeFilterDto.getPermissions()));
			rolePredicates.add(roleRoot.get(EmployeeRole_.PM_ROLE).in(employeeFilterDto.getPermissions()));
		}
	}

	private Predicate notExistingSupervisorPredicate(Long selectedEmployeeId, CriteriaBuilder criteriaBuilder,
			CriteriaQuery<Employee> criteriaQuery, Root<Employee> root) {

		Subquery<Long> existingSupervisors = criteriaQuery.subquery(Long.class);
		Root<EmployeeManager> employeeManagerRoot = existingSupervisors.from(EmployeeManager.class);

		existingSupervisors.select(criteriaBuilder.literal(1L));
		existingSupervisors.where(
				criteriaBuilder.equal(employeeManagerRoot.get(EmployeeManager_.employee).get(Employee_.employeeId),
						selectedEmployeeId),
				criteriaBuilder.equal(employeeManagerRoot.get(EmployeeManager_.manager), root),
				employeeManagerRoot.get(EmployeeManager_.managerType).in(ManagerType.PRIMARY, ManagerType.SECONDARY));

		return criteriaBuilder.and(criteriaBuilder.not(criteriaBuilder.exists(existingSupervisors)),
				criteriaBuilder.notEqual(root.get(Employee_.employeeId), selectedEmployeeId));
	}

	private Predicate findByEmailName(String keyword, CriteriaBuilder criteriaBuilder, Root<Employee> employee,
			Join<Employee, User> userJoin) {
		keyword = PeopleUtil.getSearchString(keyword);
		return criteriaBuilder.or(
				criteriaBuilder.like(criteriaBuilder
					.lower(criteriaBuilder.concat(criteriaBuilder.concat(employee.get(Employee_.FIRST_NAME), " "),
							employee.get(Employee_.LAST_NAME))),
						keyword),
				criteriaBuilder.like(criteriaBuilder.lower(userJoin.get(User_.EMAIL)), keyword),
				criteriaBuilder.like(criteriaBuilder.lower(employee.get(Employee_.LAST_NAME)), keyword));
	}

	protected void buildEnterprisePredicates(CriteriaBuilder criteriaBuilder, Root<Employee> root,
			List<Predicate> predicates) {
		Join<Employee, EmployeeRole> employeeRoleJoin = root.join(Employee_.employeeRole);
		predicates.add(criteriaBuilder.notEqual(employeeRoleJoin.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE));
	}

	@Override
	public Page<Employee> findEmployeesByManagerId(Long managerId, Pageable page) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, EmployeeManager> empJoin = root.join(Employee_.employeeManagers);
		Join<EmployeeManager, Employee> empMan = empJoin.join(EmployeeManager_.manager);
		Join<Employee, User> userJoin = root.join(Employee_.user);

		predicates.add(criteriaBuilder.notEqual(userJoin.get(User_.isActive), false));
		predicates.add(criteriaBuilder.equal(empMan.get(Employee_.employeeId), managerId));

		Predicate[] predArray = predicates.toArray(new Predicate[0]);
		criteriaQuery.where(predArray);
		criteriaQuery.orderBy(QueryUtils.toOrders(page.getSort(), root, criteriaBuilder));

		TypedQuery<Employee> query = entityManager.createQuery(criteriaQuery);
		int totalRows = query.getResultList().size();
		query.setFirstResult(page.getPageNumber() * page.getPageSize());
		query.setMaxResults(page.getPageSize());

		return new PageImpl<>(query.getResultList(), page, totalRows);
	}

	@Override
	public Map<Long, Long> countByWorkLocationIds(List<Long> workLocationIds) {
		if (workLocationIds == null || workLocationIds.isEmpty()) {
			return Collections.emptyMap();
		}

		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Tuple> criteriaQuery = criteriaBuilder.createTupleQuery();
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, WorkLocation> workLocationJoin = root.join(Employee_.workLocation, JoinType.INNER);
		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.employeeRole, JoinType.LEFT);

		criteriaQuery.multiselect(workLocationJoin.get(WorkLocation_.workLocationId), criteriaBuilder.count(root));
		criteriaQuery.where(workLocationJoin.get(WorkLocation_.workLocationId).in(workLocationIds),
				root.get(Employee_.accountStatus).in(AccountStatus.ACTIVE, AccountStatus.PENDING),
				criteriaBuilder.or(roleJoin.get(EmployeeRole_.PM_ROLE).isNull(),
						criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.PM_ROLE), Role.PM_GUEST_EMPLOYEE)));
		criteriaQuery.groupBy(workLocationJoin.get(WorkLocation_.workLocationId));

		Map<Long, Long> result = new HashMap<>();
		for (Tuple tuple : entityManager.createQuery(criteriaQuery).getResultList()) {
			result.put(tuple.get(0, Long.class), tuple.get(1, Long.class));
		}
		return result;
	}

	@Override
	public List<Employee> findActiveEmployeesExcludingGuests(Long workLocationId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.employeeRole, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(root.get(Employee_.accountStatus).in(Set.of(AccountStatus.ACTIVE, AccountStatus.PENDING)));
		predicates.add(criteriaBuilder.or(roleJoin.get(EmployeeRole_.pmRole).isNull(),
				criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.pmRole), Role.PM_GUEST_EMPLOYEE)));

		if (workLocationId != null) {
			predicates.add(criteriaBuilder.equal(root.get(Employee_.workLocation).get(WorkLocation_.workLocationId),
					workLocationId));
		}

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(root);
		criteriaQuery.orderBy(criteriaBuilder.asc(root.get(Employee_.employeeId)));

		return entityManager.createQuery(criteriaQuery).getResultList();
	}

	@Override
	public Long countActiveEmployeesExcludingGuests() {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.employeeRole, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(root.get(Employee_.accountStatus).in(Set.of(AccountStatus.ACTIVE, AccountStatus.PENDING)));
		predicates.add(criteriaBuilder.or(roleJoin.get(EmployeeRole_.pmRole).isNull(),
				criteriaBuilder.notEqual(roleJoin.get(EmployeeRole_.pmRole), Role.PM_GUEST_EMPLOYEE)));

		criteriaQuery.where(predicates.toArray(new Predicate[0]));
		criteriaQuery.select(criteriaBuilder.count(root));

		return entityManager.createQuery(criteriaQuery).getSingleResult();
	}

	@Override
	public List<Employee> findAllActiveEmployeesExcludingRole(Role excludedRole, Set<WorkLocation> workLocations) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> query = cb.createQuery(Employee.class);
		Root<Employee> root = query.from(Employee.class);

		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.EMPLOYEE_ROLE, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.equal(root.get(Employee_.ACCOUNT_STATUS), AccountStatus.ACTIVE));
		predicates.add(cb.or(roleJoin.get(EmployeeRole_.PM_ROLE).isNull(),
				cb.notEqual(roleJoin.get(EmployeeRole_.PM_ROLE), excludedRole)));

		if (workLocations != null && !workLocations.isEmpty()) {
			predicates.add(root.get(Employee_.WORK_LOCATION).in(workLocations));
		}

		query.select(root).where(predicates.toArray(new Predicate[0]));

		return entityManager.createQuery(query).getResultList();
	}

	@Override
	public void updateLastClockInDate(Long employeeId, LocalDate lastClockInDate) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaUpdate<Employee> update = cb.createCriteriaUpdate(Employee.class);
		Root<Employee> root = update.from(Employee.class);

		update.set(root.get(Employee_.lastClockInDate), lastClockInDate);
		update.where(cb.equal(root.get(Employee_.employeeId), employeeId));

		entityManager.createQuery(update).executeUpdate();
	}

	@Override
	public List<Employee> findEmployeeBirthdaysOnByViewerAndScope(LocalDate date, Long viewerEmployeeId,
			BirthdayNotificationScope scope) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Employee> criteriaQuery = cb.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);

		root.fetch(Employee_.personalInfo);
		root.fetch(Employee_.user);
		root.fetch(Employee_.employeeRole, JoinType.LEFT);
		root.fetch(Employee_.jobFamily, JoinType.LEFT);
		root.fetch(Employee_.jobTitle, JoinType.LEFT);

		Join<Employee, EmployeePersonalInfo> personalInfoJoin = root.join(Employee_.personalInfo);
		Join<Employee, User> userJoin = root.join(Employee_.user);
		Join<Employee, EmployeeRole> roleJoin = root.join(Employee_.employeeRole, JoinType.LEFT);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.isTrue(userJoin.get(User_.isActive)));
		predicates.add(cb.equal(root.get(Employee_.accountStatus), AccountStatus.ACTIVE));
		predicates.add(PeopleUtil.notGuestEmployeePredicate(cb, roleJoin));

		predicates.add(cb.isNotNull(personalInfoJoin.get(EmployeePersonalInfo_.birthDate)));
		predicates.add(buildBirthdayOnDatePredicate(cb, personalInfoJoin, date));
		predicates.add(buildBirthdayScopePredicate(cb, criteriaQuery, root, viewerEmployeeId, scope));

		criteriaQuery.select(root)
			.where(predicates.toArray(new Predicate[0]))
			.orderBy(cb.asc(cb.lower(root.get(Employee_.firstName))), cb.asc(cb.lower(root.get(Employee_.lastName))),
					cb.asc(root.get(Employee_.employeeId)));

		return entityManager.createQuery(criteriaQuery).getResultList();
	}

	private Predicate buildBirthdayOnDatePredicate(CriteriaBuilder cb,
			Join<Employee, EmployeePersonalInfo> personalInfoJoin, LocalDate date) {
		Expression<Integer> month = cb.function(CriteriaBuilderSqlFunction.MONTH.getFunctionName(), Integer.class,
				personalInfoJoin.get(EmployeePersonalInfo_.birthDate));
		Expression<Integer> day = cb.function(CriteriaBuilderSqlFunction.DAY.getFunctionName(), Integer.class,
				personalInfoJoin.get(EmployeePersonalInfo_.birthDate));

		Predicate onDate = cb.and(cb.equal(month, date.getMonthValue()), cb.equal(day, date.getDayOfMonth()));

		boolean isLastDayOfShortFebruary = date.getMonthValue() == Month.FEBRUARY.getValue()
				&& date.getDayOfMonth() == date.lengthOfMonth() && !date.isLeapYear();

		if (isLastDayOfShortFebruary) {
			Predicate onLeapDay = cb.and(cb.equal(month, Month.FEBRUARY.getValue()),
					cb.equal(day, Month.FEBRUARY.maxLength()));
			return cb.or(onDate, onLeapDay);
		}

		return onDate;
	}

	private Predicate buildBirthdayScopePredicate(CriteriaBuilder cb, CriteriaQuery<Employee> criteriaQuery,
			Root<Employee> root, Long viewerEmployeeId, BirthdayNotificationScope scope) {
		if (scope == BirthdayNotificationScope.ORGANIZATION) {
			return cb.conjunction();
		}

		Predicate selfPredicate = cb.equal(root.get(Employee_.employeeId), viewerEmployeeId);

		if (scope == BirthdayNotificationScope.SELF) {
			return selfPredicate;
		}

		Subquery<Long> viewerTeamIdsSubquery = criteriaQuery.subquery(Long.class);
		Root<EmployeeTeam> viewerTeamRoot = viewerTeamIdsSubquery.from(EmployeeTeam.class);
		viewerTeamIdsSubquery.select(viewerTeamRoot.get(EmployeeTeam_.team).get(Team_.teamId))
			.where(cb.equal(viewerTeamRoot.get(EmployeeTeam_.employee).get(Employee_.employeeId), viewerEmployeeId),
					cb.isTrue(viewerTeamRoot.get(EmployeeTeam_.team).get(Team_.isActive)));

		Subquery<Long> sharedTeamSubquery = criteriaQuery.subquery(Long.class);
		Root<EmployeeTeam> sharedTeamRoot = sharedTeamSubquery.from(EmployeeTeam.class);
		sharedTeamSubquery.select(cb.literal(1L))
			.where(cb.equal(sharedTeamRoot.get(EmployeeTeam_.employee), root),
					sharedTeamRoot.get(EmployeeTeam_.team).get(Team_.teamId).in(viewerTeamIdsSubquery));

		return cb.or(selfPredicate, cb.exists(sharedTeamSubquery));
	}

	@Override
	public boolean existsByPayrollIdAndEmployeeIdNot(String payrollId, Long employeeId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> query = cb.createQuery(Long.class);
		Root<Employee> root = query.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.equal(root.get(Employee_.payrollId), payrollId));
		if (employeeId != null) {
			predicates.add(cb.notEqual(root.get(Employee_.employeeId), employeeId));
		}

		query.select(cb.count(root)).where(predicates.toArray(new Predicate[0]));

		return entityManager.createQuery(query).getSingleResult() > 0;
	}

	@Override
	public boolean existsByTinAndEmployeeIdNot(String tin, Long employeeId) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<Long> query = cb.createQuery(Long.class);
		Root<Employee> root = query.from(Employee.class);

		List<Predicate> predicates = new ArrayList<>();
		predicates.add(cb.equal(root.get(Employee_.tin), tin));
		if (employeeId != null) {
			predicates.add(cb.notEqual(root.get(Employee_.employeeId), employeeId));
		}

		query.select(cb.count(root)).where(predicates.toArray(new Predicate[0]));

		return entityManager.createQuery(query).getSingleResult() > 0;
	}

	@Override
	public Map<String, Long> findEmployeeIdsByEmailIgnoreCase(List<String> lowerCaseEmails) {
		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaQuery<EmployeeEmailIdDto> query = cb.createQuery(EmployeeEmailIdDto.class);
		Root<User> root = query.from(User.class);
		Expression<String> lowerCaseEmail = cb.lower(root.get(User_.email));

		query.select(cb.construct(EmployeeEmailIdDto.class, lowerCaseEmail, root.get(User_.userId)))
			.where(lowerCaseEmail.in(lowerCaseEmails));

		return entityManager.createQuery(query)
			.getResultList()
			.stream()
			.collect(Collectors.toMap(EmployeeEmailIdDto::getEmail, EmployeeEmailIdDto::getEmployeeId));
	}

	@Override
	public List<Employee> findEmployeesInScope(List<Long> teamIds, Long supervisorEmployeeId) {
		CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

		CriteriaQuery<Employee> criteriaQuery = criteriaBuilder.createQuery(Employee.class);
		Root<Employee> root = criteriaQuery.from(Employee.class);
		root.fetch(Employee_.workLocation, JoinType.LEFT);

		criteriaQuery.select(root)
			.where(buildEmployeeScopePredicates(criteriaBuilder, criteriaQuery, root, teamIds, supervisorEmployeeId)
				.toArray(new Predicate[0]));

		return entityManager.createQuery(criteriaQuery).getResultList();
	}

	@Override
	public List<Predicate> buildEmployeeScopePredicates(CriteriaBuilder criteriaBuilder, CriteriaQuery<?> criteriaQuery,
			From<?, Employee> employee, List<Long> teamIds, Long supervisorEmployeeId) {
		return buildEmployeeScopePredicates(criteriaBuilder, criteriaQuery, employee, teamIds, supervisorEmployeeId,
				false);
	}

	@Override
	public List<Predicate> buildEmployeeScopePredicates(CriteriaBuilder criteriaBuilder, CriteriaQuery<?> criteriaQuery,
			From<?, Employee> employee, List<Long> teamIds, Long supervisorEmployeeId, boolean includeOwnTeams) {
		List<Predicate> predicates = new ArrayList<>();

		Join<Employee, User> user = employee.join(Employee_.user);
		Join<Employee, EmployeeRole> employeeRole = employee.join(Employee_.employeeRole, JoinType.LEFT);

		predicates.add(criteriaBuilder.equal(user.get(User_.isActive), true));
		predicates.add(criteriaBuilder
			.not(employee.get(Employee_.ACCOUNT_STATUS).in(AccountStatus.TERMINATED, AccountStatus.DELETED)));
		predicates.add(PeopleUtil.notGuestEmployeePredicate(criteriaBuilder, employeeRole));

		if (!CollectionUtils.isEmpty(teamIds)) {
			Subquery<Long> teamMembers = criteriaQuery.subquery(Long.class);
			Root<EmployeeTeam> employeeTeam = teamMembers.from(EmployeeTeam.class);
			teamMembers.select(employeeTeam.get(EmployeeTeam_.employee).get(Employee_.employeeId))
				.where(employeeTeam.get(EmployeeTeam_.team).get(Team_.teamId).in(teamIds));

			predicates.add(employee.get(Employee_.employeeId).in(teamMembers));
		}

		if (supervisorEmployeeId != null) {
			Subquery<Long> managedEmployees = criteriaQuery.subquery(Long.class);
			Root<EmployeeManager> employeeManager = managedEmployees.from(EmployeeManager.class);
			managedEmployees.select(employeeManager.get(EmployeeManager_.employee).get(Employee_.employeeId))
				.where(criteriaBuilder.equal(employeeManager.get(EmployeeManager_.manager).get(Employee_.employeeId),
						supervisorEmployeeId));

			List<Predicate> scopePredicates = new ArrayList<>();
			scopePredicates.add(employee.get(Employee_.employeeId).in(managedEmployees));

			if (includeOwnTeams) {
				Subquery<Long> ownTeams = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> memberTeam = ownTeams.from(EmployeeTeam.class);
				ownTeams.select(memberTeam.get(EmployeeTeam_.team).get(Team_.teamId))
					.where(criteriaBuilder.equal(memberTeam.get(EmployeeTeam_.employee).get(Employee_.employeeId),
							supervisorEmployeeId));

				Subquery<Long> ownTeamMembers = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> ownTeamMember = ownTeamMembers.from(EmployeeTeam.class);
				ownTeamMembers.select(ownTeamMember.get(EmployeeTeam_.employee).get(Employee_.employeeId))
					.where(ownTeamMember.get(EmployeeTeam_.team).get(Team_.teamId).in(ownTeams));

				scopePredicates.add(employee.get(Employee_.employeeId).in(ownTeamMembers));
				scopePredicates.add(criteriaBuilder.equal(employee.get(Employee_.employeeId), supervisorEmployeeId));
			}
			else {
				Subquery<Long> supervisedTeams = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> supervisorTeam = supervisedTeams.from(EmployeeTeam.class);
				supervisedTeams.select(supervisorTeam.get(EmployeeTeam_.team).get(Team_.teamId))
					.where(criteriaBuilder.equal(supervisorTeam.get(EmployeeTeam_.employee).get(Employee_.employeeId),
							supervisorEmployeeId),
							criteriaBuilder.isTrue(supervisorTeam.get(EmployeeTeam_.isSupervisor)));

				Subquery<Long> supervisedTeamMembers = criteriaQuery.subquery(Long.class);
				Root<EmployeeTeam> teamMember = supervisedTeamMembers.from(EmployeeTeam.class);
				supervisedTeamMembers.select(teamMember.get(EmployeeTeam_.employee).get(Employee_.employeeId))
					.where(teamMember.get(EmployeeTeam_.team).get(Team_.teamId).in(supervisedTeams));

				scopePredicates.add(employee.get(Employee_.employeeId).in(supervisedTeamMembers));
			}

			predicates.add(criteriaBuilder.or(scopePredicates.toArray(new Predicate[0])));
		}

		return predicates;
	}

}
