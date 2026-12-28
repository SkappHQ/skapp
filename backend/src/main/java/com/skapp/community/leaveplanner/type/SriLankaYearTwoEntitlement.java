package com.skapp.community.leaveplanner.type;

import lombok.Getter;

@Getter
public enum SriLankaYearTwoEntitlement {

	JOINED_JAN_TO_MAR(14F), JOINED_APR_TO_JUN(10F), JOINED_JUL_TO_SEP(7F), JOINED_OCT_TO_DEC(4F);

	private final float days;

	SriLankaYearTwoEntitlement(float days) {
		this.days = days;
	}

}
