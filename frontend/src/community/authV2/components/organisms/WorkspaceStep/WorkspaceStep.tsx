import {
  ActionPrompt,
  AuthLayout,
  ButtonV2,
  EastArrowIcon,
  InputField
} from "@rootcodelabs/skapp-ui";
import { useQueryClient } from "@tanstack/react-query";
import { FormikHelpers, useFormik } from "formik";
import Head from "next/head";
import { useRouter } from "next/router";
import { ChangeEvent } from "react";

import { fetchWorkspaceLoginMethod } from "~community/authV2/api/authV2Api";
import {
  AUTH_V2_ROUTES,
  DOMAIN_MAX_LENGTH,
  DOMAIN_SUFFIX
} from "~community/authV2/constants/authV2Constants";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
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
  const { layoutProps, navigateTo } = useAuthLayout();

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
    <>
      <Head>
        <title>{translateText(["pageHead"])}</title>
      </Head>
      <AuthLayout
        {...layoutProps}
        heading={translateText(["heading"])}
        subheading={translateText(["subheading"])}
        isSpacious
        onSubmit={formik.submitForm}
      >
        <InputField
          id="workspace"
          name="workspace"
          label={translateText(["label"])}
          placeholder={translateText(["placeholder"])}
          value={values.workspace}
          suffix={DOMAIN_SUFFIX}
          maxLength={DOMAIN_MAX_LENGTH}
          required
          fullWidth
          autoFocus
          autoComplete="off"
          autoCapitalize="none"
          spellCheck={false}
          state={workspaceError ? "error" : "default"}
          errorMessage={workspaceError}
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
          icon={<EastArrowIcon color="currentColor" />}
          iconPosition="end"
        >
          {translateText(["continue"])}
        </ButtonV2>
        <ActionPrompt
          prompt={translateCommon(["noAccountPrompt"])}
          actionLabel={translateCommon(["signUpLink"])}
          href={AUTH_V2_ROUTES.SIGN_UP}
          onActionClick={navigateTo(AUTH_V2_ROUTES.SIGN_UP)}
          className="pt-2"
        />
      </AuthLayout>
    </>
  );
};

export default WorkspaceStep;
