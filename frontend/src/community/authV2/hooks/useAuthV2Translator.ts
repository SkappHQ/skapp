import { useTranslator } from "~community/common/hooks/useTranslator";
import i18n from "~i18n";

import { authV2English } from "../assets/languages/english";

const AUTH_V2_NAMESPACE = "authV2";

/**
 * The new auth flow keeps its copy in its own bundle and merges it into the
 * shared i18n instance once, so the existing language files stay untouched.
 */
const registerAuthV2Translations = (): void => {
  if (i18n.exists(`${AUTH_V2_NAMESPACE}.common.logoAlt`)) return;

  i18n.addResourceBundle("en", "translation", authV2English, true, false);
};

registerAuthV2Translations();

export const useAuthV2Translator = (...keys: string[]) =>
  useTranslator(AUTH_V2_NAMESPACE, ...keys);
