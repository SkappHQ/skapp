import { AuthLayout } from "@rootcodelabs/skapp-ui";
import { NextPage } from "next";
import { useRouter } from "next/router";
import { useEffect, useRef } from "react";

import { AuthMethods, SignInStatus } from "~community/auth/enums/auth";
import { useAuth } from "~community/auth/providers/AuthProvider";
import {
  AUTH_V2_ROUTES,
  PROVIDER_ERROR_QUERY_PARAM
} from "~community/authV2/constants/authV2Constants";
import { SignInErrorType } from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import { isAccountNotFound } from "~community/authV2/utils/authErrorUtils";
import ROUTES from "~community/common/constants/routes";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";
import { TENANT_QUERY_PARAM } from "~enterprise/common/constants/stringConstants";
import { AuthRedirectionEnums } from "~enterprise/common/enums/Common";
import { readQueryParam } from "~enterprise/common/utils/commonUtil";

const PROVIDER_BY_METHOD: Partial<
  Record<
    AuthRedirectionEnums,
    { method: AuthMethods; isSignUp: boolean; failureKey: string }
  >
> = {
  [AuthRedirectionEnums.GOOGLE_SIGNIN]: {
    method: AuthMethods.GOOGLE,
    isSignUp: false,
    failureKey: "failedToSignInWithGoogle"
  },
  [AuthRedirectionEnums.MICROSOFT_SIGNIN]: {
    method: AuthMethods.MICROSOFT,
    isSignUp: false,
    failureKey: "failedToSignInWithMicrosoft"
  },
  [AuthRedirectionEnums.GOOGLE_SIGNUP]: {
    method: AuthMethods.GOOGLE,
    isSignUp: true,
    failureKey: "failedToSignInWithGoogle"
  },
  [AuthRedirectionEnums.MICROSOFT_SIGNUP]: {
    method: AuthMethods.MICROSOFT,
    isSignUp: true,
    failureKey: "failedToSignInWithMicrosoft"
  }
};

/**
 * Google and Microsoft return here. Sign-in lands on the dashboard; sign-up
 * skips "Create your account" and "Verify your email" and opens
 * "Set up your organization". Cancelled or failed attempts go back to the
 * screen they started on with a warning toast.
 */
const ProviderCallbackPage: NextPage = () => {
  const router = useRouter();
  const { signIn, signUp } = useAuth();
  const { setToastMessage } = useToast();

  const { layoutProps } = useAuthLayout();

  const translateText = useAuthV2Translator("common");

  const hasHandled = useRef(false);

  useEffect(() => {
    if (!router.isReady || hasHandled.current) return;

    hasHandled.current = true;

    const code = readQueryParam(router.query.code);
    const workspace = readQueryParam(router.query[TENANT_QUERY_PARAM]);
    const provider =
      PROVIDER_BY_METHOD[
        readQueryParam(router.query.method) as AuthRedirectionEnums
      ];

    const signInPath = workspace
      ? `${AUTH_V2_ROUTES.SIGN_IN}?${TENANT_QUERY_PARAM}=${encodeURIComponent(workspace)}`
      : AUTH_V2_ROUTES.SIGN_IN;
    const originPath = provider?.isSignUp ? AUTH_V2_ROUTES.SIGN_UP : signInPath;

    const returnWithWarning = () => {
      setToastMessage({
        open: true,
        toastType: ToastType.WARN,
        title: translateText(["toastTitle"]),
        description: translateText([
          provider?.isSignUp
            ? "failedToCreateAccount"
            : (provider?.failureKey ?? "failedToSignIn")
        ]),
        isIcon: true
      });
      router.replace(originPath);
    };

    if (!provider || !code || router.query.error) {
      returnWithWarning();
      return;
    }

    const completeSignIn = async () => {
      const result = await signIn({ code, method: provider.method });

      if (result?.status === SignInStatus.SUCCESS) {
        router.replace(ROUTES.DASHBOARD.BASE);
        return;
      }

      if (isAccountNotFound(result?.error)) {
        const separator = signInPath.includes("?") ? "&" : "?";
        router.replace(
          `${signInPath}${separator}${PROVIDER_ERROR_QUERY_PARAM}=${SignInErrorType.PROVIDER_ACCOUNT_NOT_FOUND}`
        );
        return;
      }

      returnWithWarning();
    };

    const completeSignUp = async () => {
      const result = await signUp({ code, method: provider.method });

      if (result?.status === SignInStatus.SUCCESS) {
        router.replace(AUTH_V2_ROUTES.SIGN_UP_ORGANIZATION);
        return;
      }

      returnWithWarning();
    };

    if (provider.isSignUp) {
      completeSignUp();
    } else {
      completeSignIn();
    }
  }, [router.isReady]);

  return (
    <AuthLayout
      {...layoutProps}
      heading={translateText(["loading"])}
      isLoading
    />
  );
};

export default ProviderCallbackPage;
