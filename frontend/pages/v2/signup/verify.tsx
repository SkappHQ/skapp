import { AuthLayout, OtpInput } from "@rootcodelabs/skapp-ui";
import { NextPage } from "next";
import Head from "next/head";
import { useRouter } from "next/router";
import { useState } from "react";
import { useShallow } from "zustand/react/shallow";

import { useAuth } from "~community/auth/providers/AuthProvider";
import { signOut } from "~community/auth/utils/authUtils";
import {
  getErrorMessageKey,
  useResendVerificationCode,
  useVerifyEmailCode
} from "~community/authV2/api/authV2Api";
import {
  AUTH_V2_ROUTES,
  RESEND_COOLDOWN_SECONDS,
  VERIFICATION_CODE_LENGTH
} from "~community/authV2/constants/authV2Constants";
import { CodeErrorType } from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useCountdown from "~community/authV2/hooks/useCountdown";
import useRequireSignUpSession from "~community/authV2/hooks/useRequireSignUpSession";
import { useSignUpDraftStore } from "~community/authV2/store/signUpDraftStore";
import { getCodeErrorType } from "~community/authV2/utils/authErrorUtils";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";
import { useCommonStore } from "~community/common/stores/commonStore";

const CODE_ERROR_ID = "verify-code-error";

const ERROR_MESSAGE_KEYS: Record<CodeErrorType, string> = {
  [CodeErrorType.WRONG]: "wrongCode",
  [CodeErrorType.EXPIRED]: "expiredCode"
};

/** /v2/signup/verify: the 6-character code sent to the new account's email. */
const VerifyEmailPage: NextPage = () => {
  const router = useRouter();
  const isCheckingSession = useRequireSignUpSession();
  const { layoutProps } = useAuthLayout();
  const { user, checkAuth } = useAuth();
  const { setToastMessage } = useToast();
  const { remaining, restart } = useCountdown(RESEND_COOLDOWN_SECONDS);
  const { mutate: verifyCode, isPending: isVerifying } = useVerifyEmailCode();
  const { mutate: resendCode, isPending: isResending } =
    useResendVerificationCode();

  const draftEmail = useSignUpDraftStore((state) => state.email);
  const { accessToken, setAccessToken, clearAccessToken } = useCommonStore(
    useShallow((state) => ({
      accessToken: state.accessToken,
      setAccessToken: state.setAccessToken,
      clearAccessToken: state.clearAccessToken
    }))
  );

  const translateText = useAuthV2Translator("verifyEmail");
  const translateCommon = useAuthV2Translator("common");

  const [code, setCode] = useState("");
  const [codeError, setCodeError] = useState<CodeErrorType>();
  const [focusKey, setFocusKey] = useState(0);

  const email = draftEmail || user?.email || "";
  const canResend =
    (remaining === 0 || codeError === CodeErrorType.EXPIRED) && !isResending;

  const showWarningToast = (descriptionKey: string) =>
    setToastMessage({
      open: true,
      toastType: ToastType.WARN,
      title: translateCommon(["toastTitle"]),
      description: translateCommon([descriptionKey]),
      isIcon: true
    });

  const clearCode = () => {
    setCode("");
    setFocusKey((key) => key + 1);
  };

  const handleChange = (next: string) => {
    setCodeError(undefined);
    setCode(next);
  };

  const handleComplete = (value: string) =>
    verifyCode(value, {
      onSuccess: () => router.replace(AUTH_V2_ROUTES.SIGN_UP_ORGANIZATION),
      onError: (error) => {
        setCodeError(getCodeErrorType(getErrorMessageKey(error)));
        clearCode();
      }
    });

  const handleResend = () =>
    resendCode(undefined, {
      onSuccess: () => {
        setCodeError(undefined);
        clearCode();
        restart();
        setToastMessage({
          open: true,
          toastType: ToastType.SUCCESS,
          title: translateText(["codeSent"]),
          isIcon: true
        });
      },
      onError: () => showWarningToast("failedToResendCode")
    });

  const handleUseDifferentEmail = async () => {
    // The account belongs to the old email, so the session ends here.
    await signOut({ accessToken, setAccessToken, clearAccessToken }, false);
    await checkAuth();
    router.replace(AUTH_V2_ROUTES.SIGN_UP_ACCOUNT);
  };

  return (
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"])}
        subheading={translateText(["subheading"], { email })}
        isLoading={isCheckingSession}
        onSubmit={() => {
          if (code.length === VERIFICATION_CODE_LENGTH) handleComplete(code);
        }}
      >
        <OtpInput
          length={VERIFICATION_CODE_LENGTH}
          value={code}
          allowLetters
          hasError={!!codeError}
          disabled={isVerifying}
          errorId={CODE_ERROR_ID}
          focusKey={focusKey}
          getBoxAriaLabel={(position) =>
            translateText(["digitLabel"], { position })
          }
          onChange={handleChange}
          onComplete={handleComplete}
        />
        {codeError && (
          <p
            id={CODE_ERROR_ID}
            role="alert"
            className="body2 text-semantic-red-accent -mt-2 w-full text-center"
          >
            {translateText([ERROR_MESSAGE_KEYS[codeError]])}
          </p>
        )}
        <p className="flex w-full flex-wrap items-center justify-center gap-1 pt-2">
          <span className="body2 text-secondary-text">
            {translateText(["noCodePrompt"])}
          </span>
          <button
            type="button"
            onClick={handleResend}
            disabled={!canResend}
            className="subtitle3 text-primary-text disabled:text-secondary-text focus-visible:outline-primary-text cursor-pointer leading-4 hover:underline focus-visible:outline-2 disabled:cursor-default disabled:no-underline"
          >
            {canResend
              ? translateText(["resend"])
              : translateText(["resendIn"], { seconds: remaining })}
          </button>
        </p>
        <button
          type="button"
          onClick={handleUseDifferentEmail}
          className="subtitle3 text-primary-text focus-visible:outline-primary-text cursor-pointer self-center leading-4 hover:underline focus-visible:outline-2"
        >
          {translateText(["differentEmail"])}
        </button>
      </AuthLayout>
    </>
  );
};

export default VerifyEmailPage;
