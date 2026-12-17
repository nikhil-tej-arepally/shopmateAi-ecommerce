import { createContext, useContext, useMemo, useState } from "react";

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem("shopmate_user") || "null"); }
    catch { return null; }
  });
  const saveSession = (profile, token) => {
    localStorage.setItem("shopmate_user", JSON.stringify(profile));
    if (token) localStorage.setItem("shopmate_token", token);
    setUser(profile);
  };
  const logout = () => {
    localStorage.removeItem("shopmate_user");
    localStorage.removeItem("shopmate_token");
    setUser(null);
  };
  const value = useMemo(() => ({ user, saveSession, logout }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
export const useAuth = () => useContext(AuthContext);