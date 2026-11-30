export const authV2English = {
  authV2: {
    common: {
      logoAlt: "Skapp",
      loading: "Loading",
      workspaceSuffix: ".skapp.com",
      termsAndConditions: "Terms & Conditions",
      privacyPolicy: "Privacy Policy",
      agreement:
        "By continuing, you agree to our <terms>Terms & Conditions</terms> and <privacy>Privacy Policy</privacy>.",
      noAccountPrompt: "Don’t have an account?",
      signUpLink: "Sign up",
      haveAccountPrompt: "Already have an account?",
      signInLink: "Sign in",
      continueWithGoogle: "Continue with Google",
      continueWithMicrosoft: "Continue with Microsoft",
      continueWithEmail: "Continue with email",
      showPassword: "Show password",
      hidePassword: "Hide password",
      toastTitle: "Oops! Something went wrong",
      failedToSignInWithGoogle: "Failed to sign in with Google",
      failedToSignInWithMicrosoft: "Failed to sign in with Microsoft",
      failedToSignIn: "Failed to sign in",
      failedToCreateAccount: "Failed to create your account",
      failedToCreateOrganization: "Failed to create your organization",
      failedToResendCode: "Failed to send a new code"
    },
    validation: {
      required: "This field is required",
      invalidEmail: "Enter a valid email address",
      maxLength: "Enter {{max}} characters or fewer",
      invalidDomain: "Use lowercase letters, numbers and hyphens only",
      invalidContactNumber: "Enter a valid contact number"
    },
    workspace: {
      pageHead: "Sign in",
      heading: "Sign in to Skapp",
      subheading: "Enter your company’s Skapp workspace to continue.",
      label: "Workspace",
      placeholder: "your-company",
      continue: "Continue",
      notFound: "We couldn't find that workspace. Check the name and try again."
    },
    signIn: {
      pageHead: "Sign in",
      heading: "Sign in to {{organizationName}}",
      emailLabel: "Work email",
      emailPlaceholder: "name@company.com",
      passwordLabel: "Password",
      passwordPlaceholder: "Enter your password",
      forgotPassword: "Forgot password?",
      submit: "Sign in",
      wrongCredentials: "Incorrect email or password.",
      tooManyAttempts: "Too many attempts. Try again in a few minutes.",
      providerAccountNotFound:
        "We couldn't find an account for this email in {{organizationName}}."
    },
    signUpMethod: {
      pageHead: "Sign up",
      heading: "Create your Skapp account",
      subheading: "Start with your work account or email."
    },
    signUpAccount: {
      pageHead: "Create your account",
      heading: "Create your account",
      firstNameLabel: "First name",
      firstNamePlaceholder: "Enter first name",
      lastNameLabel: "Last name",
      lastNamePlaceholder: "Enter last name",
      emailLabel: "Work email",
      emailPlaceholder: "name@company.com",
      passwordLabel: "Password",
      passwordPlaceholder: "Create a password",
      emailTaken:
        "An account with this email already exists. <link>Sign in</link>",
      submit: "Create account",
      strength: {
        none: "",
        weak: "Weak",
        fair: "Fair",
        strong: "Strong"
      },
      rules: {
        minLength: "8 characters or above",
        lowerCase: "Lower case character",
        upperCase: "Upper case character",
        numeric: "Numeric character",
        special: "Special character (@,$,%,etc)"
      }
    },
    verifyEmail: {
      pageHead: "Verify your email",
      heading: "Verify your email",
      subheading: "We sent a 6-character code to {{email}}. Enter it below.",
      digitLabel: "Character {{position}} of 6",
      noCodePrompt: "Didn’t get the code?",
      resend: "Resend code",
      resendIn: "Resend in {{seconds}}s",
      differentEmail: "Use a different email",
      wrongCode: "That code isn't right. Check it and try again.",
      expiredCode: "That code has expired. Request a new one.",
      codeSent: "We sent you a new code."
    },
    organization: {
      pageHead: "Set up your organization",
      heading: "Set up your organization",
      nameLabel: "Organization name",
      namePlaceholder: "Enter organization name",
      domainLabel: "Company domain",
      domainPlaceholder: "your-company",
      domainTooltip:
        "Your team signs in at this address. Use lowercase letters, numbers and hyphens.",
      domainInfoLabel: "About company domain",
      checking: "Checking availability…",
      available: "{{domain}}.skapp.com is available",
      taken: "That domain is already taken. Try another.",
      contactLabel: "Contact no",
      contactPlaceholder: "Enter contact no",
      countrySearchPlaceholder: "Search country",
      noCountries: "No countries found",
      referralLabel: "How did you hear about us?",
      referralPlaceholder: "Select an option",
      submit: "Create organization",
      referralOptions: {
        search: "Search engine (Google, Bing)",
        socialMedia: "Social media",
        friend: "Friend or colleague",
        event: "Event or webinar",
        blog: "Blog or article",
        advertisement: "Advertisement",
        other: "Other"
      }
    }
  }
};
