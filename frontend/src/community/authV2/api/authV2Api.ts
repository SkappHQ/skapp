import {
  QueryClient,
  UseMutationResult,
  useMutation,
  useQuery
} from "@tanstack/react-query";
import { AxiosError } from "axios";

import authAxios from "~community/auth/utils/authInterceptor";
import { ApiVersions } from "~community/common/constants/configs";
import authFetch from "~community/common/utils/axiosInterceptor";
import {
  authenticationEndpoints,
  enterpriseOrganizationCreateEndpoints
} from "~enterprise/common/api/utils/ApiEndpoints";
import { LoginMethodsEnums } from "~enterprise/common/enums/Common";

import { AuthProvider } from "../enums/authV2Enums";
import {
  CreateOrganizationPayload,
  CreatedOrganization,
  DomainAvailabilityResult
} from "../types/authV2Types";

const authV2QueryKeys = {
  domainAvailability: (domain: string) => ["authV2", "domain", domain] as const,
  loginMethod: (workspace: string) =>
    ["authV2", "loginMethod", workspace] as const
};

const firstResult = <T>(response: {
  data?: { results?: T[] };
}): T | undefined => response?.data?.results?.[0];

/** Returns the error's backend message key, or "" when there is none. */
export const getErrorMessageKey = (error: unknown): string => {
  const axiosError = error as AxiosError<{
    results?: { messageKey?: string }[];
  }>;

  return axiosError?.response?.data?.results?.[0]?.messageKey ?? "";
};

const fetchLoginMethod = async (
  workspace: string
): Promise<LoginMethodsEnums | undefined> => {
  const response = await authAxios.get(
    `${ApiVersions.V1}${authenticationEndpoints.CHECK_LOGIN_METHOD}`,
    {
      params: { tenantName: workspace },
      headers: { "X-Tenant-ID": workspace }
    }
  );

  return firstResult<LoginMethodsEnums>(response);
};

/**
 * Resolves a workspace to its single sign-in method. An empty result means
 * the workspace does not exist. The workspace step fills this cache so the
 * sign-in screen opens without a second request.
 */
export const fetchWorkspaceLoginMethod = (
  queryClient: QueryClient,
  workspace: string
): Promise<LoginMethodsEnums | undefined> =>
  queryClient.fetchQuery({
    queryKey: authV2QueryKeys.loginMethod(workspace),
    queryFn: () => fetchLoginMethod(workspace),
    staleTime: 60_000
  });

export const useWorkspaceLoginMethodQuery = (workspace: string) =>
  useQuery({
    queryKey: authV2QueryKeys.loginMethod(workspace),
    queryFn: () => fetchLoginMethod(workspace),
    enabled: !!workspace,
    staleTime: 60_000,
    retry: false
  });

const PROVIDER_AUTH_URL_ENDPOINTS: Record<AuthProvider, string> = {
  [AuthProvider.GOOGLE]: authenticationEndpoints.GENERATE_GOOGLE_AUTH_URL,
  [AuthProvider.MICROSOFT]: authenticationEndpoints.GENERATE_MICROSOFT_AUTH_URL
};

export const useProviderAuthUrl = (): UseMutationResult<
  string,
  unknown,
  { provider: AuthProvider; redirectUrl: string }
> =>
  useMutation({
    mutationFn: async ({ provider, redirectUrl }) => {
      const response = await authAxios.post(
        PROVIDER_AUTH_URL_ENDPOINTS[provider],
        { frontendRedirectUrl: redirectUrl }
      );
      const authUrl = firstResult<{ authUrl?: string }>(response)?.authUrl;

      if (!authUrl) throw new Error("Provider auth URL missing");

      return authUrl;
    }
  });

export const useSendVerificationCode = (): UseMutationResult<
  unknown,
  unknown,
  { firstName: string; lastName: string; email: string; password: string }
> =>
  useMutation({
    mutationFn: (account) =>
      authFetch.post(authenticationEndpoints.CREATE_OTP, account)
  });

export const useVerifyEmailCode = (): UseMutationResult<
  unknown,
  unknown,
  string
> =>
  useMutation({
    mutationFn: (code: string) =>
      authFetch.post(authenticationEndpoints.VERIFY_OTP, { otp: code })
  });

export const useResendVerificationCode = (): UseMutationResult<
  unknown,
  unknown,
  void
> =>
  useMutation({
    mutationFn: () => authFetch.post(authenticationEndpoints.RESEND_OTP)
  });

export const fetchDomainAvailability = async (
  domain: string
): Promise<DomainAvailabilityResult> => {
  const response = await authFetch.post(
    enterpriseOrganizationCreateEndpoints.CHECK_COMPANY_DOMAIN_ALREADY_EXISTS(
      domain
    )
  );
  const result = firstResult<{ isDomainAvailable?: boolean }>(response);

  return { domain, isAvailable: result?.isDomainAvailable !== false };
};

export const useDomainAvailabilityQuery = (domain: string, enabled: boolean) =>
  useQuery({
    queryKey: authV2QueryKeys.domainAvailability(domain),
    queryFn: () => fetchDomainAvailability(domain),
    enabled,
    staleTime: 30_000,
    retry: false
  });

export const prefetchDomainAvailability = (
  queryClient: QueryClient,
  domain: string
): Promise<DomainAvailabilityResult> =>
  queryClient.fetchQuery({
    queryKey: authV2QueryKeys.domainAvailability(domain),
    queryFn: () => fetchDomainAvailability(domain),
    staleTime: 30_000
  });

export const useCreateOrganization = (): UseMutationResult<
  CreatedOrganization,
  unknown,
  CreateOrganizationPayload
> =>
  useMutation({
    mutationFn: async (payload) => {
      const response = await authFetch.post(
        enterpriseOrganizationCreateEndpoints.CREATE_ENTERPRISE_ORGANIZATION,
        payload
      );
      const organization = firstResult<CreatedOrganization>(response);

      if (!organization?.tenantId) throw new Error("Organization missing");

      return organization;
    }
  });
