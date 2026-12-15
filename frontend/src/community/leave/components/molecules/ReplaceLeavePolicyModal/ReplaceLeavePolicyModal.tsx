import { CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { FC } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";

interface Props {
  isOpen: boolean;
  description: string;
  isPending: boolean;
  onCancel: () => void;
  onConfirm: () => void;
}

const ReplaceLeavePolicyModal: FC<Props> = ({
  isOpen,
  description,
  isPending,
  onCancel,
  onConfirm
}) => {
  const translateText = useTranslator(
    "leaveModule",
    "leavePolicyAssignment",
    "replacePolicyModal"
  );

  return (
    <SmallModal
      isOpen={isOpen}
      onClose={onCancel}
      modalHeader={translateText(["title"])}
      content={<p className="body1 text-black">{description}</p>}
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
