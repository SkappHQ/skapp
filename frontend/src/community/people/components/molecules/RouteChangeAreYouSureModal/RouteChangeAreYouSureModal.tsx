import { ArrowRightIcon, CloseIcon, SmallModal } from "@skapp/skapp-ui";
import { useRouter } from "next/router";
import React, { useEffect, useRef, useState } from "react";

import { useTranslator } from "~community/common/hooks/useTranslator";
import useFormChangeDetector from "~community/people/hooks/useFormChangeDetector";

const RouteChangeAreYouSureModal: React.FC = () => {
  const [isAreYouSureModalOpen, setIsAreYouSureModalOpen] = useState(false);
  const allowRouteChangeRef = useRef<boolean>(false);
  const targetRouteRef = useRef<string>("");

  const router = useRouter();

  const translateText = useTranslator(
    "peopleModule",
    "addResource",
    "commonText"
  );
  const translateCommon = useTranslator(
    "commonComponents",
    "userPromptModal",
    "unsavedChangesModal"
  );
  const translateAria = useTranslator(
    "peopleAria",
    "addResource",
    "unsavedChangesModal"
  );
  const { hasChanged } = useFormChangeDetector();

  const handleBeforeUnload = (e: BeforeUnloadEvent) => {
    if (hasChanged) {
      e.preventDefault();
      return "";
    }
  };

  const handleRouteChange = (url: string) => {
    if (allowRouteChangeRef.current) return;
    targetRouteRef.current = url;
    if (hasChanged && !isAreYouSureModalOpen) {
      setIsAreYouSureModalOpen(true);
      router.events.emit("routeChangeError");
      throw "routeChange aborted";
    }
  };

  useEffect(() => {
    router.events.on("routeChangeStart", handleRouteChange);
    window.addEventListener("beforeunload", handleBeforeUnload);
    return () => {
      router.events.off("routeChangeStart", handleRouteChange);
      window.removeEventListener("beforeunload", handleBeforeUnload);
    };
  }, [handleRouteChange, handleBeforeUnload]);

  const handleModalResume = () => {
    setIsAreYouSureModalOpen(false);
  };

  const handleModalLeave = async () => {
    setIsAreYouSureModalOpen(false);
    allowRouteChangeRef.current = true;
    const targetRoute = targetRouteRef.current;
    await router.push(targetRoute);
  };

  return (
    <SmallModal
      isOpen={isAreYouSureModalOpen}
      onClose={handleModalResume}
      modalHeader={translateText(["unsavedChangesModalTitle"])}
      role="alertdialog"
      closeButtonAriaLabel={translateAria(["closeButton"])}
      content={
        <p className="body1 text-black">{translateCommon(["description"])}</p>
      }
      buttons={{
        buttonLeft: {
          variant: "tertiary",
          onClick: handleModalLeave,
          icon: <CloseIcon />,
          iconPosition: "end",
          children: translateCommon(["leaveAnywayBtn"])
        },
        buttonRight: {
          variant: "primary",
          onClick: handleModalResume,
          icon: <ArrowRightIcon />,
          iconPosition: "end",
          children: translateCommon(["resumeTaskBtn"])
        }
      }}
    />
  );
};

export default RouteChangeAreYouSureModal;
