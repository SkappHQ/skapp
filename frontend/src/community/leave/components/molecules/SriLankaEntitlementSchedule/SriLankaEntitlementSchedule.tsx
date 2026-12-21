import { GridHeader, GridRow, InfoTipBanner, TableV2 } from "@skapp/skapp-ui";
import { FC } from "react";

import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  SRI_LANKA_ACCRUAL_DAYS,
  SRI_LANKA_JOIN_QUARTER_DAYS
} from "~community/leave/constants/leavePolicyConstants";

const JOIN_QUARTER_LABEL_KEYS = [
  "joinedJanMar",
  "joinedAprJun",
  "joinedJulSep",
  "joinedOctDec"
];

const SriLankaEntitlementSchedule: FC = () => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "createPolicy",
    "entitlementSetup"
  );

  const headers: GridHeader[] = [
    { id: "serviceYear", label: translateText(["colServiceYear"]) },
    { id: "joinedBetween", label: translateText(["colJoinedBetween"]) },
    { id: "days", label: translateText(["colDays"]) },
    { id: "creditedOn", label: translateText(["colCreditedOn"]) }
  ];

  const toCell = (text: string) => (
    <span className="body2 text-black">{text}</span>
  );

  const rows: GridRow[] = [
    {
      id: 0,
      serviceYear: toCell(translateText(["yearOneJoining"])),
      joinedBetween: toCell(translateText(["anyDate"])),
      days: toCell("0"),
      creditedOn: toCell("-")
    },
    ...SRI_LANKA_JOIN_QUARTER_DAYS.map((days, index) => ({
      id: index + 1,
      serviceYear: toCell(translateText(["yearTwo"])),
      joinedBetween: toCell(translateText([JOIN_QUARTER_LABEL_KEYS[index]])),
      days: toCell(String(days)),
      creditedOn: toCell(translateText(["creditedOnYearTwo"]))
    })),
    {
      id: SRI_LANKA_JOIN_QUARTER_DAYS.length + 1,
      serviceYear: toCell(translateText(["yearThreeOnwards"])),
      joinedBetween: toCell(translateText(["anyDate"])),
      days: toCell(String(SRI_LANKA_ACCRUAL_DAYS)),
      creditedOn: toCell(translateText(["creditedOnYearly"]))
    }
  ];

  return (
    <div className="flex max-w-3xl flex-col gap-4">
      <InfoTipBanner
        status="info"
        description={translateText(["entitlementScheduleInfo"])}
      />
      <TableV2
        tableName={TableNames.SRI_LANKA_ENTITLEMENT_SCHEDULE}
        ariaLabel={{
          regionAriaLabel: translateText(["entitlementScheduleTitle"])
        }}
        headers={headers}
        rows={rows}
      />
      <p className="body2 text-secondary-text">
        {translateText(["entitlementScheduleExample"])}
      </p>
    </div>
  );
};

export default SriLankaEntitlementSchedule;
