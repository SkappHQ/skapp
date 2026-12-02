import { Box, Divider } from "@mui/material";
import { Tabs } from "@skapp/skapp-ui";
import { type NextPage } from "next";
import { useRouter } from "next/router";
import { useEffect, useMemo, useState } from "react";

import { useAuth } from "~community/auth/providers/AuthProvider";
import ContentLayout from "~community/common/components/templates/ContentLayout/ContentLayout";
import { appModes } from "~community/common/constants/configs";
import { GlobalLoginMethod } from "~community/common/enums/CommonEnums";
import useSessionData from "~community/common/hooks/useSessionData";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  AdminTypes,
  EmployeeTypes,
  ManagerTypes
} from "~community/common/types/AuthTypes";
import { replaceTabQueryParam } from "~community/common/utils/commonUtil";
import { SettingsTabIds } from "~community/settings/enums/SettingsTabEnums";
import { getSettingsTabs } from "~community/settings/utils/settingsTabsUtil";
import { useGetEnvironment } from "~enterprise/common/hooks/useGetEnvironment";
import { getTenantId } from "~enterprise/common/utils/tenantUtil";
import { useGetGlobalLoginMethod } from "~enterprise/people/api/GlobalLoginMethodApi";
import { useIsIntegrationsTabVisible } from "~enterprise/settings/hooks/useIsIntegrationsTabVisible";
import { getEnterpriseSettingsTabs } from "~enterprise/settings/utils/settingsTabsUtil";

const Settings: NextPage = () => {
  const { user } = useAuth();
  const router = useRouter();
  const translateText = useTranslator("settings");
  const environment = useGetEnvironment();
  const isEnterprise = environment === appModes.ENTERPRISE;
  const { isEmployee } = useSessionData();
  const { isIntegrationsTabVisible, isLoading: isIntegrationsTabLoading } =
    useIsIntegrationsTabVisible();

  const { data: globalLoginMethod } = useGetGlobalLoginMethod(
    isEnterprise,
    getTenantId()
  );

  const shouldShowIntegrationsTitle =
    (globalLoginMethod === GlobalLoginMethod.GOOGLE ||
      globalLoginMethod === GlobalLoginMethod.MICROSOFT) &&
    isEmployee;

  const pageTitle = shouldShowIntegrationsTitle
    ? translateText(["integrationTitle"])
    : translateText(["title"]);

  const allTabs = useMemo(
    () =>
      isEnterprise
        ? getEnterpriseSettingsTabs(translateText)
        : getSettingsTabs(translateText),
    [translateText, isEnterprise]
  );

  const visibleTabs = useMemo(() => {
    const userRoles = user?.roles || [];
    return allTabs.filter((tab) => {
      if (tab.id === SettingsTabIds.INTEGRATIONS && !isIntegrationsTabVisible) {
        return false;
      }
      return userRoles.some((role) =>
        tab.requiredRoles.includes(
          role as AdminTypes | ManagerTypes | EmployeeTypes
        )
      );
    });
  }, [allTabs, user?.roles, isIntegrationsTabVisible]);

  const [activeTab, setActiveTab] = useState<string | undefined>(
    visibleTabs[0]?.id
  );

  useEffect(() => {
    if (!router.isReady || isIntegrationsTabLoading) return;
    const tabParam = router.query.tab as string | undefined;
    if (!tabParam) return;
    if (visibleTabs.some((tab) => tab.id === tabParam)) {
      setActiveTab(tabParam);
    } else if (visibleTabs[0]) {
      replaceTabQueryParam(router.asPath, visibleTabs[0].id);
    }
  }, [router.isReady, isIntegrationsTabLoading]);

  const currentTab =
    visibleTabs.find((tab) => tab.id === activeTab) ?? visibleTabs[0];

  const handleTabChange = (id: string) => {
    setActiveTab(id);
    replaceTabQueryParam(router.asPath, id);
  };

  return (
    <ContentLayout
      pageHead={translateText(["pageHead"])}
      title={pageTitle}
      isDividerVisible={false}
    >
      <Box
        sx={{ display: "flex", flexDirection: "column", gap: 2.5, paddingY: 3 }}
      >
        {visibleTabs.length > 1 && (
          <Tabs
            tabs={visibleTabs}
            activeTabId={currentTab?.id}
            onTabChange={handleTabChange}
            size="lg"
          />
        )}
        <Divider />
        {currentTab?.component}
      </Box>
    </ContentLayout>
  );
};

export default Settings;
