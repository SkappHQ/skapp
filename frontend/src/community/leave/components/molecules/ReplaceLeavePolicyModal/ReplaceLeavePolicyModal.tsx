import { CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  isOpen: boolean;
  employeeName: string;
  leaveType: string;
  isPending: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}

const ReplaceLeavePolicyModal: FC<Props> = ({
  isOpen,
  employeeName,
  leaveType,
  isPending,
  onCancel,
  onConfirm
}) => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicyAssignment",
    "replacePolicyModal"
  );

  const handleClose = (): void => {
    if (isPending) {
      return;
    }
    onCancel();
  };

  return (
    <SmallModal
      isOpen={isOpen}
      onClose={handleClose}
      modalHeader={translateText(["title"])}
      content={
        <p className="body1 text-black">
          {translateText(["description"], { employeeName, leaveType })}
        </p>
      }
      buttons={{
        buttonLeft: {
          variant: "tertiary",
          onClick: onCancel,
          disabled: isPending,
          icon: <CloseIcon />,
          iconPosition: "end",
          children: translateText(["cancelBtnTxt"])
        },
        buttonRight: {
          variant: "error",
          onClick: onConfirm,
          disabled: isPending,
          isLoading: isPending,
          children: translateText(["replaceBtnTxt"])
        }
      }}
    />
  );
};

export default ReplaceLeavePolicyModal;
