import { Chip } from "@rootcodelabs/skapp-ui";

import { DomainAvailability } from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";

interface Props {
  status: DomainAvailability;
  domain: string;
  suggestions: string[];
  /** Format or required error from validation, shown instead of availability. */
  validationError?: string;
  onSelectSuggestion: (domain: string) => void;
}

/** One-line availability status with up to two suggestion chips when taken. */
const DomainStatus = ({
  status,
  domain,
  suggestions,
  validationError,
  onSelectSuggestion
}: Props) => {
  const translateText = useAuthV2Translator("organization");

  if (validationError) {
    return <p className="body3 text-semantic-red-accent">{validationError}</p>;
  }

  switch (status) {
    case DomainAvailability.CHECKING:
      return (
        <p className="body3 text-secondary-text">
          {translateText(["checking"])}
        </p>
      );
    case DomainAvailability.AVAILABLE:
      return (
        <p className="body3 text-semantic-green-text">
          {translateText(["available"], { domain })}
        </p>
      );
    case DomainAvailability.TAKEN:
      return (
        <div className="flex flex-col gap-1">
          <p className="body3 text-semantic-red-accent">
            {translateText(["taken"])}
          </p>
          <div className="flex gap-2">
            {suggestions.map((suggestion) => (
              <Chip
                key={suggestion}
                size="sm"
                label={suggestion}
                onClick={() => onSelectSuggestion(suggestion)}
              />
            ))}
          </div>
        </div>
      );
    default:
      return null;
  }
};

export default DomainStatus;
