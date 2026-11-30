export enum PasswordRule {
  MIN_LENGTH = "minLength",
  LOWER_CASE = "lowerCase",
  UPPER_CASE = "upperCase",
  NUMERIC = "numeric",
  SPECIAL = "special"
}

export enum PasswordStrength {
  NONE = "none",
  WEAK = "weak",
  FAIR = "fair",
  STRONG = "strong"
}

export enum AuthProvider {
  GOOGLE = "google",
  MICROSOFT = "microsoft"
}

export enum DomainAvailability {
  IDLE = "idle",
  CHECKING = "checking",
  AVAILABLE = "available",
  TAKEN = "taken",
  INVALID = "invalid"
}

export enum AuthFooterVariant {
  LINKS = "links",
  AGREEMENT = "agreement"
}

export enum SignInErrorType {
  WRONG_CREDENTIALS = "wrongCredentials",
  TOO_MANY_ATTEMPTS = "tooManyAttempts",
  PROVIDER_ACCOUNT_NOT_FOUND = "providerAccountNotFound"
}

export enum CodeErrorType {
  WRONG = "wrong",
  EXPIRED = "expired"
}

export enum AuthIntent {
  SIGN_IN = "signin",
  SIGN_UP = "signup"
}
