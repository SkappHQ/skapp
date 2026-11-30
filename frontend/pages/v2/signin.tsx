import { AuthLayout } from "@rootcodelabs/skapp-ui";
import { NextPage } from "next";
import { useRouter } from "next/router";
import { useEffect, useState } from "react";

import { useWorkspaceLoginMethodQuery } from "~community/authV2/api/authV2Api";
import SignInStep from "~community/authV2/components/organisms/SignInStep/SignInStep";
import WorkspaceStep from "~community/authV2/components/organisms/WorkspaceStep/WorkspaceStep";
import { PROVIDER_ERROR_QUERY_PARAM } from "~community/authV2/constants/authV2Constants";
import { SignInErrorType } from "~community/authV2/enums/authV2Enums";
import useAuthLayout from "~community/authV2/hooks/useAuthLayout";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import useRedirectIfSignedIn from "~community/authV2/hooks/useRedirectIfSignedIn";
import { getWorkspaceFromLocation } from "~community/authV2/utils/workspaceUtils";
import { TENANT_QUERY_PARAM } from "~enterprise/common/constants/stringConstants";

/**
 * /v2/signin: the workspace step on a bare host, the workspace's own sign-in
 * screen once the workspace is known (subdomain or ?tenantId=).
 */
const SignInPage: NextPage = () => {
  const router = useRouter();
  const isRedirecting = useRedirectIfSignedIn();

  const { layoutProps } = useAuthLayout();

  const translateText = useAuthV2Translator("workspace");

  // The workspace comes from the host, so it is only known in the browser.
  const [workspace, setWorkspace] = useState<string>();

  useEffect(() => {
    if (router.isReady) {
      setWorkspace(getWorkspaceFromLocation(router.query[TENANT_QUERY_PARAM]));
    }
  }, [router.isReady, router.query]);

  const {
    data: loginMethod,
    isPending,
    isError
  } = useWorkspaceLoginMethodQuery(workspace ?? "");

  if (isRedirecting || workspace === undefined || (workspace && isPending)) {
    return (
      <AuthLayout
        {...layoutProps}
        heading={translateText(["pageHead"])}
        isLoading
      />
    );
  }

  if (!workspace || isError || !loginMethod) {
    return (
      <WorkspaceStep
        key={workspace}
        initialWorkspace={workspace}
        initialError={workspace ? translateText(["notFound"]) : undefined}
      />
    );
  }

  const providerError = router.query[PROVIDER_ERROR_QUERY_PARAM];

  return (
    <SignInStep
      workspace={workspace}
      loginMethod={loginMethod}
      initialError={
        providerError === SignInErrorType.PROVIDER_ACCOUNT_NOT_FOUND
          ? SignInErrorType.PROVIDER_ACCOUNT_NOT_FOUND
          : undefined
      }
    />
  );
};

export default SignInPage;
