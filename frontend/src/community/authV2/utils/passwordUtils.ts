import {
  PasswordRule,
  PasswordStrength
} from "~community/authV2/enums/authV2Enums";

const PASSWORD_MIN_LENGTH = 8;

const RULE_CHECKS: Record<PasswordRule, (password: string) => boolean> = {
  [PasswordRule.MIN_LENGTH]: (password) =>
    password.length >= PASSWORD_MIN_LENGTH,
  [PasswordRule.LOWER_CASE]: (password) => /[a-z]/.test(password),
  [PasswordRule.UPPER_CASE]: (password) => /[A-Z]/.test(password),
  [PasswordRule.NUMERIC]: (password) => /\d/.test(password),
  [PasswordRule.SPECIAL]: (password) => /[^A-Za-z0-9\s]/.test(password)
};

export const PASSWORD_RULE_ORDER: PasswordRule[] = [
  PasswordRule.MIN_LENGTH,
  PasswordRule.LOWER_CASE,
  PasswordRule.UPPER_CASE,
  PasswordRule.NUMERIC,
  PasswordRule.SPECIAL
];

export const getPasswordRuleResults = (
  password: string
): Record<PasswordRule, boolean> =>
  PASSWORD_RULE_ORDER.reduce(
    (results, rule) => ({ ...results, [rule]: RULE_CHECKS[rule](password) }),
    {} as Record<PasswordRule, boolean>
  );

export const countMetPasswordRules = (password: string): number =>
  Object.values(getPasswordRuleResults(password)).filter(Boolean).length;

export const isPasswordValid = (password: string): boolean =>
  countMetPasswordRules(password) === PASSWORD_RULE_ORDER.length;

export const getPasswordStrength = (password: string): PasswordStrength => {
  if (!password) return PasswordStrength.NONE;

  const metRules = countMetPasswordRules(password);

  if (metRules <= 2) return PasswordStrength.WEAK;
  if (metRules <= 4) return PasswordStrength.FAIR;

  return PasswordStrength.STRONG;
};
