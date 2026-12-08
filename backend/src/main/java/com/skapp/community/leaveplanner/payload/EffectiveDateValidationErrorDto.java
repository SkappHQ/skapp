package com.skapp.community.leaveplanner.payload;

import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EffectiveDateValidationErrorDto {

	private LeaveMessageConstant messageKey;

	private String[] messageArgs;

}
