import { ReactNode } from "react";

interface Props {
  id?: string;
  children: ReactNode;
}

/** Inline error shown above a form or under a control. */
const FormAlert = ({ id, children }: Props) => (
  <div
    id={id}
    role="alert"
    className="body2 bg-semantic-red-background text-semantic-red-text w-full rounded-lg px-3 py-2"
  >
    {children}
  </div>
);

export default FormAlert;
