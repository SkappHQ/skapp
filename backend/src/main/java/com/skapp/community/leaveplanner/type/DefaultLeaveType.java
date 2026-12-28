package com.skapp.community.leaveplanner.type;

import lombok.Getter;

@Getter
public enum DefaultLeaveType {

	ANNUAL("Annual");

	private final String typeName;

	DefaultLeaveType(String typeName) {
		this.typeName = typeName;
	}

}
