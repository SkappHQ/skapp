import { useState } from "react";

import { TENANT_QUERY_PARAM } from "~enterprise/common/constants/stringConstants";
import { AuthRedirectionEnums } from "~enterprise/common/enums/Common";

import { useProviderAuthUrl } from "../api/authV2Api";
import { AUTH_V2_ROUTES } from "../constants/authV2Constants";
import { AuthIntent, AuthProvider } from "../enums/authV2Enums";

const getRedirectMethod = (
  provider: AuthProvider,
  intent: AuthIntent
): AuthRedirectionEnums => {
  switch (provider) {
    case AuthProvider.GOOGLE:
      return intent === AuthIntent.SIGN_IN
        ? AuthRedirectionEnums.GOOGLE_SIGNIN
        : AuthRedirectionEnums.GOOGLE_SIGNUP;
    case AuthProvider.MICROSOFT:
    default:
      return intent === AuthIntent.SIGN_IN
        ? AuthRedirectionEnums.MICROSOFT_SIGNIN
        : AuthRedirectionEnums.MICROSOFT_SIGNUP;
  }
};

const buildCallbackUrl = (
  provider: AuthProvider,
  intent: AuthIntent,
  workspace?: string
): string => {
  const params = new URLSearchParams({
    method: getRedirectMethod(provider, intent)
  });

  if (workspace) params.set(TENANT_QUERY_PARAM, workspace);

  return `${window.location.origin}${AUTH_V2_ROUTES.PROVIDER_CALLBACK}?${params.toString()}`;
};

/**
 * Sends the browser straight to Google or Microsoft. The button keeps its
 * loading state until the page unloads.
 */
const useProviderRedirect = (intent: AuthIntent, workspace?: string) => {
  const { mutate, isPending, variables } = useProviderAuthUrl();

  const [redirectingProvider, setRedirectingProvider] =
    useState<AuthProvider>();

  const redirectToProvider = (provider: AuthProvider, onError: () => void) => {
    mutate(
      {
        provider,
        redirectUrl: buildCallbackUrl(provider, intent, workspace)
      },
      {
        onSuccess: (authUrl) => {
          setRedirectingProvider(provider);
          window.location.href = authUrl;
        },
        onError
      }
    );
  };

  return {
    redirectToProvider,
    loadingProvider: isPending ? variables?.provider : redirectingProvider
  };
};

export default useProviderRedirect;
