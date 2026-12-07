import { Box, Stack, Typography } from "@mui/material";
import { ButtonV2 } from "@skapp/skapp-ui";
import { useEffect, useState } from "react";

import SwitchRow from "~community/common/components/atoms/SwitchRow/SwitchRow";
import DropdownList from "~community/common/components/molecules/DropdownList/DropdownList";
import Modal from "~community/common/components/organisms/Modal/Modal";
import { appModes } from "~community/common/constants/configs";
import { GlobalLoginMethod } from "~community/common/enums/CommonEnums";
import { ToastType } from "~community/common/enums/ComponentEnums";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { useToast } from "~community/common/providers/ToastProvider";
import { DropdownListType } from "~community/common/types/CommonTypes";
import { IconName } from "~community/common/types/IconTypes";
import { useGetSuperAdminCount } from "~community/configurations/api/userRolesApi";
import { AllowedGrantableRolesType } from "~community/configurations/types/UserRolesTypes";
import { useHasSupervisorRoles } from "~community/people/api/PeopleApi";
import { MAX_SUPERVISOR_LIMIT } from "~community/people/constants/configs";
import {
  AccountStatusTypes,
  Role,
  RoleModuleEnum,
  RoleNameEnum
} from "~community/people/enums/PeopleEnums";
import useStepper from "~community/people/hooks/useStepper";
import useSystemPermissionFormHandlers from "~community/people/hooks/useSystemPermissionFormHandlers";
import { usePeopleStore } from "~community/people/store/store";
import { L2SystemPermissionsType } from "~community/people/types/PeopleTypes";
import { getRoleTranslationKey } from "~community/people/utils/PeopleDirectoryUtils";
import { useHandlePeopleEdit } from "~community/people/utils/peopleEditFlowUtils/useHandlePeopleEdit";
import { useGetEnvironment } from "~enterprise/common/hooks/useGetEnvironment";
import { useCommonEnterpriseStore } from "~enterprise/common/store/commonStore";
import { isPasswordResetTenant } from "~enterprise/common/utils/tenantUtil";

import AddSectionButtonWrapper from "../../molecules/AddSectionButtonWrapper/AddSectionButtonWrapper";
import EditSectionButtonWrapper from "../../molecules/EditSectionButtonWrapper/EditSectionButtonWrapper";
import PeopleFormSectionWrapper from "../PeopleFormSectionWrapper/PeopleFormSectionWrapper";
import SystemCredentials from "../SystemCredentials/SystemCredentials";
import styles from "./styles";

interface Props {
  isProfileView?: boolean;
  isUpdate?: boolean;
  isAddFlow?: boolean;
  isReadOnly?: boolean;
  isPeopleAdminViewingOwnProfile?: boolean;
}

const SystemPermissionFormSection = ({
  isProfileView,
  isUpdate,
  isAddFlow,
  isReadOnly = false,
  isPeopleAdminViewingOwnProfile = false
}: Props) => {
  const classes = styles();
  const environment = useGetEnvironment();
  const globalLoginMethod = useCommonEnterpriseStore(
    (state) => state.globalLoginMethod
  );

  const translateText = useTranslator(
    "peopleModule",
    "addResource",
    "systemPermissions"
  );
  const commonText = useTranslator("peopleModule", "addResource", "commonText");
  const roleTranslateText = useTranslator("peopleModule", "roleLimitation");
  const roleLabelText = useTranslator(
    "peopleModule",
    "peoples.filters.userRolesFilters"
  );

  const [openModal, setOpenModal] = useState(false);
  const [modalDescription, setModalDescription] = useState("");
  const {
    employee,
    nextStep,
    initialEmployee,
    isUnsavedModalSaveButtonClicked,
    isUnsavedModalDiscardButtonClicked,
    isCancelModalConfirmButtonClicked,
    setEmployee,
    setIsUnsavedChangesModalOpen,
    setIsUnsavedModalSaveButtonClicked,
    setIsUnsavedModalDiscardButtonClicked,
    setCurrentStep,
    setIsCancelChangesModalOpen,
    setIsCancelModalConfirmButtonClicked
  } = usePeopleStore((state) => state);

  const { handleMutate } = useHandlePeopleEdit();

  const { data: supervisedData } = useHasSupervisorRoles(
    Number(employee.common?.employeeId)
  );

  const { data: superAdminCount } = useGetSuperAdminCount();
  const { setToastMessage } = useToast();

  const {
    permissions,
    grantablePermission,
    handleRoleDropdown,
    handleSuperAdminToggle,
    roleLimitMapping
  } = useSystemPermissionFormHandlers();

  const {
    isAttendanceModuleEnabled,
    isLeaveModuleEnabled,
    isEsignatureModuleEnabled,
    isSuperAdmin,
    isInvoiceModuleEnabled
  } = useSessionData();

  const hasOtherSuperAdmins = isSuperAdmin && superAdminCount > 1;

  const { handleNext } = useStepper();

  const isInputsDisabled =
    employee?.common?.accountStatus === AccountStatusTypes.TERMINATED;

  const isDropdownDisabled =
    isProfileView ||
    (permissions.isSuperAdmin && !hasOtherSuperAdmins) ||
    isInputsDisabled ||
    (isReadOnly && !hasOtherSuperAdmins);

  const isPeopleDropdownDisabled =
    isProfileView ||
    (permissions.isSuperAdmin && !hasOtherSuperAdmins) ||
    isInputsDisabled ||
    (isReadOnly && !isPeopleAdminViewingOwnProfile && !hasOtherSuperAdmins);

  const isTargetPeopleAdminOrAbove =
    initialEmployee?.systemPermissions?.isSuperAdmin === true ||
    initialEmployee?.systemPermissions?.peopleRole === Role.PEOPLE_ADMIN;

  const shouldShowSystemCredentials =
    isUpdate &&
    !isInputsDisabled &&
    !isReadOnly &&
    (isSuperAdmin ||
      isPeopleAdminViewingOwnProfile ||
      !isTargetPeopleAdminOrAbove) &&
    (environment === appModes.COMMUNITY ||
      (globalLoginMethod === GlobalLoginMethod.CREDENTIALS &&
        isPasswordResetTenant() &&
        initialEmployee?.common?.accountStatus === AccountStatusTypes.PENDING));

  const onSave = () => {
    if (
      initialEmployee.systemPermissions?.isSuperAdmin &&
      !employee.systemPermissions?.isSuperAdmin
    ) {
      const rolesToAssign = {
        peopleRole: employee?.systemPermissions?.peopleRole,
        leaveRole: employee?.systemPermissions?.leaveRole,
        attendanceRole: employee?.systemPermissions?.attendanceRole,
        esignRole: employee?.systemPermissions?.esignRole,
        invoiceRole: employee?.systemPermissions?.invoiceRole,
        pmRole: employee?.systemPermissions?.pmRole,
        crmRole: employee?.systemPermissions?.crmRole
      };

      const errorsToShow = [];

      for (const [roleKey, roleValue] of Object.entries(rolesToAssign)) {
        const roleData =
          roleLimitMapping[roleKey as keyof L2SystemPermissionsType]?.[
            roleValue as Role
          ];
        if (roleData?.limitExceeded) {
          errorsToShow.push(roleData);
        }
      }

      if (errorsToShow.length > 1) {
        setToastMessage({
          open: true,
          toastType: ToastType.ERROR,
          title: roleTranslateText(["userRoleLimitationTitle"]),
          description: roleTranslateText(["userRoleLimitationDescription"]),
          isIcon: true
        });
      } else if (errorsToShow.length === 1) {
        setToastMessage({
          open: true,
          toastType: ToastType.ERROR,
          title: roleTranslateText([errorsToShow[0]?.title]),
          description: roleTranslateText([errorsToShow[0]?.description]),
          isIcon: true
        });
      }

      if (errorsToShow.length > 0) {
        return;
      }
    }
    const isLeaveDowngraded =
      employee?.systemPermissions?.leaveRole === Role.LEAVE_EMPLOYEE &&
      (initialEmployee?.systemPermissions?.leaveRole === Role.LEAVE_ADMIN ||
        initialEmployee?.systemPermissions?.leaveRole === Role.LEAVE_MANAGER);

    const isAttendanceDowngraded =
      employee?.systemPermissions?.attendanceRole ===
        Role.ATTENDANCE_EMPLOYEE &&
      (initialEmployee?.systemPermissions?.attendanceRole ===
        Role.ATTENDANCE_ADMIN ||
        initialEmployee?.systemPermissions?.attendanceRole ===
          Role.ATTENDANCE_MANAGER);

    if (
      (isLeaveDowngraded || isAttendanceDowngraded) &&
      (supervisedData?.isPrimaryManager ||
        supervisedData?.isSecondaryManager ||
        supervisedData?.isTeamSupervisor)
    ) {
      if (
        supervisedData?.isPrimaryManager ||
        supervisedData?.isSecondaryManager
      ) {
        setModalDescription(translateText(["demoteUserSupervisingEmployee"]));
        setOpenModal(true);
      } else if (supervisedData?.isTeamSupervisor) {
        setModalDescription(translateText(["demoteUserSupervisingTeams"]));
        setOpenModal(true);
      }
    } else if (
      employee.systemPermissions?.isSuperAdmin &&
      initialEmployee.systemPermissions?.isSuperAdmin &&
      superAdminCount >= MAX_SUPERVISOR_LIMIT
    ) {
      setToastMessage({
        toastType: ToastType.ERROR,
        title: translateText(["maxSupervisorCountReached"]),
        description: translateText(["maxSupervisorCountReachedDescription"]),
        open: true
      });
    } else {
      if (isAddFlow) {
        handleNext();
      } else {
        setCurrentStep(nextStep);
        setIsUnsavedChangesModalOpen(false);
        setIsUnsavedModalSaveButtonClicked(false);

        handleMutate();
        setEmployee(employee);
      }
    }
  };
  const onCancel = () => {
    setEmployee(initialEmployee);
    setIsUnsavedChangesModalOpen(false);
    setIsUnsavedModalDiscardButtonClicked(false);
    setIsCancelChangesModalOpen(false);
    setIsCancelModalConfirmButtonClicked(false);
  };

  const handleCancel = () => {
    setIsCancelChangesModalOpen(true);
  };

  useEffect(() => {
    if (isUnsavedModalSaveButtonClicked) {
      onSave();
    } else if (isUnsavedModalDiscardButtonClicked) {
      onCancel();
    }
  }, [isUnsavedModalDiscardButtonClicked, isUnsavedModalSaveButtonClicked]);

  useEffect(() => {
    if (isCancelModalConfirmButtonClicked) {
      onCancel();
    }
  }, [isCancelModalConfirmButtonClicked]);

  const isRoleMissing = (
    category: keyof AllowedGrantableRolesType,
    roleLabel: string
  ) => {
    return !grantablePermission?.[category]?.some(
      (role) => role.label === roleLabel
    );
  };

  const isAssignedRoleRestricted = (
    category: keyof AllowedGrantableRolesType,
    role?: Role
  ): boolean => {
    if (!grantablePermission) return false;

    return (
      !!role &&
      role !== Role.INVOICE_NONE &&
      role !== Role.CRM_NONE &&
      !grantablePermission[category]?.some((item) => item.value === role)
    );
  };

  const getRoleItemList = (
    category: keyof AllowedGrantableRolesType,
    role?: Role
  ): DropdownListType[] => {
    if (!grantablePermission) return [];

    if (!role || !isAssignedRoleRestricted(category, role)) {
      return grantablePermission[category];
    }

    return [
      ...grantablePermission[category],
      { value: role, label: roleLabelText([getRoleTranslationKey(role)]) }
    ];
  };

  return (
    <Box role="region" aria-labelledby="page-title subtitle-next-to-title">
      <PeopleFormSectionWrapper
        title={translateText(["title"])}
        pageHead={translateText(["head"])}
        containerStyles={classes.layoutContainerStyles}
        dividerStyles={classes.layoutDividerStyles}
      >
        <>
          {(isSuperAdmin || employee?.systemPermissions?.isSuperAdmin) && (
            <SwitchRow
              labelId="super-admin"
              label={translateText(["superAdmin"])}
              disabled={!isSuperAdmin || isPeopleAdminViewingOwnProfile}
              checked={permissions.isSuperAdmin as boolean}
              onChange={(checked: boolean) => handleSuperAdminToggle(checked)}
              wrapperStyles={classes.switchRowWrapper}
              icon={!isInputsDisabled ? IconName.SUPER_ADMIN_ICON : undefined}
            />
          )}

          <Stack sx={classes.dropdownContainer}>
            {(!isRoleMissing(RoleModuleEnum.PEOPLE, RoleNameEnum.ADMIN) ||
              !isRoleMissing(RoleModuleEnum.PEOPLE, RoleNameEnum.MANAGER) ||
              isAssignedRoleRestricted(
                RoleModuleEnum.PEOPLE,
                permissions.peopleRole
              )) && (
              <DropdownList
                inputName={"peopleRole"}
                label={translateText(["people"])}
                itemList={getRoleItemList(
                  RoleModuleEnum.PEOPLE,
                  permissions.peopleRole
                )}
                value={permissions.peopleRole}
                componentStyle={classes.dropdownListComponentStyles}
                checkSelected
                onChange={(event) =>
                  handleRoleDropdown("peopleRole", event.target.value as Role)
                }
                isDisabled={
                  isPeopleDropdownDisabled ||
                  isAssignedRoleRestricted(
                    RoleModuleEnum.PEOPLE,
                    permissions.peopleRole
                  )
                }
              />
            )}

            {isLeaveModuleEnabled &&
              (!isRoleMissing(RoleModuleEnum.LEAVE, RoleNameEnum.ADMIN) ||
                !isRoleMissing(RoleModuleEnum.LEAVE, RoleNameEnum.MANAGER) ||
                isAssignedRoleRestricted(
                  RoleModuleEnum.LEAVE,
                  permissions.leaveRole
                )) && (
                <DropdownList
                  inputName={"leaveRole"}
                  label={translateText(["leave"])}
                  itemList={getRoleItemList(
                    RoleModuleEnum.LEAVE,
                    permissions.leaveRole
                  )}
                  value={permissions.leaveRole}
                  checkSelected
                  componentStyle={classes.dropdownListComponentStyles}
                  onChange={(event) =>
                    handleRoleDropdown("leaveRole", event.target.value as Role)
                  }
                  isDisabled={
                    isDropdownDisabled ||
                    isAssignedRoleRestricted(
                      RoleModuleEnum.LEAVE,
                      permissions.leaveRole
                    )
                  }
                />
              )}

            {isAttendanceModuleEnabled &&
              (!isRoleMissing(RoleModuleEnum.ATTENDANCE, RoleNameEnum.ADMIN) ||
                !isRoleMissing(
                  RoleModuleEnum.ATTENDANCE,
                  RoleNameEnum.MANAGER
                ) ||
                isAssignedRoleRestricted(
                  RoleModuleEnum.ATTENDANCE,
                  permissions.attendanceRole
                )) && (
                <DropdownList
                  inputName={"attendanceRole"}
                  label={translateText(["attendance"])}
                  itemList={getRoleItemList(
                    RoleModuleEnum.ATTENDANCE,
                    permissions.attendanceRole
                  )}
                  value={permissions.attendanceRole}
                  componentStyle={classes.dropdownListComponentStyles}
                  checkSelected
                  onChange={(event) =>
                    handleRoleDropdown(
                      "attendanceRole",
                      event.target.value as Role
                    )
                  }
                  isDisabled={
                    isDropdownDisabled ||
                    isAssignedRoleRestricted(
                      RoleModuleEnum.ATTENDANCE,
                      permissions.attendanceRole
                    )
                  }
                />
              )}

            {isEsignatureModuleEnabled &&
              (!isRoleMissing(RoleModuleEnum.ESIGN, RoleNameEnum.ADMIN) ||
                !isRoleMissing(RoleModuleEnum.ESIGN, RoleNameEnum.SENDER) ||
                isAssignedRoleRestricted(
                  RoleModuleEnum.ESIGN,
                  permissions.esignRole
                )) && (
                <DropdownList
                  inputName={"esignRole"}
                  label={translateText(["eSignature"])}
                  itemList={getRoleItemList(
                    RoleModuleEnum.ESIGN,
                    permissions.esignRole
                  )}
                  value={permissions.esignRole}
                  componentStyle={classes.dropdownListComponentStyles}
                  checkSelected
                  onChange={(event) =>
                    handleRoleDropdown("esignRole", event.target.value as Role)
                  }
                  isDisabled={
                    isDropdownDisabled ||
                    isAssignedRoleRestricted(
                      RoleModuleEnum.ESIGN,
                      permissions.esignRole
                    )
                  }
                />
              )}

            {(!isRoleMissing(RoleModuleEnum.PM, RoleNameEnum.ADMIN) ||
              isAssignedRoleRestricted(
                RoleModuleEnum.PM,
                permissions.pmRole
              )) && (
              <DropdownList
                inputName={"pmRole"}
                label={translateText(["projectManagement"])}
                itemList={getRoleItemList(
                  RoleModuleEnum.PM,
                  permissions.pmRole
                )}
                value={permissions.pmRole}
                componentStyle={classes.dropdownListComponentStyles}
                checkSelected
                onChange={(event) =>
                  handleRoleDropdown("pmRole", event.target.value as Role)
                }
                isDisabled={
                  isDropdownDisabled ||
                  isAssignedRoleRestricted(
                    RoleModuleEnum.PM,
                    permissions.pmRole
                  )
                }
              />
            )}

            {isInvoiceModuleEnabled &&
              (!isRoleMissing(RoleModuleEnum.INVOICE, RoleNameEnum.ADMIN) ||
                isAssignedRoleRestricted(
                  RoleModuleEnum.INVOICE,
                  permissions.invoiceRole
                )) && (
                <DropdownList
                  inputName={"invoiceRole"}
                  label={translateText(["invoice"])}
                  itemList={getRoleItemList(
                    RoleModuleEnum.INVOICE,
                    permissions.invoiceRole
                  )}
                  placeholder={translateText(["selectRole"])}
                  value={
                    permissions.invoiceRole === Role.INVOICE_NONE
                      ? ""
                      : permissions.invoiceRole
                  }
                  componentStyle={classes.dropdownListComponentStyles}
                  checkSelected
                  onChange={(event) =>
                    handleRoleDropdown(
                      "invoiceRole",
                      event.target.value as Role
                    )
                  }
                  isDisabled={
                    isDropdownDisabled ||
                    isAssignedRoleRestricted(
                      RoleModuleEnum.INVOICE,
                      permissions.invoiceRole
                    )
                  }
                />
              )}

            {(!isRoleMissing(RoleModuleEnum.CRM, RoleNameEnum.ADMIN) ||
              !isRoleMissing(RoleModuleEnum.CRM, RoleNameEnum.SALES_MANAGER) ||
              !isRoleMissing(
                RoleModuleEnum.CRM,
                RoleNameEnum.SALES_REPRESENTATIVE
              ) ||
              isAssignedRoleRestricted(
                RoleModuleEnum.CRM,
                permissions.crmRole
              )) && (
              <DropdownList
                inputName={"crmRole"}
                label={translateText(["crm"])}
                itemList={getRoleItemList(
                  RoleModuleEnum.CRM,
                  permissions.crmRole
                )}
                value={permissions.crmRole}
                componentStyle={classes.dropdownListComponentStyles}
                checkSelected
                onChange={(event) =>
                  handleRoleDropdown("crmRole", event.target.value as Role)
                }
                isDisabled={
                  isDropdownDisabled ||
                  isAssignedRoleRestricted(
                    RoleModuleEnum.CRM,
                    permissions.crmRole
                  )
                }
              />
            )}
          </Stack>

          {shouldShowSystemCredentials && <SystemCredentials />}

          {!isInputsDisabled &&
            (isAddFlow ? (
              <AddSectionButtonWrapper onNextClick={onSave} />
            ) : (
              <EditSectionButtonWrapper
                onCancelClick={handleCancel}
                onSaveClick={onSave}
              />
            ))}

          <Modal
            isModalOpen={openModal}
            title={translateText(["alert"])}
            onCloseModal={() => {
              setOpenModal(false);
              setModalDescription("");
            }}
          >
            <Stack sx={classes.modalContainer}>
              <Typography>{modalDescription}</Typography>
              <ButtonV2
                variant={"primary"}
                onClick={() => {
                  setOpenModal(false);
                }}
              >
                {commonText(["okay"])}
              </ButtonV2>
            </Stack>
          </Modal>
        </>
      </PeopleFormSectionWrapper>
    </Box>
  );
};

export default SystemPermissionFormSection;
