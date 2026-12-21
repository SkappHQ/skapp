package com.skapp.community.leaveplanner.constant;

import lombok.experimental.UtilityClass;

import java.util.List;

@UtilityClass
public class LeavePolicyConstant {

	public static final int MAX_NAME_LENGTH = 100;

	public static final float MIN_DAYS = 0.5F;

	public static final float MAX_DAYS = 365F;

	public static final int MIN_WAITING_PERIOD_DAYS = 1;

	public static final float MIN_ACCRUAL_CAP_DAYS = 1F;

	public static final int MAX_BULK_ASSIGN_ROWS = 1000;

	public static final float SRI_LANKA_ACCRUAL_DAYS = 14F;

	public static final int MONTHS_PER_QUARTER = 3;

	public static final List<Float> SRI_LANKA_JOIN_QUARTER_DAYS = List.of(14F, 10F, 7F, 4F);

	public static final String ANNUAL_LEAVE_TYPE_NAME = "Annual";

}
