import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  AccrualFrequency,
  AccrualTiming,
  FirstAccrualType,
  LeaveLawType
} from "~community/leave/types/LeavePolicyTypes";

interface LeavePolicyOption {
  id: string;
  label: string;
  value: string;
}

interface LeavePolicyOptions {
  lawOptions: LeavePolicyOption[];
  accrualFrequencyOptions: LeavePolicyOption[];
  firstAccrualOptions: LeavePolicyOption[];
  receiveAccruedTimeOptions: LeavePolicyOption[];
}

const useLeavePolicyOptions = (): LeavePolicyOptions => {
  const translateOptions = useTranslator(
    "leaveModule",
    "leavePolicies",
    "createPolicy",
    "options"
  );

  const lawOptions = [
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

  const accrualFrequencyOptions = [
    {
      id: "daily",
      label: translateOptions(["accrualFrequency", "daily"]),
      value: AccrualFrequency.DAILY
    },
    {
      id: "weekly",
      label: translateOptions(["accrualFrequency", "weekly"]),
      value: AccrualFrequency.WEEKLY
    },
    {
      id: "every-other-week",
      label: translateOptions(["accrualFrequency", "everyOtherWeek"]),
      value: AccrualFrequency.EVERY_OTHER_WEEK
    },
    {
      id: "twice-a-month",
      label: translateOptions(["accrualFrequency", "twiceAMonth"]),
      value: AccrualFrequency.TWICE_A_MONTH
    },
    {
      id: "monthly",
      label: translateOptions(["accrualFrequency", "monthly"]),
      value: AccrualFrequency.MONTHLY
    },
    {
      id: "quarterly",
      label: translateOptions(["accrualFrequency", "quarterly"]),
      value: AccrualFrequency.QUARTERLY
    },
    {
      id: "twice-a-year",
      label: translateOptions(["accrualFrequency", "twiceAYear"]),
      value: AccrualFrequency.TWICE_A_YEAR
    },
    {
      id: "yearly",
      label: translateOptions(["accrualFrequency", "yearly"]),
      value: AccrualFrequency.YEARLY
    },
    {
      id: "on-anniversary",
      label: translateOptions(["accrualFrequency", "onAnniversary"]),
      value: AccrualFrequency.ON_ANNIVERSARY
    }
  ];

  const firstAccrualOptions = [
    {
      id: "prorated",
      label: translateOptions(["firstAccrual", "prorated"]),
      value: FirstAccrualType.PRORATED
    },
    {
      id: "full",
      label: translateOptions(["firstAccrual", "full"]),
      value: FirstAccrualType.FULL
    }
  ];

  const receiveAccruedTimeOptions = [
    {
      id: "start-of-period",
      label: translateOptions(["receiveAccruedTime", "startOfPeriod"]),
      value: AccrualTiming.PERIOD_START
    },
    {
      id: "end-of-period",
      label: translateOptions(["receiveAccruedTime", "endOfPeriod"]),
      value: AccrualTiming.PERIOD_END
    }
  ];

  return {
    lawOptions,
    accrualFrequencyOptions,
    firstAccrualOptions,
    receiveAccruedTimeOptions
  };
};

export default useLeavePolicyOptions;
