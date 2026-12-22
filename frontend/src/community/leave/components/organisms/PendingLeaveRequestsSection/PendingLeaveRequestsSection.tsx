import { Box, Stack } from "@mui/material";
import { ArrowRightIcon, ButtonV2 } from "@skapp/skapp-ui";
import { useRouter } from "next/router";
import { FC } from "react";

import TableSkeleton from "~community/common/components/molecules/Table/TableSkeleton";
import { useTranslator } from "~community/common/hooks/useTranslator";
import PendingLeaveRequestTable from "~community/leave/components/molecules/PendingLeaveRequestTable/PendingLeaveRequestTable";
import PolicyPendingLeaveRequests from "~community/leave/components/molecules/PolicyPendingLeaveRequests/PolicyPendingLeaveRequests";
import { LEAVE_REQUESTS_SKELETON_ROWS } from "~community/leave/constants/stringConstants";
import useLeavePoliciesEnabled from "~community/leave/hooks/useLeavePoliciesEnabled";
import { LEAVE_REQUESTS_URL } from "~community/leave/types/PendingLeaves";

interface Props {
  searchTerm?: string;
}

const PendingLeaveRequestsSection: FC<Props> = ({ searchTerm }) => {
  const translateText = useTranslator("leaveModule", "pendingRequests");
  const router = useRouter();
  const { isLeavePoliciesEnabled, isLoading } = useLeavePoliciesEnabled();

  const handleViewFullListClick = (): void => {
    router.push(LEAVE_REQUESTS_URL);
  };

  if (isLoading) {
    return <TableSkeleton rows={LEAVE_REQUESTS_SKELETON_ROWS} />;
  }

  return (
    <Box>
      {isLeavePoliciesEnabled ? (
        <PolicyPendingLeaveRequests searchTerm={searchTerm} />
      ) : (
        <PendingLeaveRequestTable searchTerm={searchTerm} />
      )}
      <Stack direction="row" justifyContent="flex-end" sx={{ py: 2 }}>
        <ButtonV2
          variant={"tertiary"}
          onClick={handleViewFullListClick}
          size={"md"}
          icon={<ArrowRightIcon />}
          iconPosition="end"
        >
          {translateText(["viewRequestBtn"])}
        </ButtonV2>
      </Stack>
    </Box>
  );
};

export default PendingLeaveRequestsSection;
