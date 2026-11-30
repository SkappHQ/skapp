import { ButtonV2 } from "@rootcodelabs/skapp-ui";
import { useQueryClient } from "@tanstack/react-query";
import { FormikHelpers, useFormik } from "formik";
import { useRouter } from "next/router";
import { ChangeEvent } from "react";

import { fetchWorkspaceLoginMethod } from "~community/authV2/api/authV2Api";
import AuthPrompt from "~community/authV2/components/atoms/AuthPrompt/AuthPrompt";
import SuffixField from "~community/authV2/components/molecules/SuffixField/SuffixField";
import AuthScreen from "~community/authV2/components/templates/AuthScreen/AuthScreen";
import {
  AUTH_V2_ROUTES,
  DOMAIN_MAX_LENGTH
} from "~community/authV2/constants/authV2Constants";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import { sanitizeDomainInput } from "~community/authV2/utils/domainUtils";
import { workspaceValidation } from "~community/authV2/utils/validations";
import { getWorkspaceSignInUrl } from "~community/authV2/utils/workspaceUtils";

interface WorkspaceValues {
  workspace: string;
}

interface Props {
  /** Workspace carried back from the sign-in screen when it was not found. */
  initialWorkspace?: string;
  initialError?: string;
}

const WorkspaceStep = ({ initialWorkspace = "", initialError }: Props) => {
  const router = useRouter();
  const queryClient = useQueryClient();

  const translateText = useAuthV2Translator("workspace");
  const translateCommon = useAuthV2Translator("common");
  const translateValidation = useAuthV2Translator("validation");

  const initialValues: WorkspaceValues = { workspace: initialWorkspace };

  const onSubmit = async (
    { workspace }: WorkspaceValues,
    { setFieldError }: FormikHelpers<WorkspaceValues>
  ) => {
    try {
      const loginMethod = await fetchWorkspaceLoginMethod(
        queryClient,
        workspace
      );

      if (!loginMethod) {
        setFieldError("workspace", translateText(["notFound"]));
        return;
      }

      const signInUrl = getWorkspaceSignInUrl(workspace);

      if (signInUrl.startsWith("http")) {
        window.location.href = signInUrl;
        return;
      }

      await router.push(signInUrl);
    } catch {
      setFieldError("workspace", translateText(["notFound"]));
    }
  };

  const formik = useFormik({
    initialValues,
    initialErrors: initialError ? { workspace: initialError } : {},
    initialTouched: initialError ? { workspace: true } : {},
    validationSchema: workspaceValidation(translateValidation),
    validateOnBlur: true,
    validateOnChange: false,
    onSubmit
  });

  const { values, errors, touched, isSubmitting, setFieldValue, handleBlur } =
    formik;

  const workspaceError = touched.workspace ? errors.workspace : undefined;

  const handleWorkspaceChange = (event: ChangeEvent<HTMLInputElement>) => {
    formik.setFieldError("workspace", undefined);
    setFieldValue("workspace", sanitizeDomainInput(event.target.value), false);
  };

  return (
    <AuthScreen
      pageHead={translateText(["pageHead"])}
      heading={translateText(["heading"])}
      subheading={translateText(["subheading"])}
      isSpacious
      onSubmit={formik.submitForm}
    >
      <SuffixField
        id="workspace"
        name="workspace"
        label={translateText(["label"])}
        placeholder={translateText(["placeholder"])}
        value={values.workspace}
        maxLength={DOMAIN_MAX_LENGTH}
        autoFocus
        hasError={!!workspaceError}
        status={
          workspaceError && (
            <p className="body3 text-semantic-red-accent" role="alert">
              {workspaceError}
            </p>
          )
        }
        onChange={handleWorkspaceChange}
        onBlur={handleBlur}
      />
      <ButtonV2
        type="submit"
        variant="primary"
        size="lg"
        isFullWidth
        isLoading={isSubmitting}
        disabled={isSubmitting}
        icon={
          <img
            src="/onboarding/arrow-forward.svg"
            alt=""
            width={20}
            height={20}
          />
        }
        iconPosition="end"
      >
        {translateText(["continue"])}
      </ButtonV2>
      <AuthPrompt
        prompt={translateCommon(["noAccountPrompt"])}
        linkText={translateCommon(["signUpLink"])}
        href={AUTH_V2_ROUTES.SIGN_UP}
      />
    </AuthScreen>
  );
};

export default WorkspaceStep;
