import { COUNTRIES } from "@rootcodelabs/skapp-ui";

// E.164 allows at most 15 digits including the country code.
const E164_MAX_DIGITS = 15;
const NATIONAL_NUMBER_MIN_DIGITS = 6;
const CONTACT_NUMBER_CHARACTERS = /^[\d\s()-]+$/;

export const findCountryByUnicode = (unicode: string) =>
  COUNTRIES.find((country) => country.unicode === unicode);

/**
 * Checks the national number against the selected country's dialling code:
 * digits only (spaces, brackets and hyphens allowed), at least six digits,
 * and no longer than E.164 allows once the country code is added.
 */
export const isValidContactNumber = (
  countryUnicode: string,
  contactNo: string
): boolean => {
  const country = findCountryByUnicode(countryUnicode);
  const trimmed = contactNo.trim();

  if (!country || !CONTACT_NUMBER_CHARACTERS.test(trimmed)) return false;

  const nationalDigits = trimmed.replace(/\D/g, "").replace(/^0+/, "");
  const countryDigits = country.code.replace(/\D/g, "");

  return (
    nationalDigits.length >= NATIONAL_NUMBER_MIN_DIGITS &&
    nationalDigits.length + countryDigits.length <= E164_MAX_DIGITS
  );
};
