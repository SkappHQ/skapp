import {
  Box,
  Divider,
  SelectChangeEvent,
  Stack,
  SxProps,
  Typography
} from "@mui/material";
import { ButtonV2 } from "@skapp/skapp-ui";
import { FC, useEffect } from "react";

import Icon from "~community/common/components/atoms/Icon/Icon";
import Avatar from "~community/common/components/molecules/Avatar/Avatar";
import RoundedSelect, {
  SelectOption
} from "~community/common/components/molecules/RoundedSelect/RoundedSelect";
import { ZIndexEnums } from "~community/common/enums/CommonEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import { concatStrings } from "~community/common/utils/commonUtil";
import PeopleFormTableText from "~community/people/components/molecules/PeopleFormTable/PeopleFormTableText";
import { usePeopleStore } from "~community/people/store/store";
import {
  JobFamilyEmployeeDataType,
  TransferMemberFormType
} from "~community/people/types/JobFamilyTypes";
import {
  getEmployeeDetails,
  getJobTitlesWithJobFamilyId
} from "~community/people/utils/jobFamilyUtils/commonUtils";
import { handleJobFamilyDropDownItemClick } from "~community/people/utils/jobFamilyUtils/jobFamilyUtils";
import { handleJobTitleDropDownItemClick } from "~community/people/utils/jobFamilyUtils/jobTitleUtils";

import styles from "./styles";

interface Props {
  jobFamilyTransfer: boolean;
  description: string;
  initialValues: TransferMemberFormType[] | undefined;
  jobFamily: SelectOption[] | undefined;
  employees: JobFamilyEmployeeDataType[] | undefined;
  handleSubmit: (values: any) => void;
  handleCancel: () => void;
  primaryBtnText: string;
  jobTitleId?: number;
}

const TransferMembersModal: FC<Props> = ({
  jobFamilyTransfer,
  description,
  initialValues,
  jobFamily,
  employees,
  handleSubmit,
  handleCancel,
  primaryBtnText,
  jobTitleId
}) => {
  const classes = styles();

  const translateText = useTranslator("peopleModule", "jobFamily");

  const {
    currentTransferMembersData: values,
    allJobFamilies,
    setCurrentTransferMembersData: setValues
  } = usePeopleStore((state) => state);

  useEffect(() => {
    const dataToSet = values ?? initialValues;
    if (dataToSet) {
      setValues(dataToSet);
    }
  }, [initialValues, values, setValues]);

  const renderSelectedValue = (selectedValue: string) => (
    <PeopleFormTableText variant="body2" sx={classes.seeMoreStyles}>
      {selectedValue}
    </PeopleFormTableText>
  );

  return (
    <Stack sx={classes.wrapper}>
      <Typography>{description}</Typography>
      <Stack sx={classes.contentWrapper}>
        <Stack sx={classes.textWrapper} aria-hidden={true}>
          <Typography
            variant="body1"
            sx={{ ...classes.membersCell } as SxProps}
          >
            {translateText(["member"])}
          </Typography>
          <Typography
            variant="body1"
            sx={
              {
                ...classes.dropDownCell
              } as SxProps
            }
          >
            {translateText(["jobFamily"])}
          </Typography>
          <Typography
            variant="body1"
            sx={
              {
                ...classes.dropDownCell
              } as SxProps
            }
          >
            {translateText(["jobTitle"])}
          </Typography>
        </Stack>
        <Divider sx={classes.divider} aria-hidden={true} />
        <Stack sx={classes.bodyWrapper}>
          <Stack sx={classes.bodyContainer}>
            {values?.map((member: TransferMemberFormType) => {
              const employee = getEmployeeDetails(
                member?.employeeId,
                employees
              );

              const memberName = concatStrings([
                employee?.firstName ?? "",
                employee?.lastName ?? ""
              ]).trim();

              const jobTitleOptions = getJobTitlesWithJobFamilyId(
                jobFamilyTransfer,
                allJobFamilies,
                member.jobFamily?.jobFamilyId ?? 0,
                jobTitleId
              );

              return (
                <Stack key={employee?.employeeId} sx={classes.textWrapper}>
                  <Box sx={classes.membersCell}>
                    <Avatar
                      firstName={employee?.firstName ?? ""}
                      lastName={employee?.lastName ?? ""}
                      src={employee?.authPic ?? ""}
                    />
                    <Box sx={classes.membersName} aria-hidden={true}>
                      <PeopleFormTableText sx={classes.seeMoreStyles}>
                        {memberName}
                      </PeopleFormTableText>
                    </Box>
                  </Box>
                  <Box sx={classes.dropDownCell} aria-hidden={true}>
                    <RoundedSelect
                      id="job-family-select"
                      options={jobFamily ?? []}
                      value={
                        member.jobFamily?.name ??
                        translateText(["jobFamilyDropDownPlaceholder"], {
                          memberName
                        })
                      }
                      renderValue={renderSelectedValue}
                      disabled={!jobFamilyTransfer}
                      onChange={(event: SelectChangeEvent) => {
                        const selectedOption = jobFamily?.find(
                          (option) =>
                            option.value.toString() ===
                            event.target.value.toString()
                        );

                        if (selectedOption !== undefined) {
                          handleJobFamilyDropDownItemClick(
                            employee?.employeeId,
                            selectedOption,
                            values,
                            setValues
                          );
                        }
                      }}
                      customStyles={{
                        menuProps: {
                          sx: {
                            width: "100%",
                            zIndex: ZIndexEnums.NEWMODAL
                          }
                        },
                        select: {
                          width: "9.6875rem",
                          "& .MuiSelect-select": {
                            padding: "0.75rem 2rem 0.75rem 1rem"
                          }
                        }
                      }}
                    />
                  </Box>
                  <Box sx={classes.dropDownCell} aria-hidden={true}>
                    <RoundedSelect
                      id="job-title-select"
                      name="jobTitle"
                      options={jobTitleOptions ?? []}
                      value={
                        member.jobTitle?.name ??
                        translateText(["jobTitleDropDownPlaceholder"], {
                          memberName
                        })
                      }
                      renderValue={renderSelectedValue}
                      disabled={!member.jobFamily?.jobFamilyId}
                      onChange={(event: SelectChangeEvent) => {
                        const selectedOption = jobTitleOptions?.find(
                          (option) =>
                            option.value.toString() ===
                            event.target.value.toString()
                        );

                        if (selectedOption !== undefined) {
                          handleJobTitleDropDownItemClick(
                            employee?.employeeId,
                            selectedOption,
                            values,
                            setValues
                          );
                        }
                      }}
                      customStyles={{
                        menuProps: {
                          sx: {
                            width: "100%",
                            zIndex: ZIndexEnums.NEWMODAL
                          }
                        },
                        select: {
                          width: "9.6875rem",
                          "& .MuiSelect-select": {
                            padding: "0.75rem 2rem 0.75rem 1rem"
                          }
                        }
                      }}
                    />
                  </Box>
                </Stack>
              );
            })}
          </Stack>
        </Stack>
      </Stack>
      <ButtonV2
        type={"submit"}
        variant={"error"}
        onClick={() => handleSubmit(values)}
        icon={<Icon name={IconName.RIGHT_ARROW_ICON} />}
        iconPosition="end"
      >
        {primaryBtnText}
      </ButtonV2>
      <ButtonV2
        variant={"tertiary"}
        onClick={handleCancel}
        icon={<Icon name={IconName.LEFT_ARROW_ICON} />}
        iconPosition="start"
      >
        {translateText(["backBtnText"])}
      </ButtonV2>
    </Stack>
  );
};

export default TransferMembersModal;
