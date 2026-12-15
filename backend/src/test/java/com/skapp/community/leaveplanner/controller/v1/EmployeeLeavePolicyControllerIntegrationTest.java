package com.skapp.community.leaveplanner.controller.v1;

import com.skapp.TestSkappApplication;
import com.skapp.community.common.security.AuthorityService;
import com.skapp.community.common.service.JwtService;
import com.skapp.community.common.service.TimeZoneService;
import com.skapp.community.leaveplanner.model.PolicyLeaveRequest;
import com.skapp.community.leaveplanner.repository.PolicyLeaveRequestDao;
import com.skapp.community.leaveplanner.type.LeaveRequestStatus;
import com.skapp.community.peopleplanner.constant.PeopleConstants;
import com.skapp.support.MockUserFactory;
import com.skapp.support.SecurityTestUtils;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static com.skapp.support.TestConstants.STATUS_PATH;
import static com.skapp.support.TestConstants.STATUS_SUCCESSFUL;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestSkappApplication.class)
@AutoConfigureMockMvc
@Transactional
@RequiredArgsConstructor
@DisplayName("Employee Leave Policy Controller Integration Tests")
class EmployeeLeavePolicyControllerIntegrationTest {

	private static final String ENDPOINT = "/v1/leave/policy-assignments";

	/**
	 * Employee 1 (user1) join_date = 2022-05-17; Employee 2 (user2) join_date =
	 * 2021-12-20.
	 */
	private static final String EMPLOYEE_1_JOIN_DATE = "2022-05-17";

	private static final String EMPLOYEE_1_EMAIL = "user1@gmail.com";

	private static final String EMPLOYEE_2_EMAIL = "user2@gmail.com";

	private static final String SEED_LEAVE_TYPES = "INSERT INTO lv_leave_type (id, name, emoji_code, color_code, min_duration, is_attachment, is_attachment_must, is_comment_must, is_auto_approval, is_active) "
			+ "VALUES (100, 'AssignAnnual', 'U+1F3D6', '#FFC107', 'FULL_DAY', false, false, false, false, true), "
			+ "(200, 'AssignCasual', 'U+1F334', '#4CAF50', 'FULL_DAY', false, false, false, false, true)";

	// 500/501 are both ACTIVE accrual policies on leave type 100 (conflict pair);
	// 502 is INACTIVE; 600 is an accrual policy on a different leave type (200);
	// 700 is a FLEXIBLE policy on leave type 100 (assignable, tracks no balance).
	private static final String SEED_POLICIES = "INSERT INTO lv_leave_policy (id, name, leave_type_id, policy_type, status, is_carryover_enabled) "
			+ "VALUES (500, 'Annual Standard', 100, 'ACCRUAL', 'ACTIVE', false), "
			+ "(501, 'Annual Senior', 100, 'ACCRUAL', 'ACTIVE', false), "
			+ "(502, 'Annual Retired', 100, 'ACCRUAL', 'INACTIVE', false), "
			+ "(600, 'Casual Basic', 200, 'ACCRUAL', 'ACTIVE', false), "
			+ "(700, 'Annual Flexible', 100, 'FLEXIBLE', 'ACTIVE', false)";

	// Credits 10 days at the start of each year with an uncapped carryover.
	private static final String SEED_CARRYOVER_POLICY = "INSERT INTO lv_leave_policy (id, name, leave_type_id, policy_type, status, accrual_days, frequency, accrual_timing, first_accrual, is_carryover_enabled) "
			+ "VALUES (503, 'Annual Carryover', 100, 'ACCRUAL', 'ACTIVE', 10, 'YEARLY', 'PERIOD_START', 'FULL', true)";

	// Employee 1 has held the carryover policy since the start of the previous year.
	private static final String SEED_PREVIOUS_CYCLE_CARRYOVER_ASSIGNMENT = "INSERT INTO lv_employee_leave_policy (id, employee_id, policy_id, effective_date_type, effective_from, status) "
			+ "VALUES (902, 1, 503, 'SPECIFIC', DATEADD('YEAR', -1, DATE_TRUNC('YEAR', CURRENT_DATE)), 'ACTIVE')";

	private static final String SEED_LEAVE_POLICY_ENABLED = "INSERT INTO organization_config (config_title, config_value) VALUES ('LEAVE_POLICY', '{\"isEnabled\":true}')";

	// An open (ACTIVE) window for employee 1 on policy 500 (leave type 100).
	private static final String SEED_EXISTING_ASSIGNMENT = "INSERT INTO lv_employee_leave_policy (id, employee_id, policy_id, effective_date_type, effective_from, status) "
			+ "VALUES (900, 1, 500, 'SPECIFIC', '2023-01-01', 'ACTIVE')";

	// A second ACTIVE policy named 'Annual Standard' on leave type 200, so the name alone
	// no longer identifies a single policy.
	private static final String SEED_AMBIGUOUS_POLICY_NAME = "INSERT INTO lv_leave_policy (id, name, leave_type_id, policy_type, status, is_carryover_enabled) "
			+ "VALUES (601, 'Annual Standard', 200, 'ACCRUAL', 'ACTIVE', false)";

	private static final String GIVE_EMPLOYEE_2_SAME_NAME_AS_EMPLOYEE_1 = "UPDATE employee SET first_name = 'Employee User One', last_name = 'Lastname One' WHERE employee_id = 2";

	private static final String SEED_PAGINATION_TYPES = "INSERT INTO lv_leave_type (id, name, emoji_code, color_code, min_duration, is_attachment, is_attachment_must, is_comment_must, is_auto_approval, is_active) VALUES "
			+ "(800, 'PageType0', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(801, 'PageType1', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(802, 'PageType2', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(803, 'PageType3', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(804, 'PageType4', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(805, 'PageType5', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true), "
			+ "(806, 'PageType6', 'U+1F3D6', '#111111', 'FULL_DAY', false, false, false, false, true)";

	private static final String SEED_PAGINATION_POLICIES = "INSERT INTO lv_leave_policy (id, name, leave_type_id, policy_type, status, is_carryover_enabled) VALUES "
			+ "(810, 'PagePolicy0', 800, 'ACCRUAL', 'ACTIVE', false), "
			+ "(811, 'PagePolicy1', 801, 'ACCRUAL', 'ACTIVE', false), "
			+ "(812, 'PagePolicy2', 802, 'ACCRUAL', 'ACTIVE', false), "
			+ "(813, 'PagePolicy3', 803, 'ACCRUAL', 'ACTIVE', false), "
			+ "(814, 'PagePolicy4', 804, 'ACCRUAL', 'ACTIVE', false), "
			+ "(815, 'PagePolicy5', 805, 'ACCRUAL', 'ACTIVE', false), "
			+ "(816, 'PagePolicy6', 806, 'ACCRUAL', 'ACTIVE', false)";

	private static final String SEED_PAGINATION_ASSIGNMENTS = "INSERT INTO lv_employee_leave_policy (id, employee_id, policy_id, effective_date_type, effective_from, status) VALUES "
			+ "(910, 1, 810, 'SPECIFIC', '2024-01-01', 'ACTIVE'), "
			+ "(911, 1, 811, 'SPECIFIC', '2024-01-02', 'ACTIVE'), "
			+ "(912, 1, 812, 'SPECIFIC', '2024-01-03', 'ACTIVE'), "
			+ "(913, 1, 813, 'SPECIFIC', '2024-01-04', 'ACTIVE'), "
			+ "(914, 1, 814, 'SPECIFIC', '2024-01-05', 'ACTIVE'), "
			+ "(915, 1, 815, 'SPECIFIC', '2024-01-06', 'ACTIVE'), "
			+ "(916, 1, 816, 'SPECIFIC', '2024-01-07', 'ACTIVE')";

	private static final String SEED_FLEXIBLE_ASSIGNMENT = "INSERT INTO lv_employee_leave_policy (id, employee_id, policy_id, effective_date_type, effective_from, status) "
			+ "VALUES (901, 1, 700, 'SPECIFIC', '2023-01-01', 'ACTIVE')";

	private static final String SEED_FLEXIBLE_LEAVE_REQUESTS = "INSERT INTO lv_leave_request (id, employee_id, policy_id, start_date, end_date, leave_state, status, duration_days) VALUES "
			+ "(950, 1, 700, CURRENT_DATE, CURRENT_DATE, 'FULLDAY', 'APPROVED', 1), "
			+ "(951, 1, 700, CURRENT_DATE, CURRENT_DATE, 'HALFDAY_MORNING', 'PENDING', 0.5), "
			+ "(952, 1, 700, CURRENT_DATE, CURRENT_DATE, 'FULLDAY', 'DENIED', 1), "
			+ "(953, 1, 700, DATEADD('YEAR', -1, CURRENT_DATE), DATEADD('YEAR', -1, CURRENT_DATE), 'FULLDAY', 'APPROVED', 1)";

	private static final String NULL_JOIN_DATE_EMPLOYEE_2 = "UPDATE employee SET join_date = NULL WHERE employee_id = 2";

	// Employee 1's requests on policy 500: future pending (970), future approved (971),
	// past approved (972) and denied (973). 974 is employee 1's pending request on policy
	// 600 (another leave type) and 975 is employee 2's pending request on policy 500.
	private static final String SEED_REPLACED_POLICY_LEAVE_REQUESTS = "INSERT INTO lv_leave_request (id, employee_id, policy_id, start_date, end_date, leave_state, status, duration_days) VALUES "
			+ "(970, 1, 500, DATEADD('DAY', 10, CURRENT_DATE), DATEADD('DAY', 11, CURRENT_DATE), 'FULLDAY', 'PENDING', 2), "
			+ "(971, 1, 500, DATEADD('DAY', 20, CURRENT_DATE), DATEADD('DAY', 21, CURRENT_DATE), 'FULLDAY', 'APPROVED', 2), "
			+ "(972, 1, 500, DATEADD('DAY', -20, CURRENT_DATE), DATEADD('DAY', -19, CURRENT_DATE), 'FULLDAY', 'APPROVED', 2), "
			+ "(973, 1, 500, DATEADD('DAY', -10, CURRENT_DATE), DATEADD('DAY', -9, CURRENT_DATE), 'FULLDAY', 'DENIED', 2), "
			+ "(974, 1, 600, DATEADD('DAY', 10, CURRENT_DATE), DATEADD('DAY', 11, CURRENT_DATE), 'FULLDAY', 'PENDING', 2), "
			+ "(975, 2, 500, DATEADD('DAY', 10, CURRENT_DATE), DATEADD('DAY', 11, CURRENT_DATE), 'FULLDAY', 'PENDING', 2)";

	private static final String DEACTIVATE_EMPLOYEE_2 = "UPDATE employee SET account_status = 'DEACTIVATED' WHERE employee_id = 2";

	private static final String DOWNGRADE_USER2_TO_EMPLOYEE = "UPDATE employee_role SET leave_role = 'LEAVE_EMPLOYEE', people_role = 'PEOPLE_EMPLOYEE', attendance_role = 'ATTENDANCE_EMPLOYEE' WHERE employee_id = 2";

	private static final String USER2_PEOPLE_ADMIN_ONLY = "UPDATE employee_role SET leave_role = 'LEAVE_EMPLOYEE', people_role = 'PEOPLE_ADMIN', attendance_role = 'ATTENDANCE_EMPLOYEE' WHERE employee_id = 2";

	private static final String USER2_SUPER_ADMIN_ONLY = "UPDATE employee_role SET leave_role = 'LEAVE_EMPLOYEE', people_role = 'PEOPLE_EMPLOYEE', attendance_role = 'ATTENDANCE_EMPLOYEE', is_super_admin = true WHERE employee_id = 2";

	private final AuthorityService authorityService;

	private final JwtService jwtService;

	private final TimeZoneService timeZoneService;

	private final UserDetailsService userDetailsService;

	private final MockMvc mvc;

	private final PolicyLeaveRequestDao policyLeaveRequestDao;

	private List<Long> requestIdsWithStatus(Long policyId, LeaveRequestStatus status) {
		return policyLeaveRequestDao.findByPolicy_IdAndStatus(policyId, status)
			.stream()
			.map(PolicyLeaveRequest::getId)
			.sorted()
			.toList();
	}

	private void assertReplacedPolicyRequestsVoided() {
		assertEquals(List.of(970L), requestIdsWithStatus(500L, LeaveRequestStatus.CANCELLED));
		assertEquals(List.of(971L), requestIdsWithStatus(500L, LeaveRequestStatus.REVOKED));
		assertEquals(List.of(972L), requestIdsWithStatus(500L, LeaveRequestStatus.APPROVED));
		assertEquals(List.of(973L), requestIdsWithStatus(500L, LeaveRequestStatus.DENIED));
		assertEquals(List.of(975L), requestIdsWithStatus(500L, LeaveRequestStatus.PENDING));
		assertEquals(List.of(974L), requestIdsWithStatus(600L, LeaveRequestStatus.PENDING));
	}

	private String leaveAdminToken() {
		SecurityTestUtils.setupSecurityContext(authorityService, MockUserFactory.createLeaveAdmin());
		return jwtService.generateAccessToken(userDetailsService.loadUserByUsername("user1@gmail.com"), 1L);
	}

	private String user2Token() {
		SecurityTestUtils.setupSecurityContext(authorityService, MockUserFactory.createLeaveEmployee());
		return jwtService.generateAccessToken(userDetailsService.loadUserByUsername("user2@gmail.com"), 2L);
	}

	private ResultActions performAssign(String authToken, String body) throws Exception {
		return mvc.perform(post(ENDPOINT).contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.content(body)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private ResultActions performUnassign(String authToken, String body) throws Exception {
		return mvc.perform(delete(ENDPOINT).contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.content(body)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private ResultActions performGetMyBalances(String authToken) throws Exception {
		return mvc.perform(get("/v1/leave/policy-leave/balances").accept(MediaType.APPLICATION_JSON)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private ResultActions performGet(String authToken, long employeeId) throws Exception {
		return mvc.perform(get(ENDPOINT + "/employee/" + employeeId).accept(MediaType.APPLICATION_JSON)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private ResultActions performGetPaged(String authToken, long employeeId, int page, int size) throws Exception {
		return mvc.perform(get(ENDPOINT + "/employee/" + employeeId + "?page=" + page + "&size=" + size)
			.accept(MediaType.APPLICATION_JSON)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private static String assignBody(long employeeId, long policyId, String effectiveDateType, String specificDate) {
		String specific = specificDate == null ? "" : ", \"specificDate\": \"" + specificDate + "\"";
		return "{ \"employeeId\": " + employeeId + ", \"policyId\": " + policyId + ", \"effectiveDateType\": \""
				+ effectiveDateType + "\"" + specific + " }";
	}

	private static String unassignBody(long employeeId, long policyId) {
		return "{ \"employeeId\": " + employeeId + ", \"policyId\": " + policyId + " }";
	}

	private ResultActions performBulk(String authToken, String body) throws Exception {
		return mvc.perform(post(ENDPOINT + "/bulk").contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.content(body)
			.with(SecurityTestUtils.bearerToken(authToken)));
	}

	private static String bulkRow(String employeeEmail, String policyName, String effectiveDate) {
		return "{ \"employeeEmail\": \"" + employeeEmail + "\", \"policyName\": \"" + policyName
				+ "\", \"effectiveDate\": \"" + effectiveDate + "\" }";
	}

	private static String bulkBody(String... rows) {
		return "{ \"assignments\": [" + String.join(", ", rows) + "] }";
	}

	@Nested
	@DisplayName("Assign Leave Policy")
	class AssignPolicyTests {

		@Test
		@DisplayName("Leave admin assigns a policy using the join date; window opens on the employee's join date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_JoinDate_ReturnsCreatedWindowOnJoinDate() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath(STATUS_PATH).value(STATUS_SUCCESSFUL))
				.andExpect(jsonPath("$.results[0].employeeId").value(1))
				.andExpect(jsonPath("$.results[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].policyName").value("Annual Standard"))
				.andExpect(jsonPath("$.results[0].leaveTypeName").value("AssignAnnual"))
				.andExpect(jsonPath("$.results[0].policyType").value("ACCRUAL"))
				.andExpect(jsonPath("$.results[0].status").value("ACTIVE"))
				.andExpect(jsonPath("$.results[0].effectiveDateType").value("JOIN_DATE"))
				.andExpect(jsonPath("$.results[0].effectiveFrom").value(EMPLOYEE_1_JOIN_DATE));
		}

		@Test
		@DisplayName("Leave admin assigns a policy on a specific date; window opens on that date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDate_ReturnsCreatedWindowOnChosenDate() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDateInCurrentYear(3, 1))).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].effectiveDateType").value("SPECIFIC"))
				.andExpect(jsonPath("$.results[0].effectiveFrom").value(isoDateInCurrentYear(3, 1)))
				.andExpect(jsonPath("$.results[0].status").value("ACTIVE"));
		}

		@Test
		@DisplayName("A specific date before the employee's join date is rejected and nothing is stored")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDateBeforeJoinDate_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", "2022-05-16")).andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey")
					.value("LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_BEFORE_JOIN_DATE"))
				.andExpect(jsonPath("$.results[0].message", containsString("17/05/2022")));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("Specific dates just outside the current and next leave cycles are rejected with the allowed dates")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDateOutsideAllowedCycles_ReturnsBadRequest() throws Exception {
			for (String effectiveDate : List.of(isoDate(currentYear() - 1, 12, 31), isoDate(currentYear() + 2, 1, 1))) {
				performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", effectiveDate)).andDo(print())
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.results[0].messageKey")
						.value("LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES"))
					.andExpect(jsonPath("$.results[0].message", containsString(csvDateInCurrentYear(1, 1))))
					.andExpect(jsonPath("$.results[0].message", containsString(csvDate(currentYear() + 1, 12, 31))));
			}
		}

		@Test
		@DisplayName("The first day of the current leave cycle and the last day of the next one are both accepted")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDateOnAllowedCycleEdges_IsAccepted() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDateInCurrentYear(1, 1))).andDo(print())
				.andExpect(status().isOk());
			performAssign(leaveAdminToken(), assignBody(1, 600, "SPECIFIC", isoDate(currentYear() + 1, 12, 31)))
				.andDo(print())
				.andExpect(status().isOk());
		}

		@Test
		@DisplayName("A date long in the past is rejected for an employee without a join date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, NULL_JOIN_DATE_EMPLOYEE_2 })
		void assign_DistantPastDateWithoutJoinDate_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(2, 500, "SPECIFIC", "0001-01-01")).andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey")
					.value("LEAVE_ERROR_LEAVE_POLICY_EFFECTIVE_DATE_OUTSIDE_ALLOWED_CYCLES"));
		}

		@Test
		@DisplayName("A specific date in the next leave cycle is accepted")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDateInNextCycle_IsAccepted() throws Exception {
			String effectiveDate = isoDate(currentYear() + 1, 1, 1);

			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", effectiveDate)).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].effectiveFrom").value(effectiveDate))
				.andExpect(jsonPath("$.results[0].status").value("ACTIVE"));
		}

		@Test
		@DisplayName("A carryover policy held since the previous cycle carries that cycle's unused days over")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_CARRYOVER_POLICY, SEED_PREVIOUS_CYCLE_CARRYOVER_ASSIGNMENT })
		void getPolicies_CarryoverPolicyFromPreviousCycle_CarriesUnusedDaysOver() throws Exception {
			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items[0].totalDaysAllocated").value(20.0))
				.andExpect(jsonPath("$.results[0].items[0].balanceInDays").value(20.0));
		}

		@Test
		@DisplayName("A policy assigned from the next cycle has no balance in the current cycle")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_CARRYOVER_POLICY })
		void assign_PolicyFromNextCycle_HasNoBalanceInCurrentCycle() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 503, "SPECIFIC", isoDate(currentYear() + 1, 1, 1)))
				.andExpect(status().isOk());

			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items[0].totalDaysAllocated").value(0.0))
				.andExpect(jsonPath("$.results[0].items[0].balanceInDays").value(0.0));
		}

		@Test
		@DisplayName("Accrual and flexible policies starting in the next cycle are disabled as not yet effective")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_LEAVE_POLICY_ENABLED })
		void assign_PoliciesFromNextCycle_AreDisabledAsNotYetEffective() throws Exception {
			String effectiveDate = isoDate(currentYear() + 1, 1, 1);
			performAssign(leaveAdminToken(), assignBody(1, 600, "SPECIFIC", effectiveDate)).andExpect(status().isOk());
			performAssign(leaveAdminToken(), assignBody(1, 700, "SPECIFIC", effectiveDate)).andExpect(status().isOk());

			performGetMyBalances(leaveAdminToken()).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results", hasSize(2)))
				.andExpect(jsonPath("$.results[*].disabledReason",
						containsInAnyOrder("NOT_YET_EFFECTIVE", "NOT_YET_EFFECTIVE")))
				.andExpect(jsonPath("$.results[0].validFrom").value(effectiveDate))
				.andExpect(jsonPath("$.results[0].validTo").value(isoDate(currentYear() + 1, 12, 31)));
		}

		@Test
		@DisplayName("Re-assigning a held policy with a next-cycle date reports already assigned, as bulk does")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void assign_HeldPolicyNextCycleDate_ReturnsAlreadyAssigned() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDate(currentYear() + 1, 1, 1)))
				.andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey").value("LEAVE_ERROR_LEAVE_POLICY_ALREADY_ASSIGNED"));
		}

		@Test
		@DisplayName("Assigning a second policy of the same leave type supersedes the first (last-write-wins)")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void assign_ConflictingLeaveType_ClosesPreviousWindow() throws Exception {
			// Employee 1 already has an open window on policy 500 (leave type 100).
			// Assigning policy 501 (also leave type 100) must close 500 and open 501.
			performAssign(leaveAdminToken(), assignBody(1, 501, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].policyId").value(501));

			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(501));
		}

		@Test
		@DisplayName("Replacing a policy cancels its pending and revokes its future approved requests; other requests are untouched")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT,
				SEED_REPLACED_POLICY_LEAVE_REQUESTS })
		void assign_ReplacingPolicy_VoidsReplacedPolicyRequests() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 501, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isOk());

			assertReplacedPolicyRequestsVoided();
		}

		@Test
		@DisplayName("A first-time assignment with no previous policy on the leave type voids no requests")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_REPLACED_POLICY_LEAVE_REQUESTS })
		void assign_NoPreviousPolicy_VoidsNothing() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 501, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isOk());

			assertTrue(requestIdsWithStatus(500L, LeaveRequestStatus.CANCELLED).isEmpty());
			assertTrue(requestIdsWithStatus(500L, LeaveRequestStatus.REVOKED).isEmpty());
			assertEquals(List.of(970L, 975L), requestIdsWithStatus(500L, LeaveRequestStatus.PENDING));
			assertEquals(List.of(971L, 972L), requestIdsWithStatus(500L, LeaveRequestStatus.APPROVED));
		}

		@Test
		@DisplayName("Assigning a policy on a different leave type does not affect the existing assignment")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void assign_DifferentLeaveType_KeepsBothWindows() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 600, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isOk());

			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(2)));
		}

		@Test
		@DisplayName("Returns 400 when a specific date is chosen but not provided")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_SpecificDateMissing_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", null)).andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 when the join date is requested but the employee has no join date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, NULL_JOIN_DATE_EMPLOYEE_2 })
		void assign_JoinDateWithoutJoinDate_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(2, 500, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 when the policy is not active")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_InactivePolicy_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 502, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 when effectiveDateType is omitted")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_MissingEffectiveDateType_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), "{ \"employeeId\": 1, \"policyId\": 500 }").andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 when policyId is omitted")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_MissingPolicyId_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), "{ \"employeeId\": 1, \"effectiveDateType\": \"JOIN_DATE\" }")
				.andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 when employeeId is omitted")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_MissingEmployeeId_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), "{ \"policyId\": 500, \"effectiveDateType\": \"JOIN_DATE\" }")
				.andDo(print())
				.andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Leave admin assigns a flexible policy; window opens exactly as it does for accrual")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_FlexiblePolicy_ReturnsCreatedWindow() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 700, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath(STATUS_PATH).value(STATUS_SUCCESSFUL))
				.andExpect(jsonPath("$.results[0].policyId").value(700))
				.andExpect(jsonPath("$.results[0].policyName").value("Annual Flexible"))
				.andExpect(jsonPath("$.results[0].policyType").value("FLEXIBLE"))
				.andExpect(jsonPath("$.results[0].status").value("ACTIVE"))
				.andExpect(jsonPath("$.results[0].effectiveDateType").value("JOIN_DATE"))
				.andExpect(jsonPath("$.results[0].effectiveFrom").value(EMPLOYEE_1_JOIN_DATE));
		}

		@Test
		@DisplayName("A flexible policy supersedes an existing accrual policy on the same leave type")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void assign_FlexibleOverAccrualSameLeaveType_ClosesPreviousWindow() throws Exception {
			// Employee 1 already has an open window on accrual policy 500 (leave type
			// 100). Assigning flexible policy 700 (also leave type 100) must close it.
			performAssign(leaveAdminToken(), assignBody(1, 700, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].policyId").value(700));

			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(700))
				.andExpect(jsonPath("$.results[0].items[0].policyType").value("FLEXIBLE"));
		}

		@Test
		@DisplayName("Re-assigning the same policy on the same date is rejected and keeps the existing window")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_IdenticalReassign_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDateInCurrentYear(3, 1)))
				.andExpect(status().isOk());
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDateInCurrentYear(3, 1))).andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey").value("LEAVE_ERROR_LEAVE_POLICY_ALREADY_ASSIGNED"));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].items[0].effectiveFrom").value(isoDateInCurrentYear(3, 1)));
		}

		@Test
		@DisplayName("Re-assigning the same policy with a later effective date is rejected and keeps the existing window")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void assign_SamePolicyLaterDate_ReturnsBadRequest() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 500, "SPECIFIC", isoDateInCurrentYear(6, 1))).andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey").value("LEAVE_ERROR_LEAVE_POLICY_ALREADY_ASSIGNED"));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].items[0].effectiveFrom").value("2023-01-01"));
		}

		@Test
		@DisplayName("Returns 404 when the policy does not exist")
		void assign_UnknownPolicy_ReturnsNotFound() throws Exception {
			performAssign(leaveAdminToken(), assignBody(1, 999, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isNotFound());
		}

		@Test
		@DisplayName("Returns 404 when the employee does not exist")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void assign_UnknownEmployee_ReturnsNotFound() throws Exception {
			performAssign(leaveAdminToken(), assignBody(9999, 500, "JOIN_DATE", null)).andDo(print())
				.andExpect(status().isNotFound());
		}

	}

	@Nested
	@DisplayName("Unassign Leave Policy")
	class UnassignPolicyTests {

		@Test
		@DisplayName("Leave admin unassigns an open policy; the assignment leaves the active list")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void unassign_OpenWindow_ClosesAndRemovesFromActiveList() throws Exception {
			performUnassign(leaveAdminToken(), unassignBody(1, 500)).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath(STATUS_PATH).value(STATUS_SUCCESSFUL))
				.andExpect(jsonPath("$.results[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].status").value("ENDED"));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("Returns 400 when there is no active assignment to unassign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void unassign_NoOpenWindow_ReturnsNotFound() throws Exception {
			performUnassign(leaveAdminToken(), unassignBody(1, 500)).andDo(print()).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Replaying an unassign after removal returns 400 (nothing left to unassign)")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void unassign_Replay_SecondReturnsNotFound() throws Exception {
			performUnassign(leaveAdminToken(), unassignBody(1, 500)).andExpect(status().isOk());
			performUnassign(leaveAdminToken(), unassignBody(1, 500)).andDo(print()).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("Returns 400 (no active assignment) when unassigning for an unknown employee")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void unassign_UnknownEmployee_ReturnsNoActiveAssignment() throws Exception {
			performUnassign(leaveAdminToken(), unassignBody(9999, 500)).andDo(print())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.results[0].messageKey").value("LEAVE_ERROR_EMPLOYEE_LEAVE_POLICY_NOT_FOUND"));
		}

	}

	@Nested
	@DisplayName("List Employee Leave Policies")
	class GetEmployeePoliciesTests {

		@Test
		@DisplayName("Returns the employee's active assignments")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void get_WithActiveAssignment_ReturnsIt() throws Exception {
			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath(STATUS_PATH).value(STATUS_SUCCESSFUL))
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].items[0].status").value("ACTIVE"));
		}

		@Test
		@DisplayName("Returns an empty list for an employee with no assignments")
		void get_NoAssignments_ReturnsEmpty() throws Exception {
			performGet(leaveAdminToken(), 3).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("Returns an empty list for an unknown employee")
		void get_UnknownEmployee_ReturnsEmpty() throws Exception {
			performGet(leaveAdminToken(), 9999).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("A flexible assignment reports the days used by its pending and approved requests in the current cycle")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_FLEXIBLE_ASSIGNMENT, SEED_FLEXIBLE_LEAVE_REQUESTS })
		void get_FlexibleAssignmentWithLeaveTaken_ReturnsUsedDays() throws Exception {
			performGet(leaveAdminToken(), 1).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(700))
				.andExpect(jsonPath("$.results[0].items[0].isUnlimited").value(true))
				.andExpect(jsonPath("$.results[0].items[0].totalDaysUsed").value(1.5))
				.andExpect(jsonPath("$.results[0].items[0].totalDaysAllocated").value(0.0))
				.andExpect(jsonPath("$.results[0].items[0].balanceInDays").value(0.0));
		}

		@Test
		@DisplayName("page and size drive the returned items and the PageDto metadata")
		@Sql(statements = { SEED_PAGINATION_TYPES, SEED_PAGINATION_POLICIES, SEED_PAGINATION_ASSIGNMENTS })
		void get_Paginated_DrivesItemsAndMetadata() throws Exception {
			// First page: 6 of the 7 active assignments.
			performGetPaged(leaveAdminToken(), 1, 0, 6).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(6)))
				.andExpect(jsonPath("$.results[0].totalItems").value(7))
				.andExpect(jsonPath("$.results[0].totalPages").value(2))
				.andExpect(jsonPath("$.results[0].currentPage").value(0));

			// Second page: the remaining 1.
			performGetPaged(leaveAdminToken(), 1, 1, 6).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].totalItems").value(7))
				.andExpect(jsonPath("$.results[0].totalPages").value(2))
				.andExpect(jsonPath("$.results[0].currentPage").value(1));
		}

	}

	@Nested
	@DisplayName("Full Assignment Lifecycle")
	class FullLifecycleTests {

		@Test
		@DisplayName("End-to-end: empty -> assign -> supersede same type -> keep other type -> unassign -> empty")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void fullLifecycle_AssignSupersedeUnassign_TracksActiveState() throws Exception {
			String token = leaveAdminToken();

			// 1. Starts with no assignments.
			performGet(token, 1).andExpect(status().isOk()).andExpect(jsonPath("$.results[0].items", hasSize(0)));

			// 2. Assign policy 500 (leave type 100) on the join date.
			performAssign(token, assignBody(1, 500, "JOIN_DATE", null)).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].effectiveFrom").value(EMPLOYEE_1_JOIN_DATE));

			// 3. It is now the single active assignment.
			performGet(token, 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500));

			// 4. Assign policy 600 (leave type 200) - different type, so it coexists.
			performAssign(token, assignBody(1, 600, "SPECIFIC", isoDateInCurrentYear(6, 1))).andExpect(status().isOk());
			performGet(token, 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(2)))
				.andExpect(jsonPath("$.results[0].items[*].policyId", containsInAnyOrder(500, 600)));

			// 5. Assign policy 501 (leave type 100) - same type as 500, so it supersedes
			// 500.
			performAssign(token, assignBody(1, 501, "SPECIFIC", isoDateInCurrentYear(9, 1))).andExpect(status().isOk());
			performGet(token, 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(2)))
				.andExpect(jsonPath("$.results[0].items[*].policyId", containsInAnyOrder(501, 600)));

			// 6. Unassign 501 - it is returned ended; only the leave type 200 assignment
			// remains active.
			performUnassign(token, unassignBody(1, 501)).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].policyId").value(501))
				.andExpect(jsonPath("$.results[0].status").value("ENDED"));
			performGet(token, 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(600));

			// 7. Unassign the last one - back to empty.
			performUnassign(token, unassignBody(1, 600)).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].policyId").value(600))
				.andExpect(jsonPath("$.results[0].status").value("ENDED"));

			performGet(token, 1).andExpect(status().isOk()).andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

	}

	@Nested
	@DisplayName("Role-Based Access")
	class RoleBasedAccessTests {

		@Test
		@DisplayName("Leave employee cannot assign, unassign, or list")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, DOWNGRADE_USER2_TO_EMPLOYEE })
		void leaveEmployee_AllOperations_Forbidden() throws Exception {
			performAssign(user2Token(), assignBody(1, 500, "JOIN_DATE", null)).andExpect(status().isForbidden());
			performUnassign(user2Token(), unassignBody(1, 500)).andExpect(status().isForbidden());
			performGet(user2Token(), 1).andExpect(status().isForbidden());
		}

		@Test
		@DisplayName("People admin can list, assign and unassign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, USER2_PEOPLE_ADMIN_ONLY })
		void peopleAdmin_AllOperations_Allowed() throws Exception {
			performGet(user2Token(), 1).andDo(print()).andExpect(status().isOk());
			performAssign(user2Token(), assignBody(1, 500, "JOIN_DATE", null)).andExpect(status().isOk());
			performUnassign(user2Token(), unassignBody(1, 500)).andExpect(status().isOk());
		}

		@Test
		@DisplayName("Super admin can list, assign and unassign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, USER2_SUPER_ADMIN_ONLY })
		void superAdmin_AllOperations_Allowed() throws Exception {
			performGet(user2Token(), 1).andDo(print()).andExpect(status().isOk());
			performAssign(user2Token(), assignBody(1, 500, "JOIN_DATE", null)).andExpect(status().isOk());
			performUnassign(user2Token(), unassignBody(1, 500)).andExpect(status().isOk());
		}

		@Test
		@DisplayName("Returns 401 when no authentication token is provided")
		void assign_NoAuth_ReturnsUnauthorized() throws Exception {
			mvc.perform(post(ENDPOINT).contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(assignBody(1, 500, "JOIN_DATE", null))).andDo(print()).andExpect(status().isUnauthorized());
		}

	}

	@Nested
	@DisplayName("Bulk Assign Leave Policies")
	class BulkAssignPolicyTests {

		@Test
		@DisplayName("A row with a date before the join date fails; rows in the current and next leave cycle succeed")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_DateBeforeJoinDate_OnlyThatRowRejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", "16/05/2022"),
					bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", csvDate(currentYear() + 1, 1, 1)),
					bulkRow(EMPLOYEE_1_EMAIL, "Casual Basic", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(1)))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error",
						containsString("can't be before the employee's join date (17/05/2022)")));
		}

		@Test
		@DisplayName("Rows dated outside the current and next leave cycles fail with the allowed dates")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_DatesOutsideAllowedCycles_RowsRejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDate(currentYear() - 1, 12, 31)),
					bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", csvDate(currentYear() + 2, 1, 1)));
			String allowedDates = "must be within the current or next leave cycle (" + csvDateInCurrentYear(1, 1)
					+ " to " + csvDate(currentYear() + 1, 12, 31) + ")";

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error", containsString(allowedDates)))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[1].error", containsString(allowedDates)));
		}

		@Test
		@DisplayName("All valid rows are assigned and summarised")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_AllValid_AssignsEveryRow() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath(STATUS_PATH).value(STATUS_SUCCESSFUL))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(0)));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500));
		}

		@Test
		@DisplayName("Valid rows are assigned and invalid rows are skipped with per-row errors")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_MixedRows_ProcessesValidSkipsInvalid() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow("ghost.person@example.com", "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Missing Policy", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Annual Flexible", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", "32/13/2024"));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(3))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(3)))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error", containsString("Employee not found")));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500));

			performGet(leaveAdminToken(), 2).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(700));
		}

		@Test
		@DisplayName("A flexible policy row is assigned")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_FlexiblePolicy_Assigned() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Flexible", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(0)));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(700))
				.andExpect(jsonPath("$.results[0].items[0].policyType").value("FLEXIBLE"));
		}

		@Test
		@DisplayName("A flexible policy row supersedes an existing accrual policy on the same leave type")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void bulkAssign_FlexibleSupersedesAccrual() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Flexible", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(700))
				.andExpect(jsonPath("$.results[0].items[0].policyType").value("FLEXIBLE"));
		}

		@Test
		@DisplayName("Duplicate employee and leave type in the file processes the first row only")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_DuplicateLeaveType_ProcessesFirstOnly() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_1_EMAIL, "Annual Senior", csvDateInCurrentYear(7, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error", containsString("Duplicate entry")));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500));
		}

		@Test
		@DisplayName("A row naming a policy the employee already holds is rejected while the other rows still process")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void bulkAssign_SamePolicyAlreadyAssigned_RowRejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(1)))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].employeeEmail").value(EMPLOYEE_1_EMAIL))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error")
					.value("This leave policy is already assigned to this employee"));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].items[0].effectiveFrom").value("2023-01-01"));
		}

		@Test
		@DisplayName("A row after a rejected already-assigned row for the same leave type is rejected as a duplicate")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void bulkAssign_RowAfterAlreadyAssignedRow_RejectedAsDuplicate() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_1_EMAIL, "Annual Senior", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(2)))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[1].error", containsString("Duplicate entry")));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(500))
				.andExpect(jsonPath("$.results[0].items[0].effectiveFrom").value("2023-01-01"));
		}

		@Test
		@DisplayName("A conflicting active policy for the same leave type is silently superseded")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT })
		void bulkAssign_ConflictingLeaveType_Supersedes() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Senior", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(1)))
				.andExpect(jsonPath("$.results[0].items[0].policyId").value(501));
		}

		@Test
		@DisplayName("A bulk row replacing a policy cancels its pending and revokes its future approved requests")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_EXISTING_ASSIGNMENT,
				SEED_REPLACED_POLICY_LEAVE_REQUESTS })
		void bulkAssign_ReplacingPolicy_VoidsReplacedPolicyRequests() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Senior", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1));

			assertReplacedPolicyRequestsVoided();
		}

		@Test
		@DisplayName("An ambiguous policy name is rejected instead of resolving to an arbitrary policy")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, SEED_AMBIGUOUS_POLICY_NAME })
		void bulkAssign_AmbiguousPolicyName_Rejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error",
						containsString("Multiple active policies found with the name: Annual Standard")));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("Employees who share a name are each matched by their own email")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, GIVE_EMPLOYEE_2_SAME_NAME_AS_EMPLOYEE_1 })
		void bulkAssign_SharedEmployeeName_MatchedByEmail() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(EMPLOYEE_2_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(2))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0));
		}

		@Test
		@DisplayName("Blank, malformed and over-long emails are rejected per row")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_BlankOrInvalidEmail_RowsRejected() throws Exception {
			String longEmail = "a".repeat(PeopleConstants.MAX_EMAIL_LENGTH) + "@x.com";
			String body = bulkBody(bulkRow("", "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow("not-an-email", "Annual Standard", csvDateInCurrentYear(6, 1)),
					bulkRow(longEmail, "Annual Standard", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(3))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error").value("Employee email is required."))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[1].error").value("Invalid email: not-an-email"))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[2].error").value("Invalid email: " + longEmail));
		}

		@Test
		@DisplayName("A deactivated employee's email is rejected and nothing is assigned")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, DEACTIVATE_EMPLOYEE_2 })
		void bulkAssign_DeactivatedEmployeeEmail_RowRejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_2_EMAIL, "Casual Basic", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error",
						containsString("Employee is deactivated or a guest")));

			performGet(leaveAdminToken(), 2).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items", hasSize(0)));
		}

		@Test
		@DisplayName("An employee email that differs only by case and surrounding spaces still matches")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_LooselyFormattedEmployeeEmail_Matches() throws Exception {
			String body = bulkBody(bulkRow("  USER1@Gmail.com ", "annual standard", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0));
		}

		@Test
		@DisplayName("A blank effective date falls back to the employee's hire date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_BlankEffectiveDate_UsesHireDate() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", ""));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0));

			performGet(leaveAdminToken(), 1).andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].items[0].effectiveDateType").value("JOIN_DATE"))
				.andExpect(jsonPath("$.results[0].items[0].effectiveFrom").value(EMPLOYEE_1_JOIN_DATE));
		}

		@Test
		@DisplayName("A blank effective date is rejected when the employee has no hire date")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, NULL_JOIN_DATE_EMPLOYEE_2 })
		void bulkAssign_BlankEffectiveDateWithoutHireDate_Rejected() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_2_EMAIL, "Annual Standard", ""));

			performBulk(leaveAdminToken(), body).andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(1))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs[0].error",
						containsString("has no hire date on record")));
		}

		@Test
		@DisplayName("A request without an assignments field summarises zero rows")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_MissingAssignments_ReturnsEmptySummary() throws Exception {
			performBulk(leaveAdminToken(), "{}").andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.successCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkStatusSummary.failedCount").value(0))
				.andExpect(jsonPath("$.results[0].bulkRecordErrorLogs", hasSize(0)));
		}

		@Test
		@DisplayName("A file above the supported row count is rejected")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES })
		void bulkAssign_TooManyRows_ReturnsBadRequest() throws Exception {
			String[] rows = new String[1001];
			Arrays.fill(rows, bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));

			performBulk(leaveAdminToken(), bulkBody(rows)).andDo(print()).andExpect(status().isBadRequest());
		}

		@Test
		@DisplayName("People admin cannot bulk assign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, USER2_PEOPLE_ADMIN_ONLY })
		void bulkAssign_PeopleAdmin_Forbidden() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));
			performBulk(user2Token(), body).andDo(print()).andExpect(status().isForbidden());
		}

		@Test
		@DisplayName("Super admin without leave admin cannot bulk assign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, USER2_SUPER_ADMIN_ONLY })
		void bulkAssign_SuperAdmin_Forbidden() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));
			performBulk(user2Token(), body).andDo(print()).andExpect(status().isForbidden());
		}

		@Test
		@DisplayName("Leave employee cannot bulk assign")
		@Sql(statements = { SEED_LEAVE_TYPES, SEED_POLICIES, DOWNGRADE_USER2_TO_EMPLOYEE })
		void bulkAssign_LeaveEmployee_Forbidden() throws Exception {
			String body = bulkBody(bulkRow(EMPLOYEE_1_EMAIL, "Annual Standard", csvDateInCurrentYear(6, 1)));
			performBulk(user2Token(), body).andDo(print()).andExpect(status().isForbidden());
		}

	}

	private int currentYear() {
		return timeZoneService.currentOrganizationYear();
	}

	private String isoDateInCurrentYear(int month, int day) {
		return isoDate(currentYear(), month, day);
	}

	private String csvDateInCurrentYear(int month, int day) {
		return csvDate(currentYear(), month, day);
	}

	private static String isoDate(int year, int month, int day) {
		return LocalDate.of(year, month, day).toString();
	}

	private static String csvDate(int year, int month, int day) {
		return String.format("%02d/%02d/%d", day, month, year);
	}

}
