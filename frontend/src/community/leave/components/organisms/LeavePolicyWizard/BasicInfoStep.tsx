import { Dropdown, InputField } from "@skapp/skapp-ui";
import { FormikErrors, FormikTouched } from "formik";
import { ChangeEvent, FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";
import { getEmoji } from "~community/common/utils/commonUtil";
import { useGetPolicyLeaveTypes } from "~community/leave/api/PolicyLeaveTypeApi";
import { ANNUAL_LEAVE_TYPE_NAME } from "~community/leave/constants/leavePolicyConstants";
import { UNPAGINATED_SIZE } from "~community/leave/constants/policyLeaveTypeConstants";
import {
  LeaveLawType,
  LeavePolicyFormData
} from "~community/leave/types/LeavePolicyTypes";

import WizardSection from "./WizardSection";

interface Props {
  formData: LeavePolicyFormData;
  onChange: (values: Partial<LeavePolicyFormData>) => void;
  errors: FormikErrors<LeavePolicyFormData>;
  touched: FormikTouched<LeavePolicyFormData>;
}

const BasicInfoStep: FC<Props> = ({ formData, onChange, errors, touched }) => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "createPolicy"
  );

  const { data: policyLeaveTypes, isLoading } = useGetPolicyLeaveTypes({
    isActive: true,
    page: 0,
    size: UNPAGINATED_SIZE
  });

  const leaveTypeOptions = (policyLeaveTypes?.items ?? []).map((leaveType) => ({
    id: String(leaveType.id),
    label: leaveType.emojiCode
      ? `${getEmoji(leaveType.emojiCode)} ${leaveType.name}`
      : leaveType.name,
    value: String(leaveType.id)
  }));

  const policyNameError = touched.policyName ? errors.policyName : undefined;
  const leaveTypeError = touched.leaveType ? errors.leaveType : undefined;

  const handleLeaveTypeChange = (value: string): void => {
    const isAnnualLeaveType =
      policyLeaveTypes?.items.find(
        (leaveType) => String(leaveType.id) === value
      )?.name === ANNUAL_LEAVE_TYPE_NAME;
    onChange({
      leaveType: value,
      leaveTypeName:
        leaveTypeOptions.find((option) => option.value === value)?.label ??
        value,
      isAnnualLeaveType,
      lawType: isAnnualLeaveType ? formData.lawType : LeaveLawType.NONE
    });
  };

  return (
    <div className="flex flex-1 flex-col gap-8">
      <WizardSection title={translateText(["basicInfo", "basicDetailsTitle"])}>
        <div className="flex max-w-3xl flex-col gap-4">
          <div className="w-1/2">
            <InputField
              label={translateText(["basicInfo", "policyNameLabel"])}
              name="policyName"
              type="text"
              required
              value={formData.policyName}
              placeholder={translateText([
                "basicInfo",
                "policyNamePlaceholder"
              ])}
              state={policyNameError ? "error" : "default"}
              errorMessage={policyNameError}
              onChange={(event: ChangeEvent<HTMLInputElement>) =>
                onChange({ policyName: event.target.value })
              }
              fullWidth
            />
          </div>
          <div className="flex w-1/2 flex-col gap-1.5">
            <Dropdown
              id="leave-policy-leave-type"
              label={translateText(["basicInfo", "leaveTypeLabel"])}
              required
              value={formData.leaveType}
              placeholder={translateText(["basicInfo", "leaveTypePlaceholder"])}
              options={leaveTypeOptions}
              variant={leaveTypeError ? "primary-error" : "primary"}
              errorMessage={leaveTypeError}
              onChange={handleLeaveTypeChange}
              width="100%"
              className="rounded-lg"
            />
            {!isLoading && leaveTypeOptions.length === 0 && (
              <p role="alert" className="body2 text-semantic-amber-text">
                {translateText(["noLeaveTypesWarning"])}
              </p>
            )}
          </div>
        </div>
      </WizardSection>
    </div>
  );
};

export default BasicInfoStep;
