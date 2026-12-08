package com.skapp.community.leaveplanner.payload;

import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EffectiveDateValidationErrorDto {

	private LeaveMessageConstant messageKey;

	private String[] messageArgs;

}
