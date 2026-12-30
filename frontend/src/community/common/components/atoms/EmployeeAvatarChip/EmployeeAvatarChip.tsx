import { AvatarChip, AvatarSize } from "@skapp/skapp-ui";
import { FC } from "react";

import useGetImageUrl from "~community/common/hooks/useGetImageUrl";
import { EmployeeAvatarData } from "~community/common/types/CommonTypes";
import { getEmployeeAvatarName } from "~community/common/utils/commonUtil";

export interface EmployeeAvatarChipProps {
  employee: EmployeeAvatarData;
  className?: string;
  size?: AvatarSize;
  idPrefix?: string;
  isAvatarHidden?: boolean;
}

const EmployeeAvatarChip: FC<EmployeeAvatarChipProps> = ({
  employee,
  className,
  size = "sm",
  idPrefix = "avatar",
  isAvatarHidden = false
}) => {
  const imageUrl = useGetImageUrl([employee.authPic ?? ""])[0];
  const employeeName = getEmployeeAvatarName(employee);

  return (
    <div className={className}>
      <AvatarChip
        avatarProps={{
          id: `${idPrefix}-${employee.employeeId}`,
          firstName: employee.firstName,
          lastName: employee.lastName,
          src: imageUrl ?? "",
          alt: employeeName,
          size,
          ariaHidden: isAvatarHidden
        }}
        label={employeeName}
      />
    </div>
  );
};

export default EmployeeAvatarChip;
