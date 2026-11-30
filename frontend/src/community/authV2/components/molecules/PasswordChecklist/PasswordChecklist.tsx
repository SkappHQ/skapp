import {
  PasswordRule,
  PasswordStrength
} from "~community/authV2/enums/authV2Enums";
import { useAuthV2Translator } from "~community/authV2/hooks/useAuthV2Translator";
import {
  PASSWORD_RULE_ORDER,
  getPasswordRuleResults,
  getPasswordStrength
} from "~community/authV2/utils/passwordUtils";

interface Props {
  password: string;
}

const STRENGTH_BAR_STYLES: Record<PasswordStrength, string> = {
  [PasswordStrength.NONE]: "w-0",
  [PasswordStrength.WEAK]: "w-1/3 bg-semantic-red-accent",
  [PasswordStrength.FAIR]: "w-3/5 bg-semantic-amber-accent",
  [PasswordStrength.STRONG]: "w-full bg-semantic-success"
};

const RuleDot = ({ isMet }: { isMet: boolean }) =>
  isMet ? (
    <span className="bg-semantic-success flex size-3.5 shrink-0 items-center justify-center rounded-full">
      <img src="/onboarding/check.svg" alt="" width={10} height={10} />
    </span>
  ) : (
    <span className="border-tertiary-text size-3.5 shrink-0 rounded-full border-[0.094rem]" />
  );

/**
 * Live strength meter and the five password rules. Updates on every
 * keystroke, unlike the other fields, which validate on blur.
 */
const PasswordChecklist = ({ password }: Props) => {
  const translateText = useAuthV2Translator("signUpAccount");

  const ruleResults = getPasswordRuleResults(password);
  const strength = getPasswordStrength(password);

  return (
    <div className="flex w-full flex-col gap-2.5">
      <div className="flex w-full items-center gap-3">
        <div className="bg-secondary-accent h-1 flex-1 overflow-hidden rounded">
          <div
            className={`h-1 rounded transition-all duration-200 ${STRENGTH_BAR_STYLES[strength]}`}
          />
        </div>
        <p
          className="subtitle3 text-secondary-text h-4 w-11 text-right leading-4"
          aria-live="polite"
        >
          {translateText(["strength", strength])}
        </p>
      </div>
      <ul className="grid w-full grid-cols-2 gap-x-2 gap-y-1.5">
        {PASSWORD_RULE_ORDER.map((rule: PasswordRule) => {
          const isMet = ruleResults[rule];

          return (
            <li
              key={rule}
              className={`flex items-center gap-1.5 ${
                rule === PasswordRule.SPECIAL ? "col-span-2" : ""
              }`}
            >
              <RuleDot isMet={isMet} />
              <span
                className={`body3 ${
                  isMet ? "text-semantic-green-text" : "text-tertiary-text"
                }`}
              >
                {translateText(["rules", rule])}
              </span>
            </li>
          );
        })}
      </ul>
    </div>
  );
};

export default PasswordChecklist;
