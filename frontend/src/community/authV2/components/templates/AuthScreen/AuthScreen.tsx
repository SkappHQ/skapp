import Head from "next/head";
import { FormEvent, ReactNode } from "react";

import AuthFooter from "~community/authV2/components/molecules/AuthFooter/AuthFooter";
import { AuthFooterVariant } from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";

interface Props {
  pageHead: string;
  heading: string;
  subheading?: ReactNode;
  /** Sign-in screens: a 2.5rem logo gap and more room under the heading. */
  isSpacious?: boolean;
  footerVariant?: AuthFooterVariant;
  onSubmit?: () => void;
  children: ReactNode;
}

/**
 * Full-viewport auth screen. The stage centers the logo and card and the
 * footer stays pinned to the bottom, so on desktop the form sits above the
 * fold. On short or narrow screens only the stage scrolls.
 */
const AuthScreen = ({
  pageHead,
  heading,
  subheading,
  isSpacious = false,
  footerVariant = AuthFooterVariant.LINKS,
  onSubmit,
  children
}: Props) => {
  const translateText = useAuthV2Translator("common");

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit?.();
  };

  return (
    <>
      <Head>
        <title>{pageHead}</title>
      </Head>
      <div className="bg-white flex h-dvh w-full flex-col items-center">
        <main
          className={`flex min-h-0 w-full flex-1 flex-col items-center overflow-y-auto px-4 py-8 ${
            isSpacious ? "gap-10" : "gap-8"
          }`}
        >
          <img
            src="/onboarding/skapp-logo.png"
            alt={translateText(["logoAlt"])}
            className="mt-auto h-12 w-[6.875rem] shrink-0 object-contain"
          />
          <form
            noValidate
            onSubmit={handleSubmit}
            className="mb-auto flex w-full max-w-[25rem] shrink-0 flex-col gap-4"
          >
            <div
              className={`flex w-full flex-col items-center gap-2 text-center ${
                isSpacious ? "pb-4" : "pb-3"
              }`}
            >
              <h1 className="h1 text-black w-full leading-6">{heading}</h1>
              {subheading && (
                <p className="body2 text-secondary-text w-full">{subheading}</p>
              )}
            </div>
            {children}
          </form>
        </main>
        <AuthFooter variant={footerVariant} />
      </div>
    </>
  );
};

export default AuthScreen;
