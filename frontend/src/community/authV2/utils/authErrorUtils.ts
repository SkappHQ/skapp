import { CodeErrorType } from "../enums/authV2Enums";

/*
 * The backend reports failures as message keys. These patterns map them to
 * the cases the screens treat differently; anything unmatched falls back to
 * the screen's generic handling.
 */
const TOO_MANY_ATTEMPTS_PATTERN = /TOO_MANY|ATTEMPT|RATE_LIMIT|LOCKED/i;
const ACCOUNT_NOT_FOUND_PATTERN =
  /USER_NOT_FOUND|ACCOUNT_NOT_FOUND|NOT_REGISTERED|EMPLOYEE_NOT_FOUND/i;
const EMAIL_TAKEN_PATTERN = /ALREADY_EXIST|EMAIL_EXIST|USER_EXIST|DUPLICATE/i;
const RECAPTCHA_PATTERN = /RECAPTCHA/i;
// "INVALID_OR_EXPIRED" does not say which one, so it counts as a wrong code.
const EXPIRED_PATTERN = /^(?!.*OR_EXPIRED).*EXPIRED/i;

const HTTP_TOO_MANY_REQUESTS = 429;

export const isTooManyAttempts = (messageKey = "", status?: number): boolean =>
  status === HTTP_TOO_MANY_REQUESTS ||
  TOO_MANY_ATTEMPTS_PATTERN.test(messageKey);

export const isAccountNotFound = (messageKey = ""): boolean =>
  ACCOUNT_NOT_FOUND_PATTERN.test(messageKey);

export const isEmailTaken = (messageKey = ""): boolean =>
  EMAIL_TAKEN_PATTERN.test(messageKey);

export const isRecaptchaRejected = (messageKey = ""): boolean =>
  RECAPTCHA_PATTERN.test(messageKey);

export const getCodeErrorType = (messageKey = ""): CodeErrorType =>
  EXPIRED_PATTERN.test(messageKey)
    ? CodeErrorType.EXPIRED
    : CodeErrorType.WRONG;
