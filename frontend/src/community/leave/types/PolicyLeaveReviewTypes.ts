import {
  LeaveStates,
  SortKeyTypes,
  SortOrderTypes
} from "~community/common/types/CommonTypes";
import { PolicyLeaveReviewModalEnums } from "~community/leave/enums/PolicyLeaveReviewEnums";
import {
  PolicyLeaveAttachmentType,
  PolicyLeaveRequestStatus,
  PolicyLeaveTypeDetailType
} from "~community/leave/types/PolicyLeaveTypes";

export type PolicyLeavePopupType =
  PolicyLeaveRequestStatus | PolicyLeaveReviewModalEnums;

export interface PolicyLeaveReviewFilters {
  status: PolicyLeaveRequestStatus[];
  leaveTypeId: number[];
}

export interface PolicyLeaveReviewRequestParams extends PolicyLeaveReviewFilters {
  page: number;
  size: number;
  sortKey: SortKeyTypes;
  sortOrder: SortOrderTypes;
  startDate?: string;
  endDate?: string;
}

export interface PolicyLeaveReviewSliceType {
  isManagerModalOpen: boolean;
  isEmployeeModalOpen: boolean;
  selectedRequestId: number | null;
  reviewRequestParams: PolicyLeaveReviewRequestParams;

  openManagerModal: (leaveRequestId: number) => void;
  closeManagerModal: () => void;
  openEmployeeModal: (leaveRequestId: number) => void;
  closeEmployeeModal: () => void;
  setReviewRequestPage: (page: number) => void;
  setReviewRequestSortKey: (
    sortKey: SortKeyTypes,
    sortOrder: SortOrderTypes
  ) => void;
  setReviewRequestStatusFilter: (status: PolicyLeaveRequestStatus[]) => void;
  setReviewRequestFilters: (filters: PolicyLeaveReviewFilters) => void;
  setReviewRequestDateRange: (startDate?: string, endDate?: string) => void;
  resetReviewRequestFilters: () => void;
}

export interface PolicyLeaveSummaryLayout {
  descriptionKey?: string;
  containerMarginTop?: string;
  showDateApplied: boolean;
  showDateApproved: boolean;
  showReason: boolean;
  showAttachments: boolean;
  isRecipientTopAligned: boolean;
  usesArrowRightIcon: boolean;
  showMultiLevelRecipients: boolean;
}

export interface PolicyLeaveReviewEmployeeType {
  employeeId: number;
  firstName: string;
  lastName: string;
  middleName: string | null;
  authPic: string | null;
}

export interface PolicyManagerLeaveRequestType {
  leaveRequestId: number;
  employee: PolicyLeaveReviewEmployeeType;
  reviewer: PolicyLeaveReviewEmployeeType | null;
  policyId: number;
  policyName: string;
  leaveType: PolicyLeaveTypeDetailType;
  startDate: string;
  endDate: string;
  leaveState: LeaveStates;
  status: PolicyLeaveRequestStatus;
  durationDays: number;
  requestDesc: string | null;
  reviewerComment: string | null;
  reviewedDate: string | null;
  isAutoApproved: boolean;
  createdDate: string;
  isMultiLevel: boolean | null;
  requestAuthorizer: PolicyLeaveReviewEmployeeType | null;
  primaryReviewer: PolicyLeaveReviewEmployeeType | null;
  isCurrentApprover: boolean | null;
}

export interface PolicyLeaveRecipientPersonType {
  employeeId: number;
  firstName: string;
  lastName: string;
  authPic: string | null;
}

export interface PolicyLeaveRecipientType {
  person: PolicyLeaveRecipientPersonType;
  hasApproved: boolean;
}

export interface PolicyLeaveRequestDetailType extends PolicyManagerLeaveRequestType {
  attachments: PolicyLeaveAttachmentType[];
}

export interface PolicyManagerLeaveRequestPageType {
  items: PolicyManagerLeaveRequestType[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

export interface PolicyManagerLeaveRequestPageResponse {
  results: PolicyManagerLeaveRequestPageType[];
}

export interface PolicyLeaveRequestDetailResponse {
  results: PolicyLeaveRequestDetailType[];
}

export interface PolicyManagerLeaveRequestQueryParams {
  page: number;
  size: number;
  sortKey: SortKeyTypes;
  sortOrder: SortOrderTypes;
  status?: string;
  leaveTypeId?: string;
  startDate?: string;
  endDate?: string;
  searchKeyword?: string;
}

export interface PolicyLeaveReviewPayload {
  leaveRequestId: number;
  status: PolicyLeaveRequestStatus;
  reviewerComment?: string;
}

export interface PolicyLeaveNudgeStatusType {
  isNudge: boolean;
  lastNudgedDateTime: string | null;
}

export interface PolicyLeaveNudgeStatusResponse {
  results: PolicyLeaveNudgeStatusType[];
}
