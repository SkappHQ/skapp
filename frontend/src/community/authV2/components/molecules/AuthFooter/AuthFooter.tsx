import { Trans } from "react-i18next";

import {
  PRIVACY_POLICY_URL,
  TERMS_AND_CONDITIONS_URL
} from "~community/authV2/constants/authV2Constants";
import { AuthFooterVariant } from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";

interface Props {
  variant: AuthFooterVariant;
}

const LegalLink = ({
  href,
  isUnderlined,
  children
}: {
  href: string;
  isUnderlined: boolean;
  children?: React.ReactNode;
}) => (
  <a
    href={href}
    target="_blank"
    rel="noopener noreferrer"
    className={`hover:text-black focus-visible:outline-primary-text focus-visible:outline-2 ${
      isUnderlined ? "underline underline-offset-2" : "hover:underline"
    }`}
  >
    {children}
  </a>
);

const AuthFooter = ({ variant }: Props) => {
  const translateText = useAuthV2Translator("common");

  return (
    <footer className="body3 text-secondary-text flex w-full shrink-0 flex-wrap items-center justify-center gap-2 px-4 pt-2 pb-5 text-center">
      {variant === AuthFooterVariant.LINKS ? (
        <>
          <LegalLink href={TERMS_AND_CONDITIONS_URL} isUnderlined>
            {translateText(["termsAndConditions"])}
          </LegalLink>
          <span aria-hidden="true">·</span>
          <LegalLink href={PRIVACY_POLICY_URL} isUnderlined>
            {translateText(["privacyPolicy"])}
          </LegalLink>
        </>
      ) : (
        <p>
          <Trans
            i18nKey="authV2.common.agreement"
            components={{
              terms: (
                <LegalLink
                  href={TERMS_AND_CONDITIONS_URL}
                  isUnderlined={false}
                />
              ),
              privacy: (
                <LegalLink href={PRIVACY_POLICY_URL} isUnderlined={false} />
              )
            }}
          />
        </p>
      )}
    </footer>
  );
};

export default AuthFooter;
