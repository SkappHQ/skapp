import { NextPage } from "next";
import { useRouter } from "next/router";

import AuthPrompt from "~community/authV2/components/atoms/AuthPrompt/AuthPrompt";
import ProviderButton from "~community/authV2/components/atoms/ProviderButton/ProviderButton";
import AuthScreen from "~community/authV2/components/templates/AuthScreen/AuthScreen";
import { AUTH_V2_ROUTES } from "~community/authV2/constants/authV2Constants";
import {
  AuthFooterVariant,
  AuthIntent,
  AuthProvider
} from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useProviderRedirect from "~community/authV2/hooks/useProviderRedirect";
import useRedirectIfSignedIn from "~community/authV2/hooks/useRedirectIfSignedIn";
import FullScreenLoader from "~community/common/components/molecules/FullScreenLoader/FullScreenLoader";
import { ToastType } from "~community/common/enums/ComponentEnums";
import { useToast } from "~community/common/providers/ToastProvider";

/** /v2/signup: choose Google, Microsoft or email. */
const SignUpMethodPage: NextPage = () => {
  const router = useRouter();
  const isRedirecting = useRedirectIfSignedIn();
  const { setToastMessage } = useToast();
  const { redirectToProvider, loadingProvider } = useProviderRedirect(
    AuthIntent.SIGN_UP
  );

  const translateText = useAuthV2Translator("signUpMethod");
  const translateCommon = useAuthV2Translator("common");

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

  if (isRedirecting) return <FullScreenLoader />;

  return (
    <AuthScreen
      pageHead={translateText(["pageHead"])}
      heading={translateText(["heading"])}
      subheading={translateText(["subheading"])}
      footerVariant={AuthFooterVariant.AGREEMENT}
    >
      <ProviderButton
        kind={AuthProvider.GOOGLE}
        autoFocus
        isLoading={loadingProvider === AuthProvider.GOOGLE}
        disabled={!!loadingProvider}
        onClick={() => handleProvider(AuthProvider.GOOGLE)}
      />
      <ProviderButton
        kind={AuthProvider.MICROSOFT}
        isLoading={loadingProvider === AuthProvider.MICROSOFT}
        disabled={!!loadingProvider}
        onClick={() => handleProvider(AuthProvider.MICROSOFT)}
      />
      <ProviderButton
        kind="email"
        disabled={!!loadingProvider}
        onClick={() => router.push(AUTH_V2_ROUTES.SIGN_UP_ACCOUNT)}
      />
      <AuthPrompt
        prompt={translateCommon(["haveAccountPrompt"])}
        linkText={translateCommon(["signInLink"])}
        href={AUTH_V2_ROUTES.SIGN_IN}
        className="pt-1"
      />
    </AuthScreen>
  );
};

export default SignUpMethodPage;
