import {
  ActionPrompt,
  AuthLayout,
  ButtonV2,
  InputField,
  PasswordInputField,
  PasswordStrengthChecklist
} from "@rootcodelabs/skapp-ui";
import { FormikHelpers, useFormik } from "formik";
import { NextPage } from "next";
import Head from "next/head";
import { useRouter } from "next/router";
import { ChangeEvent, useRef } from "react";
import GoogleReCAPTCHA from "react-google-recaptcha";
import { Trans } from "react-i18next";
import { useShallow } from "zustand/react/shallow";

import { AuthMethods, SignInStatus } from "~community/auth/enums/auth";
import { useAuth } from "~community/auth/providers/AuthProvider";
import { clearCookies } from "~community/auth/utils/authUtils";
import { useSendVerificationCode } from "~community/authV2/api/authV2Api";
import {
  AUTH_V2_ROUTES,
  NAME_MAX_LENGTH
} from "~community/authV2/constants/authV2Constants";
import {
  AuthFooterVariant,
  PasswordRule
} from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useRedirectIfSignedIn from "~community/authV2/hooks/useRedirectIfSignedIn";
import { useSignUpDraftStore } from "~community/authV2/store/signUpDraftStore";
import {
  isEmailTaken,
  isRecaptchaRejected
} from "~community/authV2/utils/authErrorUtils";
import {
  PASSWORD_RULE_ORDER,
  getPasswordRuleResults,
  getPasswordStrength
} from "~community/authV2/utils/passwordUtils";
import { createAccountValidation } from "~community/authV2/utils/validations";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";
import { useCommonStore } from "~community/common/stores/commonStore";

interface AccountValues {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  recaptchaToken: string;
}

/** /v2/signup/account: "Create your account" for email sign-up. */
const CreateAccountPage: NextPage = () => {
  const router = useRouter();
  const isRedirecting = useRedirectIfSignedIn();
  const { layoutProps, navigateTo } = useAuthLayout(
    AuthFooterVariant.AGREEMENT
  );
  const { signUp } = useAuth();
  const { setToastMessage } = useToast();
  const { mutateAsync: sendVerificationCode } = useSendVerificationCode();

  const { firstName, lastName, email, setDraft } = useSignUpDraftStore(
    useShallow((state) => ({
      firstName: state.firstName,
      lastName: state.lastName,
      email: state.email,
      setDraft: state.setDraft
    }))
  );
  const { accessToken, setAccessToken, clearAccessToken } = useCommonStore(
    useShallow((state) => ({
      accessToken: state.accessToken,
      setAccessToken: state.setAccessToken,
      clearAccessToken: state.clearAccessToken
    }))
  );

  const translateText = useAuthV2Translator("signUpAccount");
  const translateCommon = useAuthV2Translator("common");
  const translateValidation = useAuthV2Translator("validation");

  const recaptchaRef = useRef<GoogleReCAPTCHA>(null);

  const showFailureToast = () =>
    setToastMessage({
      open: true,
      toastType: ToastType.WARN,
      title: translateCommon(["toastTitle"]),
      description: translateCommon(["failedToCreateAccount"]),
      isIcon: true
    });

  const initialValues: AccountValues = {
    firstName,
    lastName,
    email,
    password: "",
    recaptchaToken: ""
  };

  const onSubmit = async (
    values: AccountValues,
    {
      setFieldValue,
      setFieldError,
      setFieldTouched
    }: FormikHelpers<AccountValues>
  ) => {
    const account = {
      firstName: values.firstName.trim(),
      lastName: values.lastName.trim(),
      email: values.email.trim(),
      password: values.password
    };

    const resetSecrets = async () => {
      recaptchaRef.current?.reset();
      await setFieldValue("recaptchaToken", "", false);
      await setFieldValue("password", "", false);
      await setFieldTouched("password", false, false);
    };

    await clearCookies({ accessToken, setAccessToken, clearAccessToken });

    const result = await signUp({
      ...account,
      method: AuthMethods.CREDENTIAL,
      recaptchaToken: values.recaptchaToken
    });

    if (result?.status !== SignInStatus.SUCCESS) {
      await resetSecrets();

      if (isEmailTaken(result?.error)) {
        await setFieldTouched("email", true, false);
        setFieldError("email", translateText(["emailTaken"]));
      } else if (!isRecaptchaRejected(result?.error)) {
        showFailureToast();
      }
      return;
    }

    try {
      await sendVerificationCode(account);
      setDraft({
        firstName: account.firstName,
        lastName: account.lastName,
        email: account.email
      });
      await router.push(AUTH_V2_ROUTES.SIGN_UP_VERIFY);
    } catch {
      await resetSecrets();
      showFailureToast();
    }
  };

  const formik = useFormik({
    initialValues,
    enableReinitialize: true,
    validationSchema: createAccountValidation(translateValidation),
    validateOnBlur: true,
    validateOnChange: false,
    onSubmit
  });

  const { values, errors, touched, isSubmitting, handleBlur, setFieldValue } =
    formik;

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = event.target;

    formik.setFieldError(name, undefined);
    setFieldValue(name, value, false);
  };

  const getFieldError = (field: keyof AccountValues) =>
    touched[field] ? errors[field] : undefined;

  const emailError = getFieldError("email");
  const isEmailTakenError = emailError === translateText(["emailTaken"]);

  const isSubmitDisabled =
    isSubmitting ||
    !values.recaptchaToken ||
    !createAccountValidation(translateValidation).isValidSync(values);

  const passwordStrength = getPasswordStrength(values.password);
  const passwordRuleResults = getPasswordRuleResults(values.password);
  const passwordRules = PASSWORD_RULE_ORDER.map((rule) => ({
    id: rule,
    label: translateText(["rules", rule]),
    isMet: passwordRuleResults[rule],
    isFullWidth: rule === PasswordRule.SPECIAL
  }));

  return (
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"])}
        isLoading={isRedirecting}
        onSubmit={isSubmitDisabled ? undefined : formik.submitForm}
      >
        <div className="flex w-full flex-col gap-4 sm:flex-row">
          <InputField
            id="signup-first-name"
            name="firstName"
            label={translateText(["firstNameLabel"])}
            placeholder={translateText(["firstNamePlaceholder"])}
            value={values.firstName}
            maxLength={NAME_MAX_LENGTH}
            required
            fullWidth
            autoFocus
            autoComplete="given-name"
            state={getFieldError("firstName") ? "error" : "default"}
            errorMessage={getFieldError("firstName")}
            onChange={handleChange}
            onBlur={handleBlur}
          />
          <InputField
            id="signup-last-name"
            name="lastName"
            label={translateText(["lastNameLabel"])}
            placeholder={translateText(["lastNamePlaceholder"])}
            value={values.lastName}
            maxLength={NAME_MAX_LENGTH}
            required
            fullWidth
            autoComplete="family-name"
            state={getFieldError("lastName") ? "error" : "default"}
            errorMessage={getFieldError("lastName")}
            onChange={handleChange}
            onBlur={handleBlur}
          />
        </div>
        <div className="flex w-full flex-col gap-1">
          <InputField
            id="signup-email"
            name="email"
            type="email"
            label={translateText(["emailLabel"])}
            placeholder={translateText(["emailPlaceholder"])}
            value={values.email}
            required
            fullWidth
            autoComplete="email"
            state={emailError ? "error" : "default"}
            errorMessage={isEmailTakenError ? undefined : emailError}
            onChange={handleChange}
            onBlur={handleBlur}
          />
          {isEmailTakenError && (
            <p className="body3 text-semantic-red-accent" role="alert">
              <Trans
                i18nKey="authV2.signUpAccount.emailTaken"
                components={{
                  link: (
                    <a
                      href={AUTH_V2_ROUTES.SIGN_IN}
                      onClick={navigateTo(AUTH_V2_ROUTES.SIGN_IN)}
                      className="subtitle4 text-primary-text underline"
                    />
                  )
                }}
              />
            </p>
          )}
        </div>
        <div className="flex w-full flex-col gap-2.5">
          <PasswordInputField
            id="signup-password"
            name="password"
            label={translateText(["passwordLabel"])}
            placeholder={translateText(["passwordPlaceholder"])}
            value={values.password}
            required
            fullWidth
            autoComplete="new-password"
            showPasswordLabel={translateCommon(["showPassword"])}
            hidePasswordLabel={translateCommon(["hidePassword"])}
            onChange={handleChange}
            onBlur={handleBlur}
          />
          <PasswordStrengthChecklist
            strength={passwordStrength}
            strengthLabel={translateText(["strength", passwordStrength])}
            rules={passwordRules}
          />
        </div>
        <GoogleReCAPTCHA
          ref={recaptchaRef}
          sitekey={process.env.NEXT_PUBLIC_RECAPTCHA_SITE_KEY ?? ""}
          onChange={(token) =>
            setFieldValue("recaptchaToken", token ?? "", false)
          }
          onExpired={() => setFieldValue("recaptchaToken", "", false)}
        />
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
        <ActionPrompt
          prompt={translateCommon(["haveAccountPrompt"])}
          actionLabel={translateCommon(["signInLink"])}
          href={AUTH_V2_ROUTES.SIGN_IN}
          onActionClick={navigateTo(AUTH_V2_ROUTES.SIGN_IN)}
          className="pt-1"
        />
      </AuthLayout>
    </>
  );
};

export default CreateAccountPage;
