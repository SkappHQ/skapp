import { ClipboardEvent, KeyboardEvent, useEffect, useRef } from "react";

import {
  VERIFICATION_CODE_LENGTH,
  VERIFICATION_CODE_PATTERN
} from "~community/authV2/constants/authV2Constants";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";

interface Props {
  /** One entry per box; empty strings for unfilled boxes. */
  value: string[];
  hasError: boolean;
  disabled?: boolean;
  errorId?: string;
  /** Bumping this clears focus back to the first box (after a wrong code). */
  resetKey: number;
  onChange: (value: string[]) => void;
  onComplete: (code: string) => void;
}

const sanitize = (raw: string): string[] =>
  raw
    .split("")
    .filter((character) => VERIFICATION_CODE_PATTERN.test(character));

/**
 * Six single-character boxes. Typing advances, Backspace steps back, paste
 * fills from the focused box, and the sixth character submits.
 */
const CodeInput = ({
  value,
  hasError,
  disabled = false,
  errorId,
  resetKey,
  onChange,
  onComplete
}: Props) => {
  const translateText = useAuthV2Translator("verifyEmail");

  const inputRefs = useRef<(HTMLInputElement | null)[]>([]);

  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, [resetKey]);

  const focusBox = (index: number) => {
    const target = Math.max(0, Math.min(index, VERIFICATION_CODE_LENGTH - 1));
    inputRefs.current[target]?.focus();
    inputRefs.current[target]?.select();
  };

  const fillFrom = (startIndex: number, characters: string[]) => {
    if (characters.length === 0) return;

    const next = [...value];
    characters
      .slice(0, VERIFICATION_CODE_LENGTH - startIndex)
      .forEach((character, offset) => {
        next[startIndex + offset] = character;
      });

    onChange(next);

    const nextEmpty = next.findIndex((character) => !character);

    if (nextEmpty === -1) {
      inputRefs.current[VERIFICATION_CODE_LENGTH - 1]?.blur();
      onComplete(next.join(""));
      return;
    }

    focusBox(Math.min(startIndex + characters.length, nextEmpty));
  };

  const handleInput = (index: number, raw: string) => {
    const characters = sanitize(raw);

    if (characters.length === 0) return;

    // When a box already holds a character, the browser appends; keep the new one.
    fillFrom(
      index,
      characters.length > 1 && value[index] ? characters.slice(-1) : characters
    );
  };

  const handleKeyDown = (
    index: number,
    event: KeyboardEvent<HTMLInputElement>
  ) => {
    if (event.key === "Backspace") {
      event.preventDefault();
      const next = [...value];

      if (next[index]) {
        next[index] = "";
        onChange(next);
        return;
      }

      if (index > 0) {
        next[index - 1] = "";
        onChange(next);
        focusBox(index - 1);
      }
      return;
    }

    if (event.key === "ArrowLeft") {
      event.preventDefault();
      focusBox(index - 1);
    }

    if (event.key === "ArrowRight") {
      event.preventDefault();
      focusBox(index + 1);
    }
  };

  const handlePaste = (
    index: number,
    event: ClipboardEvent<HTMLInputElement>
  ) => {
    event.preventDefault();
    fillFrom(index, sanitize(event.clipboardData.getData("text")));
  };

  return (
    <div className="flex w-full gap-2" role="group">
      {value.map((character, index) => (
        <input
          // Boxes are positional and never reorder, so the index is the stable identity.
          key={`code-box-${index + 1}`}
          ref={(element) => {
            inputRefs.current[index] = element;
          }}
          type="text"
          inputMode="text"
          autoComplete={index === 0 ? "one-time-code" : "off"}
          autoCapitalize="none"
          spellCheck={false}
          maxLength={VERIFICATION_CODE_LENGTH}
          value={character}
          disabled={disabled}
          aria-label={translateText(["digitLabel"], { position: index + 1 })}
          aria-invalid={hasError || undefined}
          aria-describedby={hasError ? errorId : undefined}
          onChange={(event) => handleInput(index, event.target.value)}
          onKeyDown={(event) => handleKeyDown(index, event)}
          onPaste={(event) => handlePaste(index, event)}
          onFocus={(event) => event.target.select()}
          className={`h1 text-black h-14 min-w-0 flex-1 rounded-lg border bg-white text-center outline-none transition-colors focus:border-primary-accent focus:ring-2 focus:ring-primary-background disabled:opacity-60 ${
            hasError ? "border-semantic-red-accent" : "border-tertiary-text"
          }`}
        />
      ))}
    </div>
  );
};

export default CodeInput;
