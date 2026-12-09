import { Box, Divider } from "@mui/material";
import { Tabs } from "@skapp/skapp-ui";
import { type NextPage } from "next";
import { useRouter } from "next/router";
import { useEffect, useMemo, useState } from "react";
import { useShallow } from "zustand/react/shallow";

import { useAuth } from "~community/auth/providers/AuthProvider";
import ContentLayout from "~community/common/components/templates/ContentLayout/ContentLayout";
import { appModes } from "~community/common/constants/configs";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { replaceTabQueryParam } from "~community/common/utils/commonUtil";
import UnsavedConfigChangesModal from "~community/configurations/components/molecules/UnsavedConfigChangesModal/UnsavedConfigChangesModal";
import { useConfigurationStore } from "~community/configurations/stores/configurationStore";
import { getConfigurationTabs } from "~community/configurations/utils/configurationTabsUtil";
import useCanManageLeavePolicies from "~community/leave/hooks/useCanManageLeavePolicies";
import useLeavePoliciesEnabled from "~community/leave/hooks/useLeavePoliciesEnabled";
import { useGetEnvironment } from "~enterprise/common/hooks/useGetEnvironment";
import { getEnterpriseConfigurationTabs } from "~enterprise/configurations/utils/configurationTabsUtil";

const Configurations: NextPage = () => {
  const { user } = useAuth();
  const router = useRouter();
  const translateText = useTranslator("configurations");
  const environment = useGetEnvironment();
  const isEnterprise = environment === appModes.ENTERPRISE;
  const canManageLeavePolicies = useCanManageLeavePolicies();
  const { isLeavePoliciesEnabled } = useLeavePoliciesEnabled();
  const { isLeaveModuleEnabled } = useSessionData();

  const allTabs = useMemo(
    () =>
      isEnterprise
        ? getEnterpriseConfigurationTabs(translateText)
        : getConfigurationTabs(translateText),
    [translateText, isEnterprise]
  );

  const visibleTabs = useMemo(() => {
    const userRoles = user?.roles || [];
    const isLeaveTabVisible =
      isLeaveModuleEnabled &&
      (canManageLeavePolicies || isLeavePoliciesEnabled);
    return allTabs.filter(
      (tab) =>
        tab.requiredRoles.some((role) => userRoles.includes(role)) &&
        (tab.id !== "leave" || isLeaveTabVisible)
    );
  }, [
    allTabs,
    user?.roles,
    canManageLeavePolicies,
    isLeavePoliciesEnabled,
    isLeaveModuleEnabled
  ]);

  const [activeTab, setActiveTab] = useState(visibleTabs[0]?.id);

  useEffect(() => {
    if (!router.isReady) return;
    const tabParam = router.query.tab as string | undefined;
    if (tabParam && visibleTabs.some((tab) => tab.id === tabParam)) {
      setActiveTab(tabParam);
    }
  }, [router.isReady, router.query.tab]);

  useEffect(() => {
    const handleRouteChangeComplete = (url: string) => {
      const tabParam = new URLSearchParams(url.split("?")[1]).get("tab");
      if (tabParam && visibleTabs.some((tab) => tab.id === tabParam)) {
        setActiveTab(tabParam);
      }
    };

    router.events.on("routeChangeComplete", handleRouteChangeComplete);
    return () => {
      router.events.off("routeChangeComplete", handleRouteChangeComplete);
    };
  }, [router.events, visibleTabs]);

  const { hasUnsavedChanges, setHasUnsavedChanges } = useConfigurationStore(
    useShallow((state) => ({
      hasUnsavedChanges: state.hasUnsavedChanges,
      setHasUnsavedChanges: state.setHasUnsavedChanges
    }))
  );

  const [pendingTab, setPendingTab] = useState<string | null>(null);

  const switchTab = (id: string) => {
    setActiveTab(id);
    replaceTabQueryParam(router.asPath, id);
  };

  const handleTabChange = (id: string) => {
    if (id === activeTab) return;
    if (hasUnsavedChanges) {
      setPendingTab(id);
      return;
    }
    switchTab(id);
  };

  const handleStayOnPage = () => {
    setPendingTab(null);
  };

  const handleLeaveWithoutSaving = () => {
    if (pendingTab) {
      setHasUnsavedChanges(false);
      switchTab(pendingTab);
    }
    setPendingTab(null);
  };

  return (
    <ContentLayout
      pageHead={translateText(["pageHead"])}
      title={translateText(["title"])}
      isDividerVisible={false}
    >
      <Box
        sx={{ display: "flex", flexDirection: "column", gap: 2.5, paddingY: 3 }}
      >
        <Tabs
          tabs={visibleTabs}
          activeTabId={activeTab}
          onTabChange={handleTabChange}
          size="lg"
        />
        <Divider />
        {visibleTabs.find((tab) => tab.id === activeTab)?.component}
        <UnsavedConfigChangesModal
          isOpen={pendingTab !== null}
          onStay={handleStayOnPage}
          onLeave={handleLeaveWithoutSaving}
        />
      </Box>
    </ContentLayout>
  );
};

export default Configurations;
