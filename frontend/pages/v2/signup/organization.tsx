import {
  AuthLayout,
  AvailabilityState,
  AvailabilityStatus,
  ButtonV2,
  ContactNumberInput,
  Dropdown,
  InputField
} from "@rootcodelabs/skapp-ui";
import { FormikHelpers, useFormik } from "formik";
import { NextPage } from "next";
import Head from "next/head";
import { ChangeEvent, useState } from "react";
import { useShallow } from "zustand/react/shallow";

import { getCurrentTimeZone } from "~community/attendance/utils/TimeUtils";
import { signOut } from "~community/auth/utils/authUtils";
import {
  fetchDomainAvailability,
  useCreateOrganization
} from "~community/authV2/api/authV2Api";
import {
  DEFAULT_COUNTRY_UNICODE,
  DOMAIN_MAX_LENGTH,
  DOMAIN_SUFFIX,
  ORGANIZATION_NAME_MAX_LENGTH,
  REFERRAL_OPTION_KEYS
} from "~community/authV2/constants/authV2Constants";
import { DomainAvailability } from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useDomainAvailability from "~community/authV2/hooks/useDomainAvailability";
import useRequireSignUpSession from "~community/authV2/hooks/useRequireSignUpSession";
import { useSignUpDraftStore } from "~community/authV2/store/signUpDraftStore";
import { findCountryByUnicode } from "~community/authV2/utils/contactNumberUtils";
import {
  sanitizeDomainInput,
  toDomainSlug
} from "~community/authV2/utils/domainUtils";
import { organizationValidation } from "~community/authV2/utils/validations";
import ROUTES from "~community/common/constants/routes";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";
import { useCommonStore } from "~community/common/stores/commonStore";
import { ThemeTypes } from "~community/common/types/AvailableThemeColors";
import { formatPhoneNumber } from "~community/common/utils/commonUtil";
import { AuthRedirectionEnums } from "~enterprise/common/enums/Common";
import { getTenantHostUrl } from "~enterprise/common/utils/tenantUtil";

interface OrganizationValues {
  organizationName: string;
  companyDomain: string;
  countryUnicode: string;
  contactNo: string;
  referralSource: string;
}

/** /v2/signup/organization: the last sign-up step, for email and provider sign-up. */
const SetUpOrganizationPage: NextPage = () => {
  const isCheckingSession = useRequireSignUpSession();
  const { layoutProps } = useAuthLayout();
  const { setToastMessage } = useToast();
  const { mutateAsync: createOrganization } = useCreateOrganization();

  const clearDraft = useSignUpDraftStore((state) => state.clearDraft);
  const { accessToken, setAccessToken, clearAccessToken } = useCommonStore(
    useShallow((state) => ({
      accessToken: state.accessToken,
      setAccessToken: state.setAccessToken,
      clearAccessToken: state.clearAccessToken
    }))
  );

  const translateText = useAuthV2Translator("organization");
  const translateCommon = useAuthV2Translator("common");
  const translateValidation = useAuthV2Translator("validation");

  // Autofill from the organization name stops once the user types a domain
  // and resumes if they clear it.
  const [isDomainEdited, setIsDomainEdited] = useState(false);

  const showFailureToast = () =>
    setToastMessage({
      open: true,
      toastType: ToastType.WARN,
      title: translateCommon(["toastTitle"]),
      description: translateCommon(["failedToCreateOrganization"]),
      isIcon: true
    });

  const initialValues: OrganizationValues = {
    organizationName: "",
    companyDomain: "",
    countryUnicode: DEFAULT_COUNTRY_UNICODE,
    contactNo: "",
    referralSource: ""
  };

  const onSubmit = async (
    values: OrganizationValues,
    { setFieldError, setFieldTouched }: FormikHelpers<OrganizationValues>
  ) => {
    const country = findCountryByUnicode(values.countryUnicode);

    try {
      // The server re-checks the domain before anything is created.
      const availability = await fetchDomainAvailability(values.companyDomain);

      if (!availability.isAvailable) {
        await setFieldTouched("companyDomain", true, false);
        setFieldError("companyDomain", translateText(["taken"]));
        return;
      }

      const organization = await createOrganization({
        organizationName: values.organizationName.trim(),
        companyDomain: values.companyDomain,
        countryCode: country?.code ?? "",
        country: country?.name ?? "",
        contactNo: formatPhoneNumber(country?.code ?? "", values.contactNo),
        organizationWebsite: "",
        organizationLogo: "",
        organizationTimeZone: getCurrentTimeZone(),
        themeColor: ThemeTypes.BLUE_THEME,
        appUrl: window.location.origin,
        ...(values.referralSource && { referralSource: values.referralSource })
      });

      clearDraft();
      await signOut({ accessToken, setAccessToken, clearAccessToken }, false);

      // Signs in on the new workspace's own host with a one-time code.
      window.location.href = getTenantHostUrl(
        organization.tenantId,
        `${ROUTES.AUTH.REDIRECT}?method=${AuthRedirectionEnums.SIGNIN_AFTER_ORG_SETUP}&isFirstTime=true&code=${organization.uuid}`
      );
    } catch {
      showFailureToast();
    }
  };

  const formik = useFormik({
    initialValues,
    validationSchema: organizationValidation(translateValidation),
    validateOnBlur: true,
    validateOnChange: false,
    onSubmit
  });

  const {
    values,
    errors,
    touched,
    isSubmitting,
    handleBlur,
    setFieldValue,
    setFieldError
  } = formik;

  const { status: domainStatus, suggestions } = useDomainAvailability(
    values.companyDomain
  );

  const handleOrganizationNameChange = (
    event: ChangeEvent<HTMLInputElement>
  ) => {
    const { value } = event.target;

    setFieldError("organizationName", undefined);
    setFieldValue("organizationName", value, false);

    if (!isDomainEdited) {
      setFieldError("companyDomain", undefined);
      setFieldValue("companyDomain", toDomainSlug(value), false);
    }
  };

  const handleDomainChange = (event: ChangeEvent<HTMLInputElement>) => {
    const domain = sanitizeDomainInput(event.target.value);

    setIsDomainEdited(domain.length > 0);
    setFieldError("companyDomain", undefined);
    setFieldValue("companyDomain", domain, false);
  };

  const handleSelectSuggestion = (domain: string) => {
    setIsDomainEdited(true);
    setFieldError("companyDomain", undefined);
    setFieldValue("companyDomain", domain, false);
  };

  const getFieldError = (field: keyof OrganizationValues) =>
    touched[field] ? errors[field] : undefined;

  const domainValidationError = getFieldError("companyDomain");
  const contactError = getFieldError("contactNo");

  const isSubmitDisabled =
    isSubmitting ||
    domainStatus === DomainAvailability.TAKEN ||
    domainStatus === DomainAvailability.CHECKING;

  const referralOptions = REFERRAL_OPTION_KEYS.map((key) => ({
    id: key,
    value: key,
    label: translateText(["referralOptions", key])
  }));

  const getDomainStatus = (): {
    state: AvailabilityState;
    message?: string;
  } => {
    if (domainValidationError) {
      return { state: "error", message: domainValidationError };
    }

    switch (domainStatus) {
      case DomainAvailability.CHECKING:
        return { state: "checking", message: translateText(["checking"]) };
      case DomainAvailability.AVAILABLE:
        return {
          state: "available",
          message: translateText(["available"], {
            domain: values.companyDomain
          })
        };
      case DomainAvailability.TAKEN:
        return { state: "unavailable", message: translateText(["taken"]) };
      default:
        return { state: "idle" };
    }
  };

  const domainAvailability = getDomainStatus();

  return (
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"])}
        isLoading={isCheckingSession}
        onSubmit={isSubmitDisabled ? undefined : formik.submitForm}
      >
        <InputField
          id="organization-name"
          name="organizationName"
          label={translateText(["nameLabel"])}
          placeholder={translateText(["namePlaceholder"])}
          value={values.organizationName}
          maxLength={ORGANIZATION_NAME_MAX_LENGTH}
          required
          fullWidth
          autoFocus
          autoComplete="organization"
          state={getFieldError("organizationName") ? "error" : "default"}
          errorMessage={getFieldError("organizationName")}
          onChange={handleOrganizationNameChange}
          onBlur={handleBlur}
        />
        <div className="flex w-full flex-col gap-1">
          <InputField
            id="company-domain"
            name="companyDomain"
            label={translateText(["domainLabel"])}
            placeholder={translateText(["domainPlaceholder"])}
            value={values.companyDomain}
            suffix={DOMAIN_SUFFIX}
            maxLength={DOMAIN_MAX_LENGTH}
            required
            fullWidth
            autoComplete="off"
            autoCapitalize="none"
            spellCheck={false}
            tooltipContent={translateText(["domainTooltip"])}
            ariaLabelTooltipButton={translateText(["domainInfoLabel"])}
            aria-describedby="company-domain-status"
            state={
              domainAvailability.state === "error" ||
              domainAvailability.state === "unavailable"
                ? "error"
                : "default"
            }
            onChange={handleDomainChange}
            onBlur={handleBlur}
          />
          <AvailabilityStatus
            id="company-domain-status"
            state={domainAvailability.state}
            message={domainAvailability.message}
            suggestions={suggestions}
            onSelectSuggestion={handleSelectSuggestion}
            reservedHeightClassName="h-12"
          />
        </div>
        <div onBlur={() => formik.setFieldTouched("contactNo", true, true)}>
          <ContactNumberInput
            id="contact-number"
            label={translateText(["contactLabel"])}
            required
            unicode={values.countryUnicode}
            phoneNumber={values.contactNo}
            placeholder={{
              input: translateText(["contactPlaceholder"]),
              search: translateText(["countrySearchPlaceholder"])
            }}
            noResultsText={translateText(["noCountries"])}
            state={contactError ? "error" : "default"}
            message={contactError}
            onUnicodeChange={(unicode) =>
              setFieldValue("countryUnicode", unicode, !!touched.contactNo)
            }
            onPhoneNumberChange={(phoneNumber) => {
              setFieldError("contactNo", undefined);
              setFieldValue("contactNo", phoneNumber, false);
            }}
          />
        </div>
        <Dropdown
          id="referral-source"
          label={translateText(["referralLabel"])}
          placeholder={translateText(["referralPlaceholder"])}
          options={referralOptions}
          width="100%"
          value={values.referralSource || undefined}
          onChange={(value) => setFieldValue("referralSource", value, false)}
        />
        <div className="w-full pt-1">
          <ButtonV2
            type="submit"
            variant="primary"
            size="lg"
            isFullWidth
            isLoading={isSubmitting}
            disabled={isSubmitDisabled}
          >
            {translateText(["submit"])}
          </ButtonV2>
        </div>
      </AuthLayout>
    </>
  );
};

export default SetUpOrganizationPage;
