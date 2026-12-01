import { useRouter } from "next/router";
import React, {
  ReactNode,
  createContext,
  useCallback,
  useContext,
  useEffect,
  useLayoutEffect,
  useRef,
  useState
} from "react";
import { useShallow } from "zustand/react/shallow";

import {
  internalApiEndpoints,
  organizationCreateEndpoints
} from "~community/common/api/utils/ApiEndpoints";
import {
  HttpMethods,
  ORGANIZATION_THEME_COLOR_KEY
} from "~community/common/constants/stringConstants";
import { useCommonStore } from "~community/common/stores/commonStore";
import { themeSelector } from "~community/common/theme/themeSelector";
import { OrganizationQueryResponse } from "~community/common/types/OrganizationCreateTypes";
import {
  getDataFromLocalStorage,
  removeDataFromLocalStorage,
  setDataToLocalStorage
} from "~community/common/utils/accessLocalStorage";
import authFetch from "~community/common/utils/axiosInterceptor";
import {
  EnterpriseSignInParams,
  EnterpriseSignUpParams
} from "~enterprise/auth/utils/authUtils";

import FullScreenLoader from "../../common/components/molecules/FullScreenLoader/FullScreenLoader";
import { SignInStatus } from "../enums/auth";
import { AuthContextType, AuthResponseType } from "../types/auth";
import {
  User,
  checkUserAuthentication,
  handleSignIn,
  handleSignUp,
  resolvePostSignInPath
} from "../utils/authUtils";

interface AuthProviderProps {
  children: ReactNode;
}

// Create Context
const AuthContext = createContext<AuthContextType | undefined>(undefined);

// Auth Provider Component
export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [user, setUser] = useState<User | null>(null);
  const [hasCompletedInitialCheck, setHasCompletedInitialCheck] =
    useState<boolean>(false);
  const [isThemeColorApplied, setIsThemeColorApplied] =
    useState<boolean>(false);
  const router = useRouter();

  useLayoutEffect(() => {
    themeSelector(getDataFromLocalStorage(ORGANIZATION_THEME_COLOR_KEY));
    setIsThemeColorApplied(true);
  }, []);

  const { accessToken, setAccessToken, clearAccessToken } = useCommonStore(
    useShallow((state) => ({
      accessToken: state.accessToken,
      setAccessToken: state.setAccessToken,
      clearAccessToken: state.clearAccessToken
    }))
  );

  // Use ref to track if initial auth check is done
  const initialCheckDone = useRef(false);
  const isCheckingAuth = useRef(false);

  // Check authentication status
  const checkAuth = useCallback(async (): Promise<User | null> => {
    if (isCheckingAuth.current) return null;
    isCheckingAuth.current = true;

    const isInitialCheck = !initialCheckDone.current;

    if (isInitialCheck) {
      setIsLoading(true);
    }

    try {
      const userData = await checkUserAuthentication({
        accessToken,
        setAccessToken,
        clearAccessToken
      });

      setUser(userData);
      setIsAuthenticated(!!userData);

      return userData;
    } finally {
      if (isInitialCheck) {
        setIsLoading(false);
      }
      isCheckingAuth.current = false;
      initialCheckDone.current = true;
      setHasCompletedInitialCheck(true);
    }
  }, [accessToken, setAccessToken, clearAccessToken]);

  const signUp = useCallback(
    async (params: EnterpriseSignUpParams): Promise<AuthResponseType> => {
      try {
        const response = await handleSignUp(params, {
          accessToken,
          setAccessToken,
          clearAccessToken
        });

        if (response.status === SignInStatus.SUCCESS) {
          await checkAuth();
        }

        return response;
      } catch (error) {
        console.error("Signup error");
        throw error;
      }
    },
    [checkAuth, accessToken, setAccessToken, clearAccessToken]
  );

  const saveOrganizationThemeColor = async (): Promise<void> => {
    try {
      const { data } = await authFetch.get<OrganizationQueryResponse>(
        organizationCreateEndpoints.CREATE_ORGANIZATION
      );
      const themeColor = data?.results?.[0]?.themeColor;

      if (themeColor) {
        await setDataToLocalStorage(ORGANIZATION_THEME_COLOR_KEY, themeColor);
        return;
      }

      await removeDataFromLocalStorage(ORGANIZATION_THEME_COLOR_KEY);
    } catch {
      return;
    }
  };

  // Sign In function
  const signIn = useCallback(
    async (params: EnterpriseSignInParams): Promise<AuthResponseType> => {
      try {
        // Clear all existing cookies and the in memory token before signing in
        clearAccessToken();

        await fetch(internalApiEndpoints.CLEAR_COOKIES, {
          method: HttpMethods.POST
        });

        const response = await handleSignIn(params, {
          accessToken,
          setAccessToken,
          clearAccessToken
        });

        if (response.status === SignInStatus.SUCCESS) {
          // Refresh auth state after successful sign in
          const userData = await checkAuth();

          if (params.redirect) {
            if (userData) {
              await saveOrganizationThemeColor();
              window.location.href = resolvePostSignInPath(
                router.query.callback,
                router.asPath.split("?")[0]
              );
            } else {
              throw new Error(
                "Authentication was not established after sign-in"
              );
            }
          }
        }

        return response;
      } catch (error) {
        console.error("Login error:", error);
        throw error;
      }
    },
    [router, checkAuth, accessToken, setAccessToken, clearAccessToken]
  );

  // Initial authentication check on mount
  useEffect(() => {
    if (!initialCheckDone.current) {
      checkAuth();
    }
  }, [checkAuth]);

  const value: AuthContextType = {
    isLoading,
    isAuthenticated,
    user,
    signIn,
    signUp,
    checkAuth
  };

  if (!hasCompletedInitialCheck) {
    return <FullScreenLoader isSpinnerHidden={!isThemeColorApplied} />;
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

// Custom hook to use auth context
export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);

  if (context === undefined) {
    throw new Error("useAuth must be used within an AuthProvider");
  }

  return context;
};

export default AuthProvider;
