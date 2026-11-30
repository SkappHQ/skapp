import { create } from "zustand";
import { createJSONStorage, persist } from "zustand/middleware";

import { SIGN_UP_SESSION_STORAGE_KEY } from "../constants/authV2Constants";
import { SignUpDraft } from "../types/authV2Types";

interface SignUpDraftState extends SignUpDraft {
  setDraft: (draft: Partial<SignUpDraft>) => void;
  clearDraft: () => void;
}

const EMPTY_DRAFT: SignUpDraft = { firstName: "", lastName: "", email: "" };

/**
 * Carries the names and email between "Create your account" and
 * "Verify your email" for this tab only. The password is never stored.
 */
export const useSignUpDraftStore = create<SignUpDraftState>()(
  persist(
    (set) => ({
      ...EMPTY_DRAFT,
      setDraft: (draft) => set(draft),
      clearDraft: () => set(EMPTY_DRAFT)
    }),
    {
      name: SIGN_UP_SESSION_STORAGE_KEY,
      storage: createJSONStorage(() => sessionStorage),
      partialize: ({ firstName, lastName, email }) => ({
        firstName,
        lastName,
        email
      })
    }
  )
);
