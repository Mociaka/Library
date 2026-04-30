import React, { createContext, useContext, useState, useEffect, useRef } from 'react';
import keycloak from '../keycloak';

const AuthContext = createContext();

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isInitializing, setIsInitializing] = useState(true);
  const isRun = useRef(false);

  useEffect(() => {
    if (isRun.current) return;
    isRun.current = true;

    keycloak.init({ onLoad: 'check-sso', checkLoginIframe: false })
      .then((authenticated) => {
        setIsAuthenticated(authenticated);
        setIsInitializing(false);
      })
      .catch((error) => {
        console.error("Keycloak initialization failed", error);
        setIsInitializing(false);
      });

    keycloak.onTokenExpired = () => {
      keycloak.updateToken(30).catch(() => {
        console.error("Failed to refresh token");
        keycloak.clearToken();
        setIsAuthenticated(false);
      });
    };
  }, []);

  const login = () => keycloak.login();
  const logout = () => keycloak.logout();

  const value = {
    isAuthenticated,
    isInitializing,
    login,
    logout,
    token: keycloak.token,
    user: keycloak.tokenParsed,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
