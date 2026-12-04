import { ReactNode } from "react";

import { SettingsTabIds } from "~community/common/enums/CommonEnums";
import {
  AdminTypes,
  EmployeeTypes,
  ManagerTypes
} from "~community/common/types/AuthTypes";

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
