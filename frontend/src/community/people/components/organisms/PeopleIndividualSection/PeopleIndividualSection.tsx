import { Box } from "@mui/material";
import { RefObject } from "react";

import IndividualEmployeeTimeReportSection from "~community/attendance/components/molecules/IndividualEmployeeTimeReportBody/IndividualEmployeeTimeReportBody";
import useSessionData from "~community/common/hooks/useSessionData";
import IndividualEmployeeLeaveReportSection from "~community/leave/components/molecules/IndividualEmployeeLeaveReportSection/IndividualEmployeeLeaveReportSection";
import { usePeopleStore } from "~community/people/store/store";
import { EditPeopleFormTypes } from "~community/people/types/PeopleEditTypes";

import PrimaryContactDetailsSection from "../EmergencyDetailsSection/SubSections/PrimaryContactDetailsSection";
import SecondaryContactDetailsSection from "../EmergencyDetailsSection/SubSections/SecondaryContactDetailsSection";
import EmploymentDetailsSection from "../EmploymentFormSection/SubSections/EmploymentDetailsSection";
import GeneralDetailsSection from "../PersonDetailsSection/SubSections/GeneralDetailsSections";

interface Props {
  employeeId: number;
  formRef?: RefObject<HTMLDivElement>;
  isLoading?: boolean;
}

const PeopleIndividualSection = ({ employeeId, formRef, isLoading }: Props) => {
  const { currentStep, employee } = usePeopleStore((state) => state);

  const {
    isSuperAdmin,
    isPeopleAdmin,
    isPeopleManager,
    isLeaveManager,
    isLeaveAdmin,
    isAttendanceManager,
    isAttendanceAdmin
  } = useSessionData();

  const isManager =
    isLeaveManager || isLeaveAdmin || isAttendanceManager || isAttendanceAdmin;

  const shouldHideSupervisors =
    !isSuperAdmin && !isPeopleAdmin && !isPeopleManager;

  const getSections = () => {
    switch (currentStep) {
      case EditPeopleFormTypes.personal:
        return (
          <>
            <GeneralDetailsSection
              isReadOnly={true}
              isLoading={isLoading}
              isCountryShown={true}
            />
            {isManager && (
              <>
                <PrimaryContactDetailsSection isReadOnly={true} />
                <SecondaryContactDetailsSection isReadOnly={true} />
              </>
            )}
          </>
        );
      case EditPeopleFormTypes.employment:
        return (
          <EmploymentDetailsSection
            isReadOnly={true}
            shouldHideSupervisors={shouldHideSupervisors}
          />
        );
      case EditPeopleFormTypes.timesheet:
        return (
          <IndividualEmployeeTimeReportSection
            selectedUser={Number(employeeId)}
            employeeFirstName={employee?.personal?.general?.firstName}
            employeeLastName={employee?.personal?.general?.lastName}
          />
        );
      case EditPeopleFormTypes.leave:
        return (
          <IndividualEmployeeLeaveReportSection
            selectedUser={Number(employeeId)}
            employeeLastName={employee?.personal?.general?.lastName}
            employeeFirstName={employee?.personal?.general?.firstName}
          />
        );
      default:
        return;
    }
  };

  return <Box ref={formRef}>{getSections()}</Box>;
};

export default PeopleIndividualSection;
