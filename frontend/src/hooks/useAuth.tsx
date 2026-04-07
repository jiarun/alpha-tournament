import { createContext, useContext, useState, type ReactNode } from "react";

interface AuthUser { username: string; role: string; }
interface AuthContextType {
  user: AuthUser | null;
  token: string | null;
  loginUser: (token: string, username: string, role: string) => void;
  logout: () => void;
  isAdmin: boolean;
  isScorer: boolean;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem("token"));
  const [user, setUser] = useState<AuthUser | null>(() => {
    const u = localStorage.getItem("user");
    return u ? JSON.parse(u) : null;
  });

  const loginUser = (token: string, username: string, role: string) => {
    localStorage.setItem("token", token);
    localStorage.setItem("user", JSON.stringify({ username, role }));
    setToken(token);
    setUser({ username, role });
  };

  const logout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{
      user, token,
      loginUser, logout,
      isAdmin: user?.role === "ADMIN",
      isScorer: user?.role === "SCORER",
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
};
