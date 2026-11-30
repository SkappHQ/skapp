export interface DomainAvailabilityResult {
  domain: string;
  isAvailable: boolean;
}

export interface CreateOrganizationPayload {
  organizationName: string;
  companyDomain: string;
  contactNo: string;
  countryCode: string;
  country: string;
  organizationWebsite: string;
  organizationLogo: string;
  organizationTimeZone: string;
  themeColor: string;
  appUrl: string;
  referralSource?: string;
}

export interface CreatedOrganization {
  tenantId: string;
  uuid: string;
}

export interface SignUpDraft {
  firstName: string;
  lastName: string;
  email: string;
}
