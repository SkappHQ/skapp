import { useRouter } from "next/router";

import ContentLayout from "~community/common/components/templates/ContentLayout/ContentLayout";
import ROUTES from "~community/common/constants/routes";
import { useTranslator } from "~community/common/hooks/useTranslator";
import { usePeopleStore } from "~community/people/store/store";

import DirectoryEditSectionWrapper from "../../organisms/DirectoryEditSectionWrapper/DirectoryEditSectionWrapper";

const PeopleDirectoryEdit = () => {
  const router = useRouter();
  const { id } = router.query;
  const translateText = useTranslator("peopleModule");
  const { isPendingInvitationListOpen } = usePeopleStore((state) => state);

  const handleBackClick = () =>
    router.push(
      isPendingInvitationListOpen
        ? ROUTES.PEOPLE.PENDING
        : ROUTES.PEOPLE.DIRECTORY
    );

  return (
    <ContentLayout
      breadcrumbs={[
        {
          label: translateText(["dashboard.people"])
        },
        {
          label: translateText(["peoples.title"]),
          onClick: () => router.push(ROUTES.PEOPLE.DIRECTORY)
        },
        {
          label: translateText(["breadcrumbs.editEmployeeProfile"])
        }
      ]}
      pageHead={translateText(["editAllInfo.tabTitle"])}
      title={translateText(["editAllInfo.title"])}
      isBackButtonVisible
      onBackClick={handleBackClick}
      isDividerVisible={false}
      isTitleHidden={true}
    >
      <DirectoryEditSectionWrapper employeeId={Number(id)} />
    </ContentLayout>
  );
};

export default PeopleDirectoryEdit;
