package com.skapp.community.leaveplanner.payload.response;

import com.skapp.community.leaveplanner.type.EffectiveDateType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class BulkAssignRecordDto {

	private String employeeName;

	private String policyName;

	private String effectiveDate;

	private LocalDate effectiveFrom;

	private EffectiveDateType effectiveDateType;

}
