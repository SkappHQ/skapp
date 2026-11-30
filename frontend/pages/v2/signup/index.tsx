import { ActionPrompt, AuthLayout, ButtonV2 } from "@rootcodelabs/skapp-ui";
import { NextPage } from "next";
import Head from "next/head";
import { useRouter } from "next/router";

import { AUTH_V2_ROUTES } from "~community/authV2/constants/authV2Constants";
import {
  AuthFooterVariant,
  AuthIntent,
  AuthProvider
} from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useProviderRedirect from "~community/authV2/hooks/useProviderRedirect";
import useRedirectIfSignedIn from "~community/authV2/hooks/useRedirectIfSignedIn";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";

const PROVIDERS = [AuthProvider.GOOGLE, AuthProvider.MICROSOFT];

/** /v2/signup: choose Google, Microsoft or email. */
const SignUpMethodPage: NextPage = () => {
  const router = useRouter();
  const isRedirecting = useRedirectIfSignedIn();
  const { setToastMessage } = useToast();
  const { layoutProps, navigateTo } = useAuthLayout(
    AuthFooterVariant.AGREEMENT
  );
  const { redirectToProvider, getMethodButton, loadingProvider } =
    useProviderRedirect(AuthIntent.SIGN_UP);

  const translateText = useAuthV2Translator("signUpMethod");
  const translateCommon = useAuthV2Translator("common");

  const emailButton = getMethodButton("email");

  const handleProvider = (provider: AuthProvider) =>
    redirectToProvider(provider, () =>
      setToastMessage({
        open: true,
        toastType: ToastType.WARN,
        title: translateCommon(["toastTitle"]),
        description: translateCommon([
          provider === AuthProvider.GOOGLE
            ? "failedToSignInWithGoogle"
            : "failedToSignInWithMicrosoft"
        ]),
        isIcon: true
      })
    );

  return (
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"])}
        subheading={translateText(["subheading"])}
        isLoading={isRedirecting}
      >
        {PROVIDERS.map((provider, index) => {
          const { icon, label } = getMethodButton(provider);

          return (
            <ButtonV2
              key={provider}
              type="button"
              variant="tertiary"
              size="lg"
              isFullWidth
              autoFocus={index === 0}
              icon={icon}
              iconPosition="start"
              isLoading={loadingProvider === provider}
              disabled={!!loadingProvider}
              onClick={() => handleProvider(provider)}
            >
              {label}
            </ButtonV2>
          );
        })}
        <ButtonV2
          type="button"
          variant="tertiary"
          size="lg"
          isFullWidth
          icon={emailButton.icon}
          iconPosition="start"
          disabled={!!loadingProvider}
          onClick={() => router.push(AUTH_V2_ROUTES.SIGN_UP_ACCOUNT)}
        >
          {emailButton.label}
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

export default SignUpMethodPage;
