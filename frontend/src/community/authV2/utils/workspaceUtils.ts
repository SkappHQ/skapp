import {
  TENANT_QUERY_PARAM,
  TENANT_SELECTION_SUBDOMAINS
} from "~enterprise/common/constants/stringConstants";
import {
  getTenantHostUrl,
  normalizeTenantId,
  readTenantIdFromQuery
} from "~enterprise/common/utils/tenantUtil";

import { AUTH_V2_ROUTES } from "../constants/authV2Constants";

/**
 * The workspace this page belongs to: the host's subdomain on a tenant host
 * (rootcode.skapp.com), otherwise the tenantId query parameter. Bare hosts
 * such as localhost and the app/auth selection hosts have no workspace.
 */
export const getWorkspaceFromLocation = (
  queryValue: string | string[] | undefined
): string => {
  if (typeof window === "undefined") return "";

  const labels = window.location.hostname.split(".");
  const subdomain = labels.length > 1 ? labels[0] : "";

  if (subdomain && !TENANT_SELECTION_SUBDOMAINS.includes(subdomain)) {
    return normalizeTenantId(subdomain);
  }

  return readTenantIdFromQuery(queryValue);
};

/**
 * Where to sign in to a workspace. On a selection host (app.skapp.com) that is
 * the workspace's own host; anywhere else it is this host with ?tenantId=.
 */
export const getWorkspaceSignInUrl = (workspace: string): string => {
  const labels = window.location.hostname.split(".");
  const isSelectionHost =
    labels.length > 1 && TENANT_SELECTION_SUBDOMAINS.includes(labels[0]);

  if (isSelectionHost) {
    return getTenantHostUrl(workspace, AUTH_V2_ROUTES.SIGN_IN);
  }

  return `${AUTH_V2_ROUTES.SIGN_IN}?${TENANT_QUERY_PARAM}=${encodeURIComponent(workspace)}`;
};

/** Shown as "Sign in to <Organization name>": rootcode -> Rootcode. */
export const toOrganizationDisplayName = (workspace: string): string =>
  workspace
    .split("-")
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ");
