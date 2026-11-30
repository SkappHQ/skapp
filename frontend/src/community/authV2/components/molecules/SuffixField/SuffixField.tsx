import { Tooltip } from "@rootcodelabs/skapp-ui";
import { ChangeEvent, FocusEvent, ReactNode, useId } from "react";

import { DOMAIN_SUFFIX } from "~community/authV2/constants/authV2Constants";

interface Props {
  id?: string;
  name: string;
  label: string;
  placeholder: string;
  value: string;
  autoFocus?: boolean;
  hasError?: boolean;
  maxLength?: number;
  tooltipContent?: string;
  tooltipAriaLabel?: string;
  /** Status under the input. */
  status?: ReactNode;
  /** Height class kept for the status even when empty, so nothing shifts. */
  reservedStatusHeight?: string;
  onChange: (event: ChangeEvent<HTMLInputElement>) => void;
  onBlur?: (event: FocusEvent<HTMLInputElement>) => void;
}

/**
 * Text input with a fixed ".skapp.com" suffix, used for the workspace and the
 * company domain. Visually matches the shared InputField.
 */
const SuffixField = ({
  id,
  name,
  label,
  placeholder,
  value,
  autoFocus,
  hasError = false,
  maxLength,
  tooltipContent,
  tooltipAriaLabel,
  status,
  reservedStatusHeight,
  onChange,
  onBlur
}: Props) => {
  const generatedId = useId();
  const inputId = id ?? generatedId;
  const statusId = `${inputId}-status`;

  return (
    <div className="flex w-full flex-col gap-1">
      <div className="flex w-full items-center justify-between">
        <label htmlFor={inputId} className="subtitle1 text-black">
          {label}
          <span className="text-semantic-red-accent ml-1" aria-hidden="true">
            *
          </span>
        </label>
        {tooltipContent && (
          <Tooltip content={tooltipContent} position="top">
            <button
              type="button"
              aria-label={tooltipAriaLabel}
              className="focus-visible:outline-primary-text flex size-[1.125rem] cursor-pointer items-center justify-center rounded focus-visible:outline-2"
            >
              <img src="/onboarding/info.svg" alt="" width={18} height={18} />
            </button>
          </Tooltip>
        )}
      </div>
      <div
        className={`bg-tertiary-background flex w-full items-center rounded-lg border px-3 transition-colors focus-within:border-primary-accent ${
          hasError
            ? "border-semantic-red-accent bg-semantic-red-background"
            : "border-transparent"
        }`}
      >
        <input
          id={inputId}
          name={name}
          type="text"
          value={value}
          placeholder={placeholder}
          autoFocus={autoFocus}
          autoComplete="off"
          autoCapitalize="none"
          spellCheck={false}
          required
          aria-required="true"
          maxLength={maxLength}
          aria-invalid={hasError || undefined}
          aria-describedby={
            status || reservedStatusHeight ? statusId : undefined
          }
          onChange={onChange}
          onBlur={onBlur}
          className="body1 placeholder:text-tertiary-text min-w-0 flex-1 truncate bg-transparent px-1 py-3 leading-6 tracking-wide text-black outline-none"
        />
        <span className="body2 text-secondary-text shrink-0" aria-hidden="true">
          {DOMAIN_SUFFIX}
        </span>
      </div>
      {(status || reservedStatusHeight) && (
        <div
          id={statusId}
          className={reservedStatusHeight ?? "min-h-5"}
          role="status"
          aria-live="polite"
        >
          {status}
        </div>
      )}
    </div>
  );
};

export default SuffixField;
