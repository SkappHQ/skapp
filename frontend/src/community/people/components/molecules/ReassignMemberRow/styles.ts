import { StyleProps } from "~community/common/types/CommonTypes";

const styles = (): StyleProps => ({
  member: {
    minWidth: 0
  },
  memberName: {
    color: "common.black",
    fontSize: "1rem",
    ml: "0.75rem",
    mr: "1.5rem",
    overflow: "hidden",
    textOverflow: "ellipsis",
    whiteSpace: "nowrap"
  },
  jobTitle: {
    maxWidth: "6.25rem"
  },
  btnWrapper: {
    display: "flex",
    justifyContent: "flex-end"
  },
  dropDownBtn: {
    p: "0.625rem 1rem",
    lineHeight: "1rem",
    fontSize: "0.875rem"
  },
  popper: {
    maxHeight: "10.5rem",
    overflow: "auto"
  }
});

export default styles;
