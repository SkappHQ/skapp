import { CloseIcon } from "@skapp/skapp-ui";
import { ChangeEvent, FC, ReactNode, useState } from "react";

import EmployeeAvatarChip from "~community/common/components/atoms/EmployeeAvatarChip/EmployeeAvatarChip";
import SearchableDropdown, {
  SearchableDropdownItem
} from "~community/common/components/molecules/SearchableDropdown/SearchableDropdown";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { EmployeeAvatarData } from "~community/common/types/CommonTypes";
import SupervisorReassignmentTeamName from "~community/people/components/molecules/SupervisorReassignmentTeamName/SupervisorReassignmentTeamName";
import {
  AllEmployeeDataType,
  EmployeeDataTeamType
} from "~community/people/types/PeopleTypes";

type SectionItem = AllEmployeeDataType | EmployeeDataTeamType;

interface SupervisorReassignmentModalSectionProps {
  title: string;
  items: SectionItem[];
  isTeamSection: boolean;
  assignments: Record<number, EmployeeAvatarData>;
  getItems: (entityId: number) => SearchableDropdownItem[];
  onSearch: (term: string, entityId: number) => void;
  onSelect: (entityId: number, selectedId: string) => void;
  onRemove: (entityId: number) => void;
}

const SupervisorReassignmentModalSection: FC<
  SupervisorReassignmentModalSectionProps
> = ({
  title,
  items,
  isTeamSection,
  assignments,
  getItems,
  onSearch,
  onSelect,
  onRemove
}) => {
  const [searchValues, setSearchValues] = useState<Record<number, string>>({});
  const translateText = useTranslator("peopleModule", "supervisorReassignment");
  const removeButtonAriaLabel = translateText(["removeAssignment"]);
  const placeholderText = translateText(["selectSupervisorPlaceholder"]);

  const handleInputChange = (
    entityId: number,
    e: ChangeEvent<HTMLInputElement>
  ) => {
    const term = e.target.value;
    setSearchValues({ [entityId]: term });
    onSearch(term, entityId);
  };

  const handleItemSelect = (entityId: number, item: SearchableDropdownItem) => {
    setSearchValues((prev) => ({ ...prev, [entityId]: "" }));
    onSelect(entityId, item.id);
  };

  const handleDropdownClose = (entityId: number) => {
    setSearchValues((prev) => ({ ...prev, [entityId]: "" }));
    onSearch("", entityId);
  };

  return (
    <div className="flex flex-col gap-3">
      <p className="subtitle2">{title}</p>
      <div className="flex flex-col gap-3">
        {items.map((item) => {
          let id: number;
          let nameRow: ReactNode;

          if (isTeamSection) {
            const team = item as EmployeeDataTeamType;
            id = team.teamId;
            nameRow = (
              <SupervisorReassignmentTeamName teamName={team.teamName} />
            );
          } else {
            const employee = item as AllEmployeeDataType;
            id = employee.employeeId;
            nameRow = <EmployeeAvatarChip employee={employee} />;
          }

          const assigned = assignments[id];

          return (
            <div
              key={id}
              className="flex flex-row items-center justify-between gap-3 min-h-10.25"
            >
              <div className="flex-1 min-w-0">{nameRow}</div>
              <div className="w-76 shrink-0">
                {!assigned ? (
                  <SearchableDropdown
                    id={`supervisor-reassignment-${id}`}
                    items={getItems(id)}
                    onSelect={(item) => handleItemSelect(id, item)}
                    value={searchValues[id] ?? ""}
                    onChange={(e) => handleInputChange(id, e)}
                    placeholder={placeholderText}
                    variant="sm"
                    positionStrategy="fixed"
                    onClose={() => handleDropdownClose(id)}
                    emptyMessage={translateText(["noEmployeesFound"])}
                  />
                ) : (
                  <div className="flex h-10.25 items-center justify-between gap-2 rounded-lg bg-tertiary-background pl-1 pr-3">
                    <EmployeeAvatarChip
                      employee={assigned}
                      className="min-w-0"
                      idPrefix={`supervisor-reassignment-${id}-avatar`}
                      isAvatarHidden
                    />
                    <button
                      type="button"
                      onClick={() => onRemove(id)}
                      aria-label={removeButtonAriaLabel}
                      className="flex shrink-0 items-center justify-center cursor-pointer"
                    >
                      <CloseIcon className="w-4 h-4" />
                    </button>
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default SupervisorReassignmentModalSection;
