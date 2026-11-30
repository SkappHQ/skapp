import Link from "next/link";

interface Props {
  prompt: string;
  linkText: string;
  href: string;
  className?: string;
}

/** "Don’t have an account? Sign up" style line under the card. */
const AuthPrompt = ({ prompt, linkText, href, className = "pt-2" }: Props) => (
  <p
    className={`flex w-full flex-wrap items-center justify-center gap-1 ${className}`}
  >
    <span className="body2 text-secondary-text">{prompt}</span>
    <Link
      href={href}
      className="subtitle3 text-primary-text focus-visible:outline-primary-text leading-4 hover:underline focus-visible:outline-2"
    >
      {linkText}
    </Link>
  </p>
);

export default AuthPrompt;
