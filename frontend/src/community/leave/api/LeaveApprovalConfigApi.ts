import {
  UseMutationResult,
  UseQueryResult,
  useMutation,
  useQuery,
  useQueryClient
} from "@tanstack/react-query";
import { AxiosError, AxiosResponse } from "axios";

import authFetch from "~community/common/utils/axiosInterceptor";
import { leaveApprovalConfigEndPoints } from "~community/leave/api/utils/ApiEndpoints";
import { leaveApprovalConfigQueryKeys } from "~community/leave/api/utils/QueryKeys";
import { peopleQueryKeys } from "~community/people/api/utils/QueryKeys";
import {
  LeaveApprovalConfigResponse,
  LeaveApprovalConfigType
} from "~community/leave/types/LeaveApprovalConfigTypes";

const getLeaveApprovalConfig = async (): Promise<LeaveApprovalConfigType> => {
  const response = await authFetch.get<LeaveApprovalConfigResponse>(
    leaveApprovalConfigEndPoints.GET_LEAVE_APPROVAL_CONFIG
  );
  return response.data.results[0];
};

export const useGetLeaveApprovalConfig =
  (): UseQueryResult<LeaveApprovalConfigType> => {
    return useQuery({
      queryKey: leaveApprovalConfigQueryKeys.GET_LEAVE_APPROVAL_CONFIG,
      queryFn: getLeaveApprovalConfig
    });
  };

const updateLeaveApprovalConfig = (
  config: LeaveApprovalConfigType
): Promise<AxiosResponse<LeaveApprovalConfigResponse>> =>
  authFetch.patch<LeaveApprovalConfigResponse>(
    leaveApprovalConfigEndPoints.UPDATE_LEAVE_APPROVAL_CONFIG,
    config
  );

export const useUpdateLeaveApprovalConfig = (
  onSuccess: () => void,
  onError: (error: AxiosError) => void
): UseMutationResult<
  AxiosResponse<LeaveApprovalConfigResponse>,
  AxiosError,
  LeaveApprovalConfigType
> => {
  const queryClient = useQueryClient();

  const invalidateSupervisorQueries = (): void => {
    [
      [peopleQueryKeys.EMPLOYEE_BY_ID()[0]],
      peopleQueryKeys.EMPLOYEE_DATA_TABLE(),
      peopleQueryKeys.ALL_EMPLOYEE_DATA(),
      peopleQueryKeys.MY_MANAGERS,
      peopleQueryKeys.CHECK_IF_CURRENT_USER_HAS_MANAGERS,
      peopleQueryKeys.GET_ME
    ].forEach((queryKey) => queryClient.invalidateQueries({ queryKey }));
  };

  return useMutation({
    mutationFn: updateLeaveApprovalConfig,
    onSuccess: (_response, config) => {
      queryClient.invalidateQueries({
        queryKey: leaveApprovalConfigQueryKeys.GET_LEAVE_APPROVAL_CONFIG
      });
      if (config.isMultiLevelApprovalEnabled) {
        invalidateSupervisorQueries();
      }
      onSuccess();
    },
    onError
  });
};
