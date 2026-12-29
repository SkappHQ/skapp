import { Avatar, SxProps, Theme, useTheme } from "@mui/material";
import { FC, useEffect, useState } from "react";

import { useGetUploadedImage } from "~community/common/api/FileHandleApi";
import StyledTooltip from "~community/common/components/atoms/Tooltip/StyledTooltip";
import { appModes } from "~community/common/constants/configs";
import { FileTypes } from "~community/common/enums/CommonEnums";
import { LeaveStates } from "~community/common/types/CommonTypes";
import { concatStrings, mergeSx } from "~community/common/utils/commonUtil";
import { useGetEnvironment } from "~enterprise/common/hooks/useGetEnvironment";
import useS3Download from "~enterprise/common/hooks/useS3Download";

import DefaultAvatar from "../../atoms/DefaultAvatar/DefaultAvatar";
import styles from "./styles";

interface Props {
  index: number;
  firstName: string | undefined;
  lastName: string | undefined;
  image: string | null;
  hasStyledBadge: boolean;
  leaveState: LeaveStates | undefined;
  avatarStyles?: SxProps<Theme>;
  isTooltipEnabled: boolean;
}
const AvatarGroupAvatar: FC<Props> = ({
  index,
  firstName,
  lastName,
  image,
  hasStyledBadge,
  leaveState,
  avatarStyles,
  isTooltipEnabled
}) => {
  const theme: Theme = useTheme();
  const classes = styles(theme);

  const environment = useGetEnvironment();

  const { s3FileUrls, downloadS3File } = useS3Download();

  const [profileImage, setProfileImage] = useState<string | null>(null);

  const { data: logoUrl } = useGetUploadedImage(
    FileTypes.USER_IMAGE,
    image,
    true,
    environment !== appModes.ENTERPRISE
  );

  useEffect(() => {
    if (environment === appModes.COMMUNITY) {
      if (logoUrl) setProfileImage(logoUrl);
      else if (image) setProfileImage(image);
    } else if (environment === appModes.ENTERPRISE && image !== null) {
      setProfileImage(s3FileUrls[image]);
    }
  }, [logoUrl, image, s3FileUrls, environment]);

  useEffect(() => {
    if (!image) return;

    if (!s3FileUrls[image]) {
      downloadS3File({ filePath: image, isProfilePic: true });
    }
  }, [image]);

  const fullName = concatStrings([firstName ?? "", lastName ?? ""]).trim();

  const avatar = (
    <Avatar
      key={index.toString()}
      data-cy="avatar"
      alt={fullName}
      src={profileImage ?? ""}
      sx={mergeSx([
        classes.avatar,
        hasStyledBadge || leaveState === LeaveStates.FULL_DAY
          ? classes.avatarHasStyledBadge
          : {},
        leaveState === LeaveStates.MORNING ? classes.morningHalfDay : {},
        leaveState === LeaveStates.EVENING ? classes.eveningHalfDay : {},
        avatarStyles
      ])}
    >
      {!image && (
        <DefaultAvatar
          firstName={firstName ?? ""}
          lastName={lastName ?? ""}
          containerStyles={{
            ...classes.defaultAvatar,
            ...(hasStyledBadge ? classes.defaultAvatarHasStyledBadge : {})
          }}
          typographyStyles={classes.defaultAvatarTypography}
        />
      )}
    </Avatar>
  );

  if (!isTooltipEnabled) return avatar;

  return (
    <StyledTooltip arrow title={fullName}>
      {avatar}
    </StyledTooltip>
  );
};

export default AvatarGroupAvatar;
