import { HideIcon, InputField } from "@rootcodelabs/skapp-ui";
import { ChangeEvent, FocusEvent, useState } from "react";

import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";

interface Props {
  id: string;
  name: string;
  label: string;
  placeholder: string;
  value: string;
  errorMessage?: string;
  autoComplete: "current-password" | "new-password";
  autoFocus?: boolean;
  onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  onBlur?: (event: FocusEvent<HTMLInputElement>) => void;
}

/** Password input, masked by default, with a show/hide toggle. */
const PasswordField = ({
  id,
  name,
  label,
  placeholder,
  value,
  errorMessage,
  autoComplete,
  autoFocus,
  onChange,
  onBlur
}: Props) => {
  const translateText = useAuthV2Translator("common");

  const [isVisible, setIsVisible] = useState(false);

  const toggle = (
    <button
      type="button"
      onClick={() => setIsVisible((visible) => !visible)}
      aria-label={translateText([isVisible ? "hidePassword" : "showPassword"])}
      aria-pressed={isVisible}
      aria-controls={id}
      className="focus-visible:outline-primary-text flex size-6 cursor-pointer items-center justify-center rounded focus-visible:outline-2"
    >
      {isVisible ? (
        <HideIcon />
      ) : (
        <img src="/onboarding/eye.svg" alt="" width={24} height={24} />
      )}
    </button>
  );

  return (
    <InputField
      id={id}
      name={name}
      type={isVisible ? "text" : "password"}
      label={label}
      placeholder={placeholder}
      value={value}
      required
      fullWidth
      autoFocus={autoFocus}
      autoComplete={autoComplete}
      state={errorMessage ? "error" : "default"}
      errorMessage={errorMessage}
      rightIcon={toggle}
      onChange={onChange}
      onBlur={onBlur}
    />
  );
};

export default PasswordField;
