import { useRouter } from "next/router";
import { RefObject, useEffect, useState } from "react";

import { useAuth } from "~community/auth/providers/AuthProvider";
import BoxStepper from "~community/common/components/molecules/BoxStepper/BoxStepper";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  AdminTypes,
  EmployeeTypes,
  ManagerTypes
} from "~community/common/types/AuthTypes";
import {
  replaceTabQueryParam,
  scrollToTop
} from "~community/common/utils/commonUtil";
import useCanViewLeavePolicies from "~community/leave/hooks/useCanViewLeavePolicies";
import useLeavePoliciesEnabled from "~community/leave/hooks/useLeavePoliciesEnabled";
import { useGetSupervisedByMe } from "~community/people/api/PeopleApi";
import useFormChangeDetector from "~community/people/hooks/useFormChangeDetector";
import { usePeopleStore } from "~community/people/store/store";
import { EditPeopleFormTypes } from "~community/people/types/PeopleEditTypes";

interface Props {
  employeeId: number;
  isIndividualView?: boolean;
  isAccountView?: boolean;
  formRef?: RefObject<HTMLDivElement>;
}

const DirectorySteppers = ({
  employeeId,
  isIndividualView,
  isAccountView,
  formRef
}: Props) => {
  const [isLeaveTabVisible, setIsLeaveTabVisible] = useState(false);
  const [isTimeTabVisible, setIsTimeTabVisible] = useState(false);
  const translateText = useTranslator("peopleModule");

  const { user } = useAuth();

  const router = useRouter();

  const { isSuperAdmin, isPeopleAdmin, isPeopleManager, userId } =
    useSessionData();

  const { setNextStep, currentStep } = usePeopleStore((state) => state);

  const { hasChanged } = useFormChangeDetector();

  const [prevStep, setPrevStep] = useState<EditPeopleFormTypes | null>(null);

  const { data: supervisedData, isLoading: supervisorDataLoading } =
    useGetSupervisedByMe(Number(employeeId));

  const isLeaveAdmin = user?.roles?.includes(AdminTypes.LEAVE_ADMIN);

  const { isLeavePoliciesEnabled } = useLeavePoliciesEnabled();

  const canViewLeavePolicies = useCanViewLeavePolicies();

  const canAssignLeavePolicies = isLeavePoliciesEnabled && canViewLeavePolicies;

  const isAttendanceAdmin = user?.roles?.includes(AdminTypes.ATTENDANCE_ADMIN);

  const isLeaveManager = user?.roles?.includes(
    ManagerTypes.LEAVE_MANAGER || AdminTypes.LEAVE_ADMIN
  );

  const isAttendanceManager = user?.roles?.includes(
    ManagerTypes.ATTENDANCE_MANAGER || AdminTypes.ATTENDANCE_ADMIN
  );

  const isSupervisor =
    supervisedData?.isPrimaryManager ||
    supervisedData?.isSecondaryManager ||
    supervisedData?.isTeamSupervisor;

  const isEditView = !isIndividualView && !isAccountView;
  const isSelfView = employeeId === userId;

  const isOwnProfile = userId === employeeId;

  useEffect(() => {
    if (supervisedData && !supervisorDataLoading) {
      if (isLeaveAdmin || canAssignLeavePolicies) {
        setIsLeaveTabVisible(true);
      } else if (supervisedData && isLeaveManager) {
        const isManager =
          supervisedData.isPrimaryManager ||
          supervisedData.isSecondaryManager ||
          supervisedData.isTeamSupervisor;
        setIsLeaveTabVisible(isManager);
      }

      if (isAttendanceAdmin) {
        setIsTimeTabVisible(true);
      } else if (supervisedData && isAttendanceManager) {
        const isManager =
          supervisedData.isPrimaryManager ||
          supervisedData.isSecondaryManager ||
          supervisedData.isTeamSupervisor;
        setIsTimeTabVisible(isManager);
      }
    }
  }, [supervisorDataLoading, supervisedData, canAssignLeavePolicies]);

  const steps = [
    translateText(["editAllInfo", "personal"]),
    ...(isIndividualView ? [] : [translateText(["editAllInfo", "emergency"])]),
    translateText(["editAllInfo", "employment"]),
    ...(isEditView
      ? [translateText(["editAllInfo", "systemPermissions"])]
      : []),
    ...(isEditView &&
    (isSuperAdmin || isPeopleAdmin || (isPeopleManager && isSupervisor))
      ? [translateText(["editAllInfo", "timeline"])]
      : []),
    ...(isLeaveTabVisible &&
    !isAccountView &&
    (!isSelfView || isLeaveAdmin) &&
    user?.roles?.includes(EmployeeTypes.LEAVE_EMPLOYEE)
      ? [translateText(["editAllInfo", "leave"])]
      : []),
    ...(isTimeTabVisible &&
    !isAccountView &&
    (!isSelfView || isAttendanceAdmin) &&
    user?.roles?.includes(EmployeeTypes.ATTENDANCE_EMPLOYEE)
      ? [translateText(["editAllInfo", "timesheet"])]
      : []),
    ...(isAccountView || (isEditView && (isPeopleAdmin || isOwnProfile))
      ? [translateText(["editAllInfo", "documents"])]
      : [])
  ];

  const handleStepClick = (step: EditPeopleFormTypes) => {
    if (step === currentStep) {
      return;
    }

    setNextStep(step);

    if (!hasChanged) {
      replaceTabQueryParam(router.asPath, step.toLowerCase());
    }
  };

  useEffect(() => {
    if (prevStep !== null && prevStep !== currentStep && formRef?.current) {
      scrollToTop(0, "auto");

      const focusableElement = formRef.current.querySelector(
        'button, input, [tabindex]:not([tabindex="-1"])'
      ) as HTMLElement | null;
      focusableElement?.focus({ preventScroll: true });
    }
    setPrevStep(currentStep);
  }, [currentStep, formRef, prevStep]);

  return (
    <BoxStepper
      activeStep={currentStep}
      steps={steps}
      onStepClick={(step) => handleStepClick(step as EditPeopleFormTypes)}
      useStringIdentifier
      stepperStyles={{
        marginBottom: "1.75rem"
      }}
      isFullWidth={isEditView}
    />
  );
};

export default DirectorySteppers;
