import { useAuth } from "~community/auth/providers/AuthProvider";
import ContentLayout from "~community/common/components/templates/ContentLayout/ContentLayout";
import { useTranslator } from "~community/common/hooks/useTranslator";

import AccountSectionWrapper from "../../organisms/AccountSectionWrapper/AccountSectionWrapper";

const PeopleAccount = () => {
  const { user } = useAuth();

  const translateText = useTranslator("peopleModule");

  //  handle go back and route change

  return (
    <ContentLayout
      pageHead={translateText(["editAllInfo", "tabTitle"])}
      title={""}
      isBackButtonVisible
    >
      <>
        <AccountSectionWrapper employeeId={Number(user?.userId)} />
      </>
    </ContentLayout>
  );
};

export default PeopleAccount;
