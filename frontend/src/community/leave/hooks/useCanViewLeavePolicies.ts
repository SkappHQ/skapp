import useSessionData from "~community/common/hooks/useSessionData";

const useCanViewLeavePolicies = (): boolean => {
  const { isSuperAdmin, isLeaveAdmin, isPeopleAdmin, isLeaveModuleEnabled } =
    useSessionData();

  return Boolean(
    isLeaveModuleEnabled && (isSuperAdmin || isLeaveAdmin || isPeopleAdmin)
  );
};

export default useCanViewLeavePolicies;
