package com.skapp.community.leaveplanner.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum SriLankaYearTwoEntitlement {

	JOINED_JAN_TO_MAR(1, 14F), JOINED_APR_TO_JUN(2, 10F), JOINED_JUL_TO_SEP(3, 7F), JOINED_OCT_TO_DEC(4, 4F);

	private final int joinQuarter;

	private final float days;

	public static float getDaysForJoinQuarter(int joinQuarter) {
		return Arrays.stream(values())
			.filter(entitlement -> entitlement.getJoinQuarter() == joinQuarter)
			.findFirst()
			.map(SriLankaYearTwoEntitlement::getDays)
			.orElseThrow();
	}

}
