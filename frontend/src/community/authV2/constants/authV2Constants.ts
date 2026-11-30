export const AUTH_V2_BASE_PATH = "/v2";

export const AUTH_V2_ROUTES = {
  SIGN_IN: `${AUTH_V2_BASE_PATH}/signin`,
  SIGN_UP: `${AUTH_V2_BASE_PATH}/signup`,
  SIGN_UP_ACCOUNT: `${AUTH_V2_BASE_PATH}/signup/account`,
  SIGN_UP_VERIFY: `${AUTH_V2_BASE_PATH}/signup/verify`,
  SIGN_UP_ORGANIZATION: `${AUTH_V2_BASE_PATH}/signup/organization`,
  PROVIDER_CALLBACK: `${AUTH_V2_BASE_PATH}/auth/callback`
} as const;

export const PROVIDER_ERROR_QUERY_PARAM = "providerError";

export const NAME_MAX_LENGTH = 50;
export const ORGANIZATION_NAME_MAX_LENGTH = 100;
export const DOMAIN_MAX_LENGTH = 63;
export const DOMAIN_PATTERN = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
export const DOMAIN_SUFFIX = ".skapp.com";
export const DOMAIN_CHECK_DEBOUNCE_MS = 400;
export const MAX_DOMAIN_SUGGESTIONS = 2;

export const VERIFICATION_CODE_LENGTH = 6;
export const VERIFICATION_CODE_PATTERN = /^[A-Za-z0-9]$/;
export const RESEND_COOLDOWN_SECONDS = 30;

export const DEFAULT_COUNTRY_UNICODE = "🇱🇰";

export const TERMS_AND_CONDITIONS_URL = "https://skapp.com/terms-of-service";
export const PRIVACY_POLICY_URL = "https://skapp.com/privacy-policy";

export const REFERRAL_OPTION_KEYS = [
  "search",
  "socialMedia",
  "friend",
  "event",
  "blog",
  "advertisement",
  "other"
] as const;

export const SIGN_UP_SESSION_STORAGE_KEY = "skapp-auth-v2-signup";
