import { ActivityType } from "~community/crm/activities/types/activityTypes";
import {
  CrmActivityPrefill,
  CrmBoardRecord,
  CrmCompanyRecord,
  CrmContactRecord,
  CrmDealRecord,
  CrmIndustryRecord,
  CrmOwnerRecord,
  CrmStageRecord
} from "~community/crm/types/CrmCommonTypes";
import {
  CrmModalTypes,
  CrmSidePanelTypes
} from "~community/crm/types/CrmTypes";

export interface CrmDataSliceTypes {
  companies: CrmCompanyRecord;
  contacts: CrmContactRecord;
  deals: CrmDealRecord;
  board: CrmBoardRecord;
  owners: CrmOwnerRecord;
  stages: CrmStageRecord;
  industries: CrmIndustryRecord;

  setCompanies: (companies: CrmCompanyRecord) => void;
  setContacts: (contacts: CrmContactRecord) => void;
  setDeals: (deals: CrmDealRecord) => void;
  setBoardColumn: (board: CrmBoardRecord) => void;
  setOwners: (owners: CrmOwnerRecord) => void;
  setStages: (stages: CrmStageRecord) => void;
  setIndustries: (industries: CrmIndustryRecord) => void;
}

export interface CrmUiSliceTypes {
  companyIds: number[];
  contactIds: number[];
  dealIds: number[];
  stageIds: number[];

  isCompanyModalOpen: boolean;
  companyModalType: CrmModalTypes;
  isContactModalOpen: boolean;
  contactModalType: CrmModalTypes;
  isRecordActivityModalOpen: boolean;
  recordActivityModalType: ActivityType;
  recordActivityPrefill: CrmActivityPrefill;
  recordActivityTriggerId?: string;
  isDealStageModalOpen: boolean;
  dealStageModalType: CrmModalTypes;

  selectedCompanyId: number | null;
  selectedContactId: number | null;
  selectedDealId: number | null;
  selectedDealStageId: number | null;
  selectedCallId: number | null;
  selectedMeetingId: number | null;
  selectedActivityTaskId: number | null;
  selectedEmailId: number | null;

  isCrmSidePanelOpen: boolean;
  crmSidePanelType: CrmSidePanelTypes | null;

  preselectedStageId: number | null;

  isCrmDataInitialized: boolean;

  setCompanyIds: (companyIds: number[]) => void;
  setContactIds: (contactIds: number[]) => void;
  setDealIds: (dealIds: number[]) => void;
  setStageIds: (stageIds: number[]) => void;

  setIsCompanyModalOpen: (isCompanyModalOpen: boolean) => void;
  setCompanyModalType: (companyModalType: CrmModalTypes) => void;
  setIsContactModalOpen: (isContactModalOpen: boolean) => void;
  setContactModalType: (contactModalType: CrmModalTypes) => void;
  setIsRecordActivityModalOpen: (isRecordActivityModalOpen: boolean) => void;
  setRecordActivityModalType: (recordActivityModalType: ActivityType) => void;
  setRecordActivityPrefill: (recordActivityPrefill: CrmActivityPrefill) => void;
  setRecordActivityTriggerId: (recordActivityTriggerId: string) => void;
  setIsDealStageModalOpen: (isDealStageModalOpen: boolean) => void;
  setDealStageModalType: (dealStageModalType: CrmModalTypes) => void;

  setSelectedCompanyId: (selectedCompanyId: number | null) => void;
  setSelectedContactId: (selectedContactId: number | null) => void;
  setSelectedDealId: (selectedDealId: number | null) => void;
  setSelectedDealStageId: (selectedDealStageId: number | null) => void;
  setSelectedCallId: (selectedCallId: number | null) => void;
  setSelectedMeetingId: (selectedMeetingId: number | null) => void;
  setSelectedActivityTaskId: (selectedActivityTaskId: number | null) => void;
  setSelectedEmailId: (selectedEmailId: number | null) => void;

  openCrmSidePanel: (crmSidePanelType: CrmSidePanelTypes) => void;
  closeCrmSidePanel: () => void;

  setPreselectedStageId: (preselectedStageId: number | null) => void;

  setIsCrmDataInitialized: (isCrmDataInitialized: boolean) => void;
}
