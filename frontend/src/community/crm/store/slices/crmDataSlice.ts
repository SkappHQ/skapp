import { StateCreator } from "zustand";

import {
  CrmBoardRecord,
  CrmCompanyRecord,
  CrmContactRecord,
  CrmDealRecord,
  CrmIndustryRecord,
  CrmOwnerRecord,
  CrmStageRecord
} from "~community/crm/types/CrmCommonTypes";
import { CrmDataSliceTypes } from "~community/crm/types/SliceTypes";
import { CrmStore } from "~community/crm/types/StoreTypes";

const CrmDataSlice: StateCreator<
  CrmStore,
  [["zustand/devtools", never]],
  [],
  CrmDataSliceTypes
> = (set) => ({
  companies: {},
  contacts: {},
  deals: {},
  board: {},
  owners: {},
  stages: {},
  industries: {},

  setCompanies: (companies: CrmCompanyRecord) => set({ companies }),

  setContacts: (contacts: CrmContactRecord) => set({ contacts }),

  setDeals: (deals: CrmDealRecord) => set({ deals }),

  setBoardColumn: (board: CrmBoardRecord) => set({ board }),

  setOwners: (owners: CrmOwnerRecord) => set({ owners }),

  setStages: (stages: CrmStageRecord) => set({ stages }),

  setIndustries: (industries: CrmIndustryRecord) => set({ industries })
});

export default CrmDataSlice;
