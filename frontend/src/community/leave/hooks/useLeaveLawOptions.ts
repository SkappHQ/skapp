import { useTranslator } from "~community/common/hooks/useTranslator";
import { LeaveLawType } from "~community/leave/types/LeavePolicyTypes";

interface LeaveLawOption {
  id: string;
  label: string;
  value: LeaveLawType;
}

const useLeaveLawOptions = (): LeaveLawOption[] => {
  const translateOptions = useTranslator(
    "leaveModule",
    "leavePolicies",
    "createPolicy",
    "options"
  );

  return [
    {
      id: "none",
      label: translateOptions(["law", "none"]),
      value: LeaveLawType.NONE
    },
    {
      id: "sri-lanka-shop-and-office-employees-act",
      label: translateOptions(["law", "sriLankaShopAndOfficeEmployeesAct"]),
      value: LeaveLawType.SRI_LANKA_SHOP_AND_OFFICE_EMPLOYEES_ACT
    }
  ];
};

export default useLeaveLawOptions;
