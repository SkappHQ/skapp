import { InfoTipBanner } from "@skapp/skapp-ui";
import { FC } from "react";

import TableView from "~community/common/components/organisms/TableView/TableView";
import type {
  GridHeader,
  GridRow
} from "~community/common/components/organisms/TableView/types";
import { TableNames } from "~community/common/enums/Table";
import { useTranslator } from "~community/common/hooks/useTranslator";
import {
  SRI_LANKA_ACCRUAL_DAYS,
  SRI_LANKA_JOIN_QUARTER_DAYS,
  SRI_LANKA_JOIN_QUARTER_LABEL_KEYS
} from "~community/leave/constants/leavePolicyConstants";

const SriLankaEntitlementSchedule: FC = () => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicies",
    "createPolicy",
    "entitlementSetup",
    "entitlementSchedule"
  );

  const headers: GridHeader[] = [
    { id: "serviceYear", label: translateText(["columns", "serviceYear"]) },
    { id: "joinedBetween", label: translateText(["columns", "joinedBetween"]) },
    { id: "days", label: translateText(["columns", "days"]) },
    { id: "creditedOn", label: translateText(["columns", "creditedOn"]) }
  ];

  const toCell = (text: string) => (
    <span className="body2 text-black">{text}</span>
  );

  const rows: GridRow[] = [
    {
      id: 0,
      serviceYear: toCell(translateText(["rows", "yearOneJoining"])),
      joinedBetween: toCell(translateText(["rows", "anyDate"])),
      days: toCell("0"),
      creditedOn: toCell("-")
    },
    ...SRI_LANKA_JOIN_QUARTER_DAYS.map((days, index) => ({
      id: index + 1,
      serviceYear: toCell(translateText(["rows", "yearTwo"])),
      joinedBetween: toCell(
        translateText(["rows", SRI_LANKA_JOIN_QUARTER_LABEL_KEYS[index]])
      ),
      days: toCell(String(days)),
      creditedOn: toCell(translateText(["rows", "creditedOnYearTwo"]))
    })),
    {
      id: SRI_LANKA_JOIN_QUARTER_DAYS.length + 1,
      serviceYear: toCell(translateText(["rows", "yearThreeOnwards"])),
      joinedBetween: toCell(translateText(["rows", "anyDate"])),
      days: toCell(String(SRI_LANKA_ACCRUAL_DAYS)),
      creditedOn: toCell(translateText(["rows", "creditedOnYearly"]))
    }
  ];

  return (
    <div className="flex max-w-3xl flex-col gap-4">
      <InfoTipBanner status="info" description={translateText(["info"])} />
      <TableView
        tableName={TableNames.SRI_LANKA_ENTITLEMENT_SCHEDULE}
        ariaLabel={{
          regionAriaLabel: translateText(["title"])
        }}
        headers={headers}
        rows={rows}
      />
      <p className="body2 text-secondary-text">{translateText(["example"])}</p>
    </div>
  );
};

export default SriLankaEntitlementSchedule;
