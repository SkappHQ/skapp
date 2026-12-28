package com.skapp.community.leaveplanner.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DefaultLeaveType {

	ANNUAL("Annual");

	private final String typeName;

}
