import {
  ActionPrompt,
  AuthLayout,
  ButtonV2,
  InfoTipBanner,
  InputField,
  PasswordInputField
} from "@rootcodelabs/skapp-ui";
import { FormikHelpers, useFormik } from "formik";
import Head from "next/head";
import { ChangeEvent, useEffect, useState } from "react";

import { AuthMethods, SignInStatus } from "~community/auth/enums/auth";
import { useAuth } from "~community/auth/providers/AuthProvider";
import { AUTH_V2_ROUTES } from "~community/authV2/constants/authV2Constants";
import {
  AuthIntent,
  AuthProvider,
  SignInErrorType
} from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useProviderRedirect from "~community/authV2/hooks/useProviderRedirect";
import { isTooManyAttempts } from "~community/authV2/utils/authErrorUtils";
import { signInValidation } from "~community/authV2/utils/validations";
import { toOrganizationDisplayName } from "~community/authV2/utils/workspaceUtils";
import ROUTES from "~community/common/constants/routes";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";
import { LoginMethodsEnums } from "~enterprise/common/enums/Common";

const PASSWORD_FIELD_ID = "signin-password";
const TOO_MANY_ATTEMPTS_LOCK_MS = 2 * 60 * 1000;

interface SignInValues {
  email: string;
  password: string;
}

interface Props {
  workspace: string;
  loginMethod: LoginMethodsEnums;
  /** Set when a provider sign-in came back without an account in this workspace. */
  initialError?: SignInErrorType;
}

const getProvider = (loginMethod: LoginMethodsEnums): AuthProvider =>
  loginMethod === LoginMethodsEnums.MICROSOFT
    ? AuthProvider.MICROSOFT
    : AuthProvider.GOOGLE;

const SignInStep = ({ workspace, loginMethod, initialError }: Props) => {
  const { signIn } = useAuth();
  const { setToastMessage } = useToast();
  const { layoutProps, navigateTo } = useAuthLayout();
  const { redirectToProvider, getMethodButton, loadingProvider } =
    useProviderRedirect(AuthIntent.SIGN_IN, workspace);

  const translateText = useAuthV2Translator("signIn");
  const translateCommon = useAuthV2Translator("common");
  const translateValidation = useAuthV2Translator("validation");

  const [signInError, setSignInError] = useState<SignInErrorType | undefined>(
    initialError
  );

  const [failedAttempts, setFailedAttempts] = useState(0);

  const organizationName = toOrganizationDisplayName(workspace);
  const isCredentials = loginMethod === LoginMethodsEnums.CREDENTIALS;
  const isLocked = signInError === SignInErrorType.TOO_MANY_ATTEMPTS;
  const providerButton = getMethodButton(getProvider(loginMethod));

  useEffect(() => {
    if (!isLocked) return;

    const timer = window.setTimeout(
      () => setSignInError(undefined),
      TOO_MANY_ATTEMPTS_LOCK_MS
    );

    return () => window.clearTimeout(timer);
  }, [isLocked]);

  const showFailureToast = (descriptionKey: string) =>
    setToastMessage({
      open: true,
      toastType: ToastType.WARN,
      title: translateCommon(["toastTitle"]),
      description: translateCommon([descriptionKey]),
      isIcon: true
    });

  const initialValues: SignInValues = { email: "", password: "" };

  const onSubmit = async (
    { email, password }: SignInValues,
    { setFieldValue, setFieldTouched }: FormikHelpers<SignInValues>
  ) => {
    setSignInError(undefined);

    const result = await signIn({
      email: email.trim(),
      password,
      method: AuthMethods.CREDENTIAL,
      redirect: true
    });

    if (result?.status === SignInStatus.SUCCESS) return;

    await setFieldValue("password", "", false);
    await setFieldTouched("password", false, false);

    if (!result?.error) {
      showFailureToast("failedToSignIn");
      return;
    }

    setSignInError(
      isTooManyAttempts(result.error)
        ? SignInErrorType.TOO_MANY_ATTEMPTS
        : SignInErrorType.WRONG_CREDENTIALS
    );
    // Remounting the password field moves focus back to it.
    setFailedAttempts((count) => count + 1);
  };

  const formik = useFormik({
    initialValues,
    validationSchema: signInValidation(translateValidation),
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

  const handleProviderClick = () => {
    const provider = getProvider(loginMethod);

    redirectToProvider(provider, () =>
      showFailureToast(
        provider === AuthProvider.GOOGLE
          ? "failedToSignInWithGoogle"
          : "failedToSignInWithMicrosoft"
      )
    );
  };

  const alertMessage =
    signInError &&
    translateText([signInError], { organizationName: organizationName });

  return (
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"], { organizationName })}
        isSpacious
        onSubmit={isCredentials ? formik.submitForm : undefined}
      >
        {alertMessage && (
          <InfoTipBanner status="error" description={alertMessage} />
        )}

        {isCredentials ? (
          <>
            <InputField
              id="signin-email"
              name="email"
              type="email"
              label={translateText(["emailLabel"])}
              placeholder={translateText(["emailPlaceholder"])}
              value={values.email}
              required
              fullWidth
              autoFocus
              autoComplete="username"
              state={touched.email && errors.email ? "error" : "default"}
              errorMessage={touched.email ? errors.email : undefined}
              onChange={handleChange}
              onBlur={handleBlur}
            />
            <div className="flex w-full flex-col gap-2">
              <PasswordInputField
                key={failedAttempts}
                autoFocus={failedAttempts > 0}
                id={PASSWORD_FIELD_ID}
                name="password"
                label={translateText(["passwordLabel"])}
                placeholder={translateText(["passwordPlaceholder"])}
                value={values.password}
                required
                fullWidth
                autoComplete="current-password"
                showPasswordLabel={translateCommon(["showPassword"])}
                hidePasswordLabel={translateCommon(["hidePassword"])}
                state={
                  touched.password && errors.password ? "error" : "default"
                }
                errorMessage={touched.password ? errors.password : undefined}
                onChange={handleChange}
                onBlur={handleBlur}
              />
              <a
                href={ROUTES.AUTH.FORGET_PASSWORD}
                onClick={navigateTo(ROUTES.AUTH.FORGET_PASSWORD)}
                className="subtitle3 text-primary-text focus-visible:outline-primary-text self-start leading-4 hover:underline focus-visible:outline-2"
              >
                {translateText(["forgotPassword"])}
              </a>
            </div>
            <ButtonV2
              type="submit"
              variant="primary"
              size="lg"
              isFullWidth
              isLoading={isSubmitting}
              disabled={isSubmitting || isLocked}
            >
              {translateText(["submit"])}
            </ButtonV2>
          </>
        ) : (
          <ButtonV2
            type="button"
            variant="tertiary"
            size="lg"
            isFullWidth
            autoFocus
            icon={providerButton.icon}
            iconPosition="start"
            isLoading={!!loadingProvider}
            disabled={!!loadingProvider}
            onClick={handleProviderClick}
          >
            {providerButton.label}
          </ButtonV2>
        )}

        <ActionPrompt
          prompt={translateCommon(["noAccountPrompt"])}
          actionLabel={translateCommon(["signUpLink"])}
          href={AUTH_V2_ROUTES.SIGN_UP}
          onActionClick={navigateTo(AUTH_V2_ROUTES.SIGN_UP)}
          className="pt-2"
        />
      </AuthLayout>
    </>
  );
};

export default SignInStep;
