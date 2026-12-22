import { useTheme } from "@mui/material/styles";
import { useEffect } from "react";
import { useShallow } from "zustand/react/shallow";

import BasicChip from "~community/common/components/atoms/Chips/BasicChip/BasicChip";
import IconChip from "~community/common/components/atoms/Chips/IconChip.tsx/IconChip";
import Icon from "~community/common/components/atoms/Icon/Icon";
import AvatarChip from "~community/common/components/molecules/AvatarChip/AvatarChip";
import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { LeaveRequestStates } from "~community/common/types/CommonTypes";
import { IconName } from "~community/common/types/IconTypes";
import { useGetLeaveRequestData } from "~community/leave/api/LeaveApi";
import { useLeaveStore } from "~community/leave/store/store";
import { leaveRequestRowDataTypes } from "~community/leave/types/LeaveRequestTypes";
import { LeaveRequest } from "~community/leave/types/ResourceAvailabilityTypes";
import { getLeaveRequestState } from "~community/leave/utils/leaveRequest/LeaveRequestUtils";

const OnLeaveModal = () => {
  const theme = useTheme();
  const translateText = useTranslator(
    "leaveModule",
    "leaveRequests",
    "leaveRequestTable"
  );
  const translateAria = useTranslator("leaveAria", "dashboard", "onLeaveTable");

  const {
    setIsManagerModal,
    setLeaveRequestData,
    setNewLeaveId,
    newLeaveId,
    todaysAvailability,
    setIsOnLeaveModalOpen
  } = useLeaveStore(
    useShallow((state) => ({
      setIsManagerModal: state.setIsManagerModal,
      setLeaveRequestData: state.setLeaveRequestData,
      setNewLeaveId: state.setNewLeaveId,
      newLeaveId: state.newLeaveId,
      todaysAvailability: state.todaysAvailability,
      setIsOnLeaveModalOpen: state.setIsOnLeaveModalOpen
    }))
  );

  const { isSuccess: getLeaveByIdSuccess, data: getLeaveByIdData } =
    useGetLeaveRequestData(newLeaveId as number);

  const handleRowClick = (row: GridRow): void => {
    const selectedLeaveRequest = todaysAvailability?.find(
      (req: LeaveRequest) => req.leaveRequestId === row.id
    );

    if (selectedLeaveRequest?.status === LeaveRequestStates.PENDING) {
      setLeaveRequestData({} as leaveRequestRowDataTypes);
      if (selectedLeaveRequest.leaveRequestId !== newLeaveId) {
        setNewLeaveId(selectedLeaveRequest.leaveRequestId);
      }
      setIsOnLeaveModalOpen(false);
    }
  };

  useEffect(() => {
    if (getLeaveByIdSuccess && getLeaveByIdData) {
      setLeaveRequestData(getLeaveByIdData);
      setIsManagerModal(true);
    }
  }, [getLeaveByIdSuccess, getLeaveByIdData]);

  const columns = [
    {
      field: "name",
      headerName: translateText(["name"]).toLocaleUpperCase()
    },
    {
      field: "type",
      headerName: translateText(["type"]).toLocaleUpperCase()
    },

    {
      field: "duration",
      headerName: translateText(["duration"]).toLocaleUpperCase()
    },
    {
      field: "reviewer",
      headerName: translateText(["reviewer"]).toLocaleUpperCase()
    }
  ];

  const tableHeaders: GridHeader[] = columns.map((col) => ({
    id: col.field,
    label: col.headerName
  }));

  const transformToTableRows = () => {
    return todaysAvailability?.map((employeeLeaveRequest: LeaveRequest) => ({
      id: employeeLeaveRequest.leaveRequestId,
      name: (
        <AvatarChip
          firstName={employeeLeaveRequest?.employee?.firstName ?? ""}
          lastName={employeeLeaveRequest?.employee?.lastName ?? ""}
          avatarUrl={employeeLeaveRequest?.employee?.authPic ?? ""}
          isResponsiveLayout
          chipStyles={{
            maxWidth: "15.625rem"
          }}
        />
      ),

      type: (
        <IconChip
          label={employeeLeaveRequest?.leaveType?.name}
          icon={employeeLeaveRequest?.leaveType?.emojiCode}
          isResponsive={true}
          chipStyles={{
            alignSelf: "center",
            [`@media (max-width: 81.25rem)`]: {
              marginLeft: "2rem"
            }
          }}
          isTruncated={!theme.breakpoints.up("xl")}
        />
      ),
      duration: (
        <BasicChip
          label={getLeaveRequestState(
            employeeLeaveRequest.leaveState,
            translateText
          )}
        />
      ),
      reviewer: employeeLeaveRequest.reviewer ? (
        <AvatarChip
          firstName={employeeLeaveRequest?.reviewer?.firstName ?? ""}
          lastName={employeeLeaveRequest?.reviewer?.lastName ?? ""}
          avatarUrl={employeeLeaveRequest?.reviewer?.authPic ?? ""}
          isResponsiveLayout
          chipStyles={{
            maxWidth: "15.625rem"
          }}
        />
      ) : (
        <IconChip
          label={LeaveRequestStates.PENDING}
          icon={<Icon name={IconName.PENDING_STATUS_ICON} />}
          isResponsive={true}
          isTruncated={false}
          mediumScreenWidth={1024}
        />
      )
    }));
  };

  return (
    <div className="pt-2">
      <TableView
        className="body2"
        tableName={TableNames.ON_LEAVE_MODAL}
        ariaLabel={{ regionAriaLabel: translateAria(["tableRegion"]) }}
        headers={tableHeaders}
        rows={transformToTableRows()}
        emptyState={{ title: translateText(["allAvailable"]) }}
        onRowClick={handleRowClick}
      />
    </div>
  );
};

export default OnLeaveModal;
