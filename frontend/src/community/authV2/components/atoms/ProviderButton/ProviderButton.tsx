import { ButtonV2 } from "@rootcodelabs/skapp-ui";

import { AuthProvider } from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import MicrosoftIcon from "~community/common/assets/Icons/MicrosoftIcon";

type ProviderButtonKind = AuthProvider | "email";

interface Props {
  kind: ProviderButtonKind;
  isLoading?: boolean;
  disabled?: boolean;
  autoFocus?: boolean;
  onClick: () => void;
}

const getLabelKey = (kind: ProviderButtonKind): string => {
  switch (kind) {
    case AuthProvider.GOOGLE:
      return "continueWithGoogle";
    case AuthProvider.MICROSOFT:
      return "continueWithMicrosoft";
    default:
      return "continueWithEmail";
  }
};

const getIcon = (kind: ProviderButtonKind) => {
  switch (kind) {
    case AuthProvider.GOOGLE:
      return <img src="/onboarding/google.svg" alt="" width={20} height={20} />;
    case AuthProvider.MICROSOFT:
      return <MicrosoftIcon width="20" height="20" />;
    default:
      return <img src="/onboarding/mail.svg" alt="" width={20} height={20} />;
  }
};

/** Outlined "Continue with …" button for Google, Microsoft or email. */
const ProviderButton = ({
  kind,
  isLoading = false,
  disabled = false,
  autoFocus,
  onClick
}: Props) => {
  const translateText = useAuthV2Translator("common");

  return (
    <ButtonV2
      type="button"
      variant="tertiary"
      size="lg"
      isFullWidth
      icon={getIcon(kind)}
      iconPosition="start"
      isLoading={isLoading}
      disabled={disabled || isLoading}
      autoFocus={autoFocus}
      onClick={onClick}
    >
      {translateText([getLabelKey(kind)])}
    </ButtonV2>
  );
};

export default ProviderButton;
