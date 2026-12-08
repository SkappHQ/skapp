import { ButtonV2 } from "@skapp/skapp-ui";
import { useFormik } from "formik";
import { Dispatch, SetStateAction, useEffect, useMemo, useState } from "react";
import { useShallow } from "zustand/react/shallow";

import Icon from "~community/common/components/atoms/Icon/Icon";
import TeamMemberAutocompleteSearch from "~community/common/components/molecules/AutocompleteSearch/TeamMemberAutocompleteSearch";
import InputField from "~community/common/components/molecules/InputField/InputField";
import KebabMenu from "~community/common/components/molecules/KebabMenu/KebabMenu";
import { ZIndexEnums } from "~community/common/enums/CommonEnums";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { hasSpecialCharacter } from "~community/common/regex/regexPatterns";
import { IconName } from "~community/common/types/IconTypes";
import { getBlinkClass } from "~community/common/utils/commonUtil";
import { useGetSearchedEmployees } from "~community/people/api/PeopleApi";
import { useCreateTeam, useUpdateTeam } from "~community/people/api/TeamApi";
import AddTeamMemberRow from "~community/people/components/molecules/AddTeamMemberRow/AddTeamMemberRow";
import AddTeamSelectMembers from "~community/people/components/molecules/AddTeamSelectMembers/AddTeamSelectMembers";
import { characterLengths } from "~community/people/constants/stringConstants";
import { MemberTypes } from "~community/people/enums/TeamEnums";
import { usePeopleStore } from "~community/people/store/store";
import { SystemPermissionTypes } from "~community/people/types/AddNewResourceTypes";
import {
  EmployeeDataType,
  EmployeeType
} from "~community/people/types/EmployeeTypes";
import {
  AddTeamType,
  TeamMemberTypes,
  TeamModelTypes
} from "~community/people/types/TeamTypes";
import { addEditTeamValidationSchema } from "~community/people/utils/validation";
import { QuickSetupModalTypeEnums } from "~enterprise/common/enums/Common";
import { useCommonEnterpriseStore } from "~enterprise/common/store/commonStore";

interface Props {
  tempTeamDetails: AddTeamType | undefined;
  setTempTeamDetails: Dispatch<SetStateAction<AddTeamType | undefined>>;
  setCurrentTeamFormData: Dispatch<SetStateAction<AddTeamType | undefined>>;
  isEditingTeamChanged: boolean;
  setLatestTeamId?: Dispatch<SetStateAction<number | null | undefined>>;
}

const AddEditTeamModal = ({
  tempTeamDetails,
  setTempTeamDetails,
  setCurrentTeamFormData,
  isEditingTeamChanged,
  setLatestTeamId
}: Props) => {
  const translateText = useTranslator("peopleModule", "teams");

  const { setToastMessage } = useToast();

  const { isPeopleAdmin } = useSessionData();

  const {
    teamModalType,
    currentEditingTeam,
    setTeamModalType,
    setIsTeamModalOpen
  } = usePeopleStore(
    useShallow((state) => ({
      teamModalType: state.teamModalType,
      currentEditingTeam: state.currentEditingTeam,
      setTeamModalType: state.setTeamModalType,
      setIsTeamModalOpen: state.setIsTeamModalOpen
    }))
  );

  const {
    ongoingQuickSetup,
    setQuickSetupModalType,
    stopAllOngoingQuickSetup
  } = useCommonEnterpriseStore(
    useShallow((state) => ({
      ongoingQuickSetup: state.ongoingQuickSetup,
      setQuickSetupModalType: state.setQuickSetupModalType,
      stopAllOngoingQuickSetup: state.stopAllOngoingQuickSetup
    }))
  );

  const [searchTerm, setSearchTerm] = useState<string>("");
  const [searchErrors, _setSearchErrors] = useState<string | undefined>(
    undefined
  );
  const [isMemberDropdownOpen, setIsMemberDropdownOpen] =
    useState<boolean>(false);
  const [isSelectingMembers, setIsSelectingMembers] = useState<boolean>(false);

  const initialValues: AddTeamType = {
    teamId: currentEditingTeam?.teamId as number,
    teamName: "",
    teamMembers: [],
    teamSupervisors: []
  };

  const onAddSuccess = () => {
    if (ongoingQuickSetup.DEFINE_TEAMS) {
      setQuickSetupModalType(QuickSetupModalTypeEnums.IN_PROGRESS_START_UP);
      stopAllOngoingQuickSetup();
    }
    setIsTeamModalOpen(false);
    setTeamModalType(TeamModelTypes.ADD_TEAM);
    setToastMessage({
      open: true,
      toastType: "success",
      title: translateText(["teamCreateSuccessTitle"]),
      description: translateText(["teamCreateSuccessDes"]),
      isIcon: true
    });
  };

  const onAddError = (error: any) => {
    if (
      error?.response?.data?.results?.[0]?.messageKey ===
      "PEOPLE_ERROR_TEAM_NAME_ALREADY_EXISTS"
    ) {
      setFieldError("teamName", translateText(["teamNameDuplicateError"]));
      return;
    }

    setToastMessage({
      open: true,
      toastType: "error",
      title: translateText(["teamCreateFailTitle"]),
      description: translateText(["teamCreateFailDes"]),
      isIcon: true
    });
  };

  const onUpdateSuccess = () => {
    setIsTeamModalOpen(false);
    setTeamModalType(TeamModelTypes.EDIT_TEAM);
    setToastMessage({
      open: true,
      toastType: "success",
      title: translateText(["teamUpdateSuccessTitle"]),
      description: translateText(["teamUpdateSuccessDes"]),
      isIcon: true
    });
  };

  const onUpdateError = (error: any) => {
    if (
      error?.response?.data?.results?.[0]?.messageKey ===
      "PEOPLE_ERROR_TEAM_NAME_ALREADY_EXISTS"
    ) {
      setFieldError("teamName", translateText(["teamNameDuplicateError"]));
      return;
    }

    setToastMessage({
      open: true,
      toastType: "error",
      title: translateText(["teamUpdateFailTitle"]),
      description: translateText(["teamUpdateFailDes"]),
      isIcon: true
    });
  };

  const {
    mutate: createTeamMutate,
    data,
    isSuccess
  } = useCreateTeam(onAddSuccess, onAddError);

  const { mutate: updateTeamMutate } = useUpdateTeam(
    onUpdateSuccess,
    onUpdateError
  );

  useEffect(() => {
    if (data && isSuccess) setLatestTeamId?.(data?.data?.results[0]?.teamId);
  }, [data, isSuccess]);

  const onSubmit = (values: typeof initialValues) => {
    if (values?.teamSupervisors?.length === 0) {
      setToastMessage({
        open: true,
        toastType: "error",
        title: translateText(["supervisorRequiredErrorTitle"]),
        description: translateText(["supervisorRequiredErrorDes"]),
        isIcon: true
      });
    } else if (teamModalType === TeamModelTypes.ADD_TEAM) {
      createTeamMutate(values);
    } else if (teamModalType === TeamModelTypes.EDIT_TEAM) {
      updateTeamMutate({
        teamId: currentEditingTeam?.teamId as number,
        ...values
      });
    }
  };

  const teamAddForm = useFormik({
    initialValues,
    validationSchema: addEditTeamValidationSchema(translateText),
    onSubmit,
    validateOnChange: false
  });

  const { values, errors, handleSubmit, setFieldValue, setFieldError } =
    teamAddForm;

  const allSelectedUsers = [
    ...(values?.teamMembers || []),
    ...(values?.teamSupervisors || [])
  ];

  const kebabMenuOptions = [
    {
      id: 1,
      text: translateText(["removeMemberLabel"]),
      onClickHandler: () => {
        setIsSelectingMembers(true);
      },
      isDisabled: allSelectedUsers?.length === 0
    }
  ];

  const onSelectUser = async (user: EmployeeType): Promise<void> => {
    if (
      !allSelectedUsers?.some(
        (selectedUser) =>
          selectedUser?.employeeId === parseInt(user?.employeeId?.toString())
      )
    )
      setFieldValue("teamMembers", [...(values?.teamMembers || []), user]);
    setSearchTerm("");
  };

  const setTeamMembers = (teamMembers: TeamMemberTypes) => {
    setFieldValue("teamMembers", teamMembers?.members);
    setFieldValue("teamSupervisors", teamMembers?.supervisor);
  };

  const handleMemberDropdownOpen = () => {
    setIsMemberDropdownOpen(true);
  };

  const handleMemberDropdownClose = () => {
    setIsMemberDropdownOpen(false);
  };

  const { data: searchedEmployeesData, isFetching: isSearchingEmployees } =
    useGetSearchedEmployees(
      searchTerm,
      SystemPermissionTypes.EMPLOYEES,
      undefined,
      isMemberDropdownOpen
    );

  const suggestions = useMemo(() => {
    if (!searchedEmployeesData) return [];

    const filteredEmployees = searchedEmployeesData?.filter(
      (employee: EmployeeDataType) => {
        if (allSelectedUsers?.length === 0) return true;

        const isAlreadySelected = allSelectedUsers?.some((selectedUser) => {
          const isSelected = selectedUser?.employeeId !== employee?.employeeId;

          return !isSelected;
        });

        return !isAlreadySelected;
      }
    );

    return filteredEmployees;
  }, [searchedEmployeesData, allSelectedUsers]);

  const handleCancel = () => {
    if (
      teamModalType === TeamModelTypes.ADD_TEAM &&
      (allSelectedUsers?.length > 0 || values?.teamName?.length > 0)
    ) {
      setTempTeamDetails(values);
      setTeamModalType(TeamModelTypes.UNSAVED_ADD_TEAM);
    } else if (
      teamModalType === TeamModelTypes.EDIT_TEAM &&
      isEditingTeamChanged
    ) {
      setTempTeamDetails(values);
      setTeamModalType(TeamModelTypes.UNSAVED_EDIT_TEAM);
    } else {
      stopAllOngoingQuickSetup();
      setIsTeamModalOpen(false);
      setTeamModalType(TeamModelTypes.ADD_TEAM);
    }
  };

  useEffect(() => {
    if (tempTeamDetails && teamModalType === TeamModelTypes.ADD_TEAM) {
      setFieldValue("teamName", tempTeamDetails?.teamName);
      setFieldValue("teamMembers", tempTeamDetails?.teamMembers);
      setFieldValue("teamSupervisors", tempTeamDetails?.teamSupervisors);
      setTempTeamDetails(undefined);
    }
  }, [setFieldValue, setTempTeamDetails, teamModalType, tempTeamDetails]);

  useEffect(() => {
    setCurrentTeamFormData(values);
  }, [setCurrentTeamFormData, values]);

  useEffect(() => {
    if (
      teamModalType === TeamModelTypes.EDIT_TEAM &&
      currentEditingTeam &&
      !tempTeamDetails
    ) {
      setFieldValue("teamName", currentEditingTeam?.teamName);
      setFieldValue("teamMembers", currentEditingTeam?.teamMembers);
      setFieldValue("teamSupervisors", currentEditingTeam?.supervisors);
    } else if (
      teamModalType === TeamModelTypes.EDIT_TEAM &&
      currentEditingTeam &&
      tempTeamDetails
    ) {
      setFieldValue("teamName", tempTeamDetails?.teamName);
      setFieldValue("teamMembers", tempTeamDetails?.teamMembers);
      setFieldValue("teamSupervisors", tempTeamDetails?.teamSupervisors);
      if (!tempTeamDetails?.teamName) {
        setFieldError("teamName", translateText(["teamNameError"]));
      }
      if (
        tempTeamDetails?.teamSupervisors?.length === 0 &&
        tempTeamDetails?.teamMembers?.length > 0
      ) {
        setToastMessage({
          open: true,
          toastType: "error",
          title: translateText(["supervisorRequiredErrorTitle"]),
          description: translateText(["supervisorRequiredErrorDes"]),
          isIcon: true
        });
      }
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    currentEditingTeam,
    handleSubmit,
    setFieldValue,
    teamModalType,
    tempTeamDetails
  ]);

  return (
    <div aria-hidden="true">
      <InputField
        id="team-name-input"
        inputName={"teamName"}
        label={translateText(["teamNameInputLabel"])}
        error={errors.teamName}
        value={values.teamName}
        inputStyle={{ mt: "0.25rem" }}
        inputBaseStyle={{ color: "text.secondary" }}
        labelStyles={{ fontWeight: 500 }}
        onChange={(e) => {
          setFieldValue(
            "teamName",
            e.target.value?.replace(hasSpecialCharacter(), "")
          );
          setFieldError("teamName", undefined);
        }}
        required
        placeHolder={translateText(["teamNameInputPlaceholder"])}
        maxLength={characterLengths.TEAM_NAME_LENGTH}
        isDisabled={!isPeopleAdmin}
      />
      {isPeopleAdmin && (
        <div className="mt-2">
          <TeamMemberAutocompleteSearch
            isDisabled={false}
            name="searchTeamMemberInput"
            required={true}
            clearInputValueAfterSelect={true}
            id={{
              textField: "search-team-member-text-field",
              autocomplete: "search-team-member-autocomplete"
            }}
            label={translateText(["addMemberInputLabel"])}
            placeholder={translateText(["addMemberInputPlaceholder"])}
            options={(suggestions ?? []) as EmployeeType[]}
            value={undefined}
            inputValue={searchTerm}
            isLoading={isSearchingEmployees}
            onOpen={handleMemberDropdownOpen}
            onClose={handleMemberDropdownClose}
            onInputChange={(value) => setSearchTerm(value)}
            onChange={(value) => onSelectUser(value)}
            error={searchErrors}
          />
        </div>
      )}
      {!isSelectingMembers && allSelectedUsers?.length > 0 && (
        <div>
          <div className="flex flex-row justify-between mr-5 mt-2">
            <p className="text-base font-medium leading-6">
              {translateText(["memberListTitle"])}
            </p>
            {isPeopleAdmin && (
              <KebabMenu
                id="add-team-kebab-menu"
                menuItems={kebabMenuOptions}
                icon={<Icon name={IconName.MORE_ICON} />}
                customStyles={{ menu: { zIndex: ZIndexEnums.NEWMODAL } }}
              />
            )}
          </div>
          <div
            className="pr-0.5 mt-3 max-h-[20vh] overflow-auto flex flex-col gap-3"
            id={values.teamMembers?.length > 0 ? "team-members-list" : ""}
          >
            {values?.teamSupervisors?.map(
              (employee: EmployeeDataType, index) => (
                <AddTeamMemberRow
                  id={"supervisor-".concat(index.toString())}
                  key={employee?.employeeId}
                  userType={MemberTypes.SUPERVISOR}
                  employeeData={employee}
                  teamMembers={{
                    supervisor: values.teamSupervisors,
                    members: values.teamMembers
                  }}
                  setTeamMembers={setTeamMembers}
                />
              )
            )}
            {values.teamMembers.map((employee: EmployeeDataType, index) => (
              <AddTeamMemberRow
                id={"member-".concat(index.toString())}
                key={employee?.employeeId}
                userType={MemberTypes.MEMBER}
                employeeData={employee}
                teamMembers={{
                  supervisor: values.teamSupervisors,
                  members: values.teamMembers
                }}
                setTeamMembers={setTeamMembers}
              />
            ))}
          </div>
        </div>
      )}
      {isSelectingMembers && (
        <AddTeamSelectMembers
          allUsers={allSelectedUsers}
          teamMembers={{
            supervisor: values?.teamSupervisors,
            members: values?.teamMembers
          }}
          setIsSelectMembersOpen={setIsSelectingMembers}
          setTeamMembers={setTeamMembers}
        />
      )}
      {!isSelectingMembers && isPeopleAdmin && (
        <div className="flex flex-row justify-end gap-3 mt-4">
          <ButtonV2
            variant={"tertiary"}
            onClick={handleCancel}
            icon={<Icon name={IconName.CLOSE_ICON} />}
            iconPosition="end"
          >
            {translateText(["cancelBtnText"])}
          </ButtonV2>
          <ButtonV2
            variant={"primary"}
            onClick={() => handleSubmit()}
            className={getBlinkClass(
              values.teamName && values.teamSupervisors?.length > 0
                ? ongoingQuickSetup.DEFINE_TEAMS
                : false
            )}
            icon={<Icon name={IconName.RIGHT_ARROW_ICON} />}
            iconPosition="end"
          >
            {translateText(["saveBtnText"])}
          </ButtonV2>
        </div>
      )}
      {!isPeopleAdmin && (
        <div className="flex flex-row justify-end gap-3 mt-4">
          <ButtonV2
            variant={"tertiary"}
            onClick={handleCancel}
            icon={<Icon name={IconName.LEFT_ARROW_ICON} />}
            iconPosition="start"
          >
            {translateText(["goBackBtnText"])}
          </ButtonV2>
        </div>
      )}
    </div>
  );
};

export default AddEditTeamModal;
