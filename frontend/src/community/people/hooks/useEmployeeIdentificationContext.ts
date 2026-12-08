import useSessionData from "~community/common/hooks/useSessionData";
import {
  useCheckPayrollIdExists,
  useCheckTinExists
} from "~community/people/api/PeopleApi";
import { EmployeeIdentificationContextType } from "~community/people/types/EmployeeTypes";

const useEmployeeIdentificationContext = (
  payrollId: string | undefined,
  tin: string | undefined,
  employeeId: string | undefined
): EmployeeIdentificationContextType => {
  const { isPeopleAdmin } = useSessionData();

  const { data: payrollIdValidation } = useCheckPayrollIdExists(
    payrollId,
    employeeId
  );

  const { data: tinValidation } = useCheckTinExists(tin, employeeId);

  return {
    isPayrollIdExists: !(
      isPeopleAdmin && payrollIdValidation?.isPayrollIdExists
    ),
    isTinExists: !(isPeopleAdmin && tinValidation?.isTinExists)
  };
};

export default useEmployeeIdentificationContext;
