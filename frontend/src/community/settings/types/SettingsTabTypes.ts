import {
  AdminTypes,
  EmployeeTypes,
  ManagerTypes
} from "~community/common/types/AuthTypes";
import { SettingsTabIds } from "~community/settings/enums/SettingsTabEnums";
import { SettingsTabIds } from "~community/settings/enums/SettingsTabEnums";

export interface SettingsTab {
  id: SettingsTabIds;
  label: string;
  requiredRoles: (AdminTypes | ManagerTypes | EmployeeTypes)[];
  component: ReactNode;
  position?: number;
}

export interface IntegrationsTabVisibility {
  isIntegrationsTabVisible: boolean;
  isLoading: boolean;
}
