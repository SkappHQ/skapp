import { AuthLayoutProps } from "@rootcodelabs/skapp-ui";
import { useRouter } from "next/router";
import { MouseEvent } from "react";
import { Trans } from "react-i18next";

import {
  PRIVACY_POLICY_URL,
  TERMS_AND_CONDITIONS_URL
} from "../constants/authV2Constants";
import { AuthFooterVariant } from "../enums/authV2Enums";
import { useAuthV2Translator } from "./useAuthV2Translator";

type SharedLayoutProps = Pick<
  AuthLayoutProps,
  "logo" | "footer" | "footerLinks" | "loadingLabel"
>;

/**
 * What every auth screen passes to AuthLayout: the Skapp logo, the footer
 * (Terms · Privacy links, or the sign-up agreement sentence) and the loading
 * label. Also gives a click handler for client-side links.
 */
const useAuthLayout = (
  footerVariant: AuthFooterVariant = AuthFooterVariant.LINKS
) => {
  const router = useRouter();

  const translateText = useAuthV2Translator("common");

  const navigateTo =
    (href: string) => (event: MouseEvent<HTMLAnchorElement>) => {
      event.preventDefault();
      router.push(href);
    };

  const logo = (
    <img
      src="/logo/logo.png"
      alt={translateText(["logoAlt"])}
      className="h-12 w-[6.875rem] object-contain"
    />
  );

  const footerProps: Pick<SharedLayoutProps, "footer" | "footerLinks"> =
    footerVariant === AuthFooterVariant.LINKS
      ? {
          footerLinks: [
            {
              id: "terms",
              label: translateText(["termsAndConditions"]),
              href: TERMS_AND_CONDITIONS_URL
            },
            {
              id: "privacy",
              label: translateText(["privacyPolicy"]),
              href: PRIVACY_POLICY_URL
            }
          ]
        }
      : {
          footer: (
            <p>
              <Trans
                i18nKey="authV2.common.agreement"
                components={{
                  terms: (
                    <a
                      href={TERMS_AND_CONDITIONS_URL}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="hover:underline"
                    />
                  ),
                  privacy: (
                    <a
                      href={PRIVACY_POLICY_URL}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="hover:underline"
                    />
                  )
                }}
              />
            </p>
          )
        };

  const layoutProps: SharedLayoutProps = {
    logo,
    loadingLabel: translateText(["loading"]),
    ...footerProps
  };

  return { layoutProps, navigateTo };
};

export default useAuthLayout;
