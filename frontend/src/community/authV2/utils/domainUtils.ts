import {
  DOMAIN_MAX_LENGTH,
  DOMAIN_PATTERN
} from "~community/authV2/constants/authV2Constants";

/**
 * Turns an organization name into a company domain slug.
 * "Acme & Sons (Pvt) Ltd." -> "acme-sons-pvt-ltd"
 */
export const toDomainSlug = (organizationName: string): string =>
  organizationName
    .toLowerCase()
    .replace(/[\s_]+/g, "-")
    .replace(/[^a-z0-9-]/g, "")
    .replace(/-+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, DOMAIN_MAX_LENGTH)
    .replace(/-+$/g, "");

/**
 * Keeps what the user types in the domain field within the allowed
 * character set without reformatting it while they type.
 */
export const sanitizeDomainInput = (value: string): string =>
  value
    .toLowerCase()
    .replace(/[^a-z0-9-]/g, "")
    .slice(0, DOMAIN_MAX_LENGTH);

export const isValidDomain = (domain: string): boolean =>
  domain.length > 0 &&
  domain.length <= DOMAIN_MAX_LENGTH &&
  DOMAIN_PATTERN.test(domain);
