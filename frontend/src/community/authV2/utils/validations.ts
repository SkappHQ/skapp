import * as Yup from "yup";

import {
  NAME_MAX_LENGTH,
  ORGANIZATION_NAME_MAX_LENGTH
} from "~community/authV2/constants/authV2Constants";

import { isValidContactNumber } from "./contactNumberUtils";
import { isValidDomain } from "./domainUtils";
import { isPasswordValid } from "./passwordUtils";

type TranslateText = (
  suffixes: string[],
  interpolationValues?: Record<string, unknown>
) => string;

// Shared with the backend's email validation.
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

const emailRule = (translateText: TranslateText) =>
  Yup.string()
    .required(translateText(["required"]))
    .trim()
    .matches(EMAIL_PATTERN, translateText(["invalidEmail"]));

export const workspaceValidation = (translateText: TranslateText) =>
  Yup.object({
    workspace: Yup.string().required(translateText(["required"]))
  });

export const signInValidation = (translateText: TranslateText) =>
  Yup.object({
    email: emailRule(translateText),
    password: Yup.string().required(translateText(["required"]))
  });

export const createAccountValidation = (translateText: TranslateText) =>
  Yup.object({
    firstName: Yup.string()
      .required(translateText(["required"]))
      .trim()
      .max(
        NAME_MAX_LENGTH,
        translateText(["maxLength"], { max: NAME_MAX_LENGTH })
      ),
    lastName: Yup.string()
      .required(translateText(["required"]))
      .trim()
      .max(
        NAME_MAX_LENGTH,
        translateText(["maxLength"], { max: NAME_MAX_LENGTH })
      ),
    email: emailRule(translateText),
    password: Yup.string()
      .required(translateText(["required"]))
      .test("password-rules", "", (value) => isPasswordValid(value ?? "")),
    recaptchaToken: Yup.string().required()
  });

export const organizationValidation = (translateText: TranslateText) =>
  Yup.object({
    organizationName: Yup.string()
      .required(translateText(["required"]))
      .trim()
      .max(
        ORGANIZATION_NAME_MAX_LENGTH,
        translateText(["maxLength"], { max: ORGANIZATION_NAME_MAX_LENGTH })
      ),
    companyDomain: Yup.string()
      .required(translateText(["required"]))
      .test("domain-format", translateText(["invalidDomain"]), (value) =>
        isValidDomain(value ?? "")
      ),
    countryUnicode: Yup.string().required(translateText(["required"])),
    contactNo: Yup.string()
      .required(translateText(["required"]))
      .test(
        "contact-number",
        translateText(["invalidContactNumber"]),
        function validateContactNumber(value) {
          return isValidContactNumber(this.parent.countryUnicode, value ?? "");
        }
      ),
    referralSource: Yup.string()
  });
