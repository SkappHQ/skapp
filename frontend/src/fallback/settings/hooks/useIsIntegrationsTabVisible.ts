import { IntegrationsTabVisibility } from "~community/settings/types/SettingsTabTypes";

export const useIsIntegrationsTabVisible = (): IntegrationsTabVisibility => {
  return { isIntegrationsTabVisible: false, isLoading: false };
};
