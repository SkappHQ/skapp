import { useRouter } from "next/router";
import { useEffect } from "react";

import { useAuth } from "~community/auth/providers/AuthProvider";
import ROUTES from "~community/common/constants/routes";

/** Sends a signed-in user who opens a sign-in or sign-up screen to their dashboard. */
const useRedirectIfSignedIn = (): boolean => {
  const router = useRouter();
  const { isAuthenticated, isLoading } = useAuth();

  useEffect(() => {
    if (!isLoading && isAuthenticated) {
      router.replace(ROUTES.DASHBOARD.BASE);
    }
  }, [isAuthenticated, isLoading]);

  return isLoading || isAuthenticated;
};

export default useRedirectIfSignedIn;
