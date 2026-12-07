import { useRouter } from "next/router";
import { useEffect } from "react";

import { PEOPLE_ERROR_EMPLOYEE_ACCESS_DENIED } from "~community/common/constants/errorMessageKeys";
import ROUTES from "~community/common/constants/routes";
import { ErrorResponse } from "~community/common/types/CommonTypes";

const useRedirectOnEmployeeAccessDenied = (
  error: ErrorResponse | null
): void => {
  const router = useRouter();

  const isAccessDenied =
    error?.response?.data?.results?.[0]?.messageKey ===
    PEOPLE_ERROR_EMPLOYEE_ACCESS_DENIED;

  useEffect(() => {
    if (isAccessDenied) {
      router.replace(ROUTES.AUTH.UNAUTHORIZED);
    }
  }, [router, isAccessDenied]);
};

export default useRedirectOnEmployeeAccessDenied;
