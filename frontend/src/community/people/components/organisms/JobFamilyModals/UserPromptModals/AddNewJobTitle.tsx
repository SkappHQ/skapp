import UserPromptModal from "~community/common/components/molecules/UserPromptModal/UserPromptModal";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { IconName } from "~community/common/types/IconTypes";
import { usePeopleStore } from "~community/people/store/store";
import { handleJobFamilyFormBackBtnClick } from "~community/people/utils/jobFamilyUtils/modalControllerUtils";

const AddNewJobTitle = () => {
  const translateText = useTranslator("peopleModule", "jobFamily");

  const { currentEditingJobFamily, setJobFamilyModalType } = usePeopleStore(
    (state) => state
  );

  return (
    <UserPromptModal
      description={translateText(["addNewTitleModalDescription"])}
      primaryBtn={{
        label: translateText(["okayBtnText"]),
        onClick: () =>
          handleJobFamilyFormBackBtnClick(
            currentEditingJobFamily,
            setJobFamilyModalType
          ),
        endIcon: IconName.RIGHT_ARROW_ICON
      }}
    />
  );
};

export default AddNewJobTitle;
