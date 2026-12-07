import { useRouter } from "next/router";
import { useEffect } from "react";

import ROUTES from "~community/common/constants/routes";
import { ErrorResponse } from "~community/common/types/CommonTypes";
import { isEmployeeAccessDeniedError } from "~community/people/utils/PeopleDirectoryUtils";

const useRedirectOnEmployeeAccessDenied = (
  error: ErrorResponse | null
): boolean => {
  const router = useRouter();

  const isAccessDenied = error !== null && isEmployeeAccessDeniedError(error);

  useEffect(() => {
    if (isAccessDenied) {
      router.replace(ROUTES.AUTH.UNAUTHORIZED);
    }
  }, [router, isAccessDenied]);

  return isAccessDenied;
};

export default useRedirectOnEmployeeAccessDenied;
