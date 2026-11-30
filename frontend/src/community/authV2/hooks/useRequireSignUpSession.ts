import { useRouter } from "next/router";
import { useEffect } from "react";

import { useAuth } from "~community/auth/providers/AuthProvider";

import { AUTH_V2_ROUTES } from "../constants/authV2Constants";

/**
 * "Verify your email" and "Set up your organization" need the account the
 * earlier step created. Without one, the user starts sign-up again.
 */
const useRequireSignUpSession = (): boolean => {
  const router = useRouter();
  const { isAuthenticated, isLoading } = useAuth();

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.replace(AUTH_V2_ROUTES.SIGN_UP);
    }
  }, [isAuthenticated, isLoading]);

  return isLoading || !isAuthenticated;
};

export default useRequireSignUpSession;
