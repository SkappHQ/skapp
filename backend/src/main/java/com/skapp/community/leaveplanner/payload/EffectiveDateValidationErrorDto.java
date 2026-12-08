package com.skapp.community.leaveplanner.payload;

import com.skapp.community.leaveplanner.constant.LeaveMessageConstant;

public record EffectiveDateValidationErrorDto(LeaveMessageConstant messageKey, String[] messageArgs) {

}
