import { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('user');
    return raw ? JSON.parse(raw) : null;
  });
  const [token, setToken] = useState(() => localStorage.getItem('token'));
  const [menus, setMenus] = useState([]);
  const [loading, setLoading] = useState(Boolean(localStorage.getItem('token')));

  const loadSession = async () => {
    try {
      const [me, myMenus] = await Promise.all([authApi.getMe(), authApi.getMyMenu()]);
      setUser(me);
      setMenus(myMenus || []);
      localStorage.setItem('user', JSON.stringify(me));
    } catch {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      setToken(null);
      setUser(null);
      setMenus([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (token) {
      loadSession();
    } else {
      setLoading(false);
    }
  }, [token]);

  const login = async (credentials) => {
    const res = await authApi.login(credentials);
    localStorage.setItem('token', res.token);
    localStorage.setItem('user', JSON.stringify(res));
    setToken(res.token);
    setUser(res);
    const myMenus = await authApi.getMyMenu();
    setMenus(myMenus || []);
    return res;
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // ignore
    }
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setToken(null);
    setUser(null);
    setMenus([]);
  };

  const refreshUser = async () => {
    if (!token) return;
    const me = await authApi.getMe();
    setUser(me);
    localStorage.setItem('user', JSON.stringify(me));
  };

  const defaultRouteForRole = (maNhom) => {
    if (maNhom === 1) return '/customer/posts';
    if (maNhom === 2) return '/driver/feed';
    if (maNhom === 3) return '/admin/moderation';
    return '/profile';
  };

  return (
    <AuthContext.Provider
      value={{ user, token, menus, loading, login, logout, refreshUser, defaultRouteForRole }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
