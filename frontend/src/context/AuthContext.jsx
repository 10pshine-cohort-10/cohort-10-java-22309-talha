import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { authApi, clearToken, getToken, saveToken } from "../lib/api.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(Boolean(getToken()));

  useEffect(() => {
    const handleUnauthorized = () => setUser(null);
    window.addEventListener("contact-manager:unauthorized", handleUnauthorized);

    if (!getToken()) {
      setLoading(false);
    } else {
      authApi.profile()
        .then(setUser)
        .catch(() => {
          clearToken();
          setUser(null);
        })
        .finally(() => setLoading(false));
    }

    return () => window.removeEventListener("contact-manager:unauthorized", handleUnauthorized);
  }, []);

  async function login(identifier, password) {
    const result = await authApi.login({ identifier, password });
    saveToken(result.token);
    setUser(result.user);
  }

  async function register(formData) {
    const result = await authApi.register(formData);
    saveToken(result.token);
    setUser(result.user);
  }

  function logout() {
    clearToken();
    setUser(null);
  }

  const value = useMemo(() => ({ user, loading, login, register, logout, setUser }), [user, loading]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used inside AuthProvider");
  return context;
}
