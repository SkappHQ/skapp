import { ReactNode } from "react";

import { SortOrderTypes } from "~community/common/types/CommonTypes";

import {
  CrmDealSortEnum,
  CrmKanbanDragType,
  CrmPriorityEnum
} from "../enums/common";
import {
  CrmCompanyEntity,
  CrmContactEntity,
  CrmDealEntity,
  CrmIndustryEntity,
  CrmOwnerEntity,
  CrmStageEntity
} from "./CrmCommonTypes";

export enum CrmModalTypes {
  ADD_COMPANY_MODAL = "ADD_COMPANY_MODAL",
  ADD_CONTACT_MODAL = "ADD_CONTACT_MODAL",
  EDIT_COMPANY_MODAL = "EDIT_COMPANY_MODAL",
  EDIT_CONTACT_MODAL = "EDIT_CONTACT_MODAL",
  DELETE_COMPANY_MODAL = "DELETE_COMPANY_MODAL",
  DELETE_CONTACT_MODAL = "DELETE_CONTACT_MODAL",
  ADD_DEAL_STAGE_MODAL = "ADD_DEAL_STAGE_MODAL",
  EDIT_DEAL_STAGE_MODAL = "EDIT_DEAL_STAGE_MODAL",
  DELETE_DEAL_STAGE_MODAL = "DELETE_DEAL_STAGE_MODAL"
}

export enum CrmSidePanelTypes {
  CONTACT_SIDE_PANEL = "CONTACT_SIDE_PANEL",
  COMPANY_SIDE_PANEL = "COMPANY_SIDE_PANEL",
  ADD_DEAL_SIDE_PANEL = "ADD_DEAL_SIDE_PANEL",
  DEAL_DETAIL_SIDE_PANEL = "DEAL_DETAIL_SIDE_PANEL",
  CALL_SIDE_PANEL = "CALL_SIDE_PANEL",
  MEETING_SIDE_PANEL = "MEETING_SIDE_PANEL",
  ACTIVITY_TASK_SIDE_PANEL = "ACTIVITY_TASK_SIDE_PANEL",
  EMAIL_SIDE_PANEL = "EMAIL_SIDE_PANEL"
}

export interface CrmDealReorderRequest {
  dealId: number;
  previousDealId: number | null;
  nextDealId: number | null;
}

export interface CrmDealMoveBetweenStagesRequest {
  dealId: number;
  newStageId: number;
  previousDealId: number | null;
  nextDealId: number | null;
}

export interface CrmDealStageReorderItem {
  id: number;
  orderIndex: number;
}

export interface CrmCompanyBatchRequest {
  ids: number[];
}

export interface CrmKanbanDragData {
  stageId: number;
  type: CrmKanbanDragType;
}

export interface CrmCompanyListResponse {
  items: CrmCompanyEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmIndustryListResponse {
  items: CrmIndustryEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmCompanyDomainSearchResponse {
  companies: CrmCompanyEntity[];
}

export interface CrmContactListResponse {
  items: CrmContactEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmBoardInitDataResponse {
  stages: CrmStageEntity[];
  contacts: CrmContactEntity[];
  owners: CrmOwnerEntity[];
  industries: CrmIndustryEntity[];
}

export interface CrmOwnerListResponse {
  items: CrmOwnerEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmDealsByStagesResponse {
  stageId: number;
  deals: CrmDealEntity[];
  totalCount: number;
  currentPage: number;
  totalPages: number;
  pageSize: number;
  hasNextPage: boolean;
}

export interface CrmDealListResponse {
  items: CrmDealEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmExistsResponse {
  isExists: boolean;
}

export interface CrmContactLookupResponse {
  items: CrmContactEntity[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface CrmCompanyFilterRequest {
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface CrmIndustryFilterRequest {
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface CrmCompanyDomainSearchFilterRequest {
  domain: string;
  limit: number;
}

export interface CrmContactFilterRequest {
  searchKeyword?: string;
  companyId?: number;
  dealId?: number;
  page?: number;
  size?: number;
}

export interface CrmOwnerLookupFilterRequest {
  searchKeyword?: string;
  page?: number;
  size?: number;
}

export interface CrmDealFilterRequest {
  sortOrder?: SortOrderTypes;
  sortKey?: CrmDealSortEnum;
  searchKeyword?: string;
  stageId?: number;
  priority?: CrmPriorityEnum;
  companyId?: number;
  contactId?: number;
  page?: number;
  size?: number;
}

export interface CrmDealsByStagesRequest {
  stageIds: number[];
  searchKeyword?: string;
  page?: number;
  limit?: number;
}

export interface CrmPriorityOption {
  id: string;
  value: string;
  label: ReactNode;
}

export interface CrmIndustryOption {
  id: string;
  name: string;
}

export interface CrmContactUpdateRequest {
  id: number;
  contact: CrmContactEntity;
}
