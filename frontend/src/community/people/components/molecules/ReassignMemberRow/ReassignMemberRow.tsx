import {
  SelectChangeEvent,
  Stack,
  Theme,
  Typography,
  useTheme
} from "@mui/material";
import { useState } from "react";

import Tooltip from "~community/common/components/atoms/Tooltip/Tooltip";
import AvatarChip from "~community/common/components/molecules/AvatarChip/AvatarChip";
import RoundedSelect from "~community/common/components/molecules/RoundedSelect/RoundedSelect";
import { ZIndexEnums } from "~community/common/enums/CommonEnums";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { EmployeeType } from "~community/people/types/EmployeeTypes";
import { TeamNamesType } from "~community/people/types/TeamTypes";

import styles from "./styles";

interface Props {
  teamMember: EmployeeType;
  transferableTeams: TeamNamesType[];
  setTeamId?: (teamId: number) => void;
}

const ReassignMemberRow = ({
  teamMember,
  transferableTeams,
  setTeamId
}: Props) => {
  const theme: Theme = useTheme();

  const classes = styles();

  const translateText = useTranslator("peopleModule", "teams");

  const [selectedTeam, setSelectedTeam] = useState<TeamNamesType | undefined>();

  const memberName = `${teamMember?.firstName} ${teamMember?.lastName}`;

  const teamOptions = transferableTeams.map((team) => ({
    label: team?.teamName,
    value: team.teamId,
    disabled: false,
    ariaLabel: team?.teamName
  }));

  const handleTeamSelectChange = (event: SelectChangeEvent) => {
    const selectedTeamId = event.target.value;

    const team = transferableTeams.find(
      (team) => team.teamId.toString() === selectedTeamId.toString()
    );

    if (team !== undefined) {
      setSelectedTeam({
        teamId: team?.teamId ?? "",
        teamName: team?.teamName ?? ""
      });

      setTeamId && setTeamId(Number(selectedTeamId));
    }
  };

  return (
    <Stack
      direction="row"
      justifyContent="space-between"
      alignItems="center"
      aria-hidden={true}
    >
      <Tooltip
        title={memberName}
        spanStyles={{ width: "auto", minWidth: 0 }}
        tabIndex={-1}
      >
        <AvatarChip
          firstName={teamMember?.firstName}
          lastName={teamMember?.lastName}
          avatarUrl={teamMember?.avatarUrl}
          chipStyles={classes.avatarChip}
        />
      </Tooltip>
      <Typography
        variant="body2"
        color={theme.palette.primary.dark}
        fontSize="0.75rem"
        lineHeight="1rem"
        whiteSpace="nowrap"
        overflow="hidden"
        textOverflow="ellipsis"
        sx={classes.jobTitle}
      >
        {`${teamMember?.jobLevel?.name ?? ""} ${teamMember?.jobRole?.name ?? ""}`}
      </Typography>
      <RoundedSelect
        id={`${teamMember.firstName}-team-select`}
        onChange={handleTeamSelectChange}
        options={teamOptions}
        value={
          selectedTeam?.teamId.toString() ?? translateText(["notAssigned"])
        }
        customStyles={{
          menuProps: {
            sx: { zIndex: ZIndexEnums.NEWMODAL }
          }
        }}
        accessibility={{
          label: memberName
        }}
        renderValue={(selectedValue) => {
          const team = transferableTeams.find(
            (team) => team.teamId.toString() === selectedValue.toString()
          );

          if (team !== undefined) {
            return team?.teamName;
          }

          return translateText(["notAssigned"]);
        }}
      />
    </Stack>
  );
};

export default ReassignMemberRow;
