import { Role } from "~community/people/enums/PeopleEnums";

export const getRoleLabel = (role: Role): string => {
  return role
    .split("_")
    .slice(1)
    .map((word) => word.charAt(0) + word.slice(1).toLowerCase())
    .join(" ");
};
