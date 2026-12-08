import { useRouter } from "next/router";
import { useEffect, useRef } from "react";

import FullScreenLoader from "~community/common/components/molecules/FullScreenLoader/FullScreenLoader";
import { PEOPLE_ERROR_EMPLOYEE_ACCESS_DENIED } from "~community/common/constants/errorMessageKeys";
import ROUTES from "~community/common/constants/routes";
import { useGetEmployee } from "~community/people/api/PeopleApi";
import useDefaultTabNavigation from "~community/people/hooks/useDefaultTabNavigation";
import { usePeopleStore } from "~community/people/store/store";

import DirectorySteppers from "../../molecules/DirectorySteppers/DirectorySteppers";
import UserDetailsCentered from "../../molecules/UserDetailsCentered/UserDetailsCentered";
import PeopleIndividualSection from "../PeopleIndividualSection/PeopleIndividualSection";

interface Props {
  employeeId: number;
}

const IndividualSectionWrapper = ({ employeeId }: Props) => {
  const { data: employeeData, isLoading, error } = useGetEmployee(employeeId);
  const router = useRouter();

  const isAccessDenied =
    error?.response?.data?.results?.[0]?.messageKey ===
    PEOPLE_ERROR_EMPLOYEE_ACCESS_DENIED;

  useEffect(() => {
    if (isAccessDenied) {
      router.replace(ROUTES.AUTH.UNAUTHORIZED);
    }
  }, [router, isAccessDenied]);

  const { currentStep, nextStep, employee, setCurrentStep, setEmployee } =
    usePeopleStore((state) => state);

  const individualSectionsRef = useRef<HTMLDivElement>(null);

  useDefaultTabNavigation();

  useEffect(() => {
    if (employeeData) {
      setEmployee(employeeData?.data?.results[0]);
    }
  }, [employeeData, setEmployee]);

  useEffect(() => {
    if (currentStep !== nextStep) {
      setCurrentStep(nextStep);
    }
  }, [currentStep, nextStep, setCurrentStep]);

  if (isAccessDenied) return <FullScreenLoader />;

  return (
    <>
      {employee && (
        <UserDetailsCentered
          selectedUser={employee}
          styles={{
            marginBottom: "1rem",
            marginTop: "1.5rem"
          }}
          enableEdit={false}
        />
      )}
      <DirectorySteppers
        employeeId={Number(employeeId)}
        formRef={individualSectionsRef}
        isIndividualView
      />
      <PeopleIndividualSection
        employeeId={Number(employeeId)}
        formRef={individualSectionsRef}
        isLoading={isLoading}
      />
    </>
  );
};

export default IndividualSectionWrapper;
