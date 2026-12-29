import { useShallow } from "zustand/react/shallow";

import AreYouSureModal from "~community/common/components/molecules/AreYouSureModal/AreYouSureModal";
import { JobFamilyActionModalEnums } from "~community/people/enums/JobFamilyEnums";
import { usePeopleStore } from "~community/people/store/store";
import { handleUnsavedChangesBackBtnClick } from "~community/people/utils/jobFamilyUtils/modalControllerUtils";
import { useCommonEnterpriseStore } from "~enterprise/common/store/commonStore";

const UnsavedChangesModal = () => {
  const { jobFamilyModalType, setJobFamilyModalType, currentEditingJobFamily } =
    usePeopleStore(
      useShallow((state) => ({
        jobFamilyModalType: state.jobFamilyModalType,
        setJobFamilyModalType: state.setJobFamilyModalType,
        currentEditingJobFamily: state.currentEditingJobFamily
      }))
    );

  const { stopAllOngoingQuickSetup } = useCommonEnterpriseStore(
    useShallow((state) => ({
      stopAllOngoingQuickSetup: state.stopAllOngoingQuickSetup
    }))
  );

  const handleCancelBtnClick = (): void => {
    handleUnsavedChangesBackBtnClick(
      jobFamilyModalType,
      currentEditingJobFamily,
      setJobFamilyModalType
    );
  };

  const handleSubmitBtnClick = () => {
    setJobFamilyModalType(JobFamilyActionModalEnums.NONE);
    stopAllOngoingQuickSetup();
  };

  return (
    <AreYouSureModal
      onPrimaryBtnClick={handleCancelBtnClick}
      onSecondaryBtnClick={handleSubmitBtnClick}
    />
  );
};

export default UnsavedChangesModal;
