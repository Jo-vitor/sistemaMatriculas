import { createContext, useContext, useState } from 'react';
import { api } from './api.js';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));

  async function login(login, senha) {
    const r = await api('/auth/login', { method: 'POST', body: { login, senha } });
    localStorage.setItem('token', r.token);
    localStorage.setItem('user', JSON.stringify(r));
    setUser(r);
  }

  function logout() {
    localStorage.clear();
    setUser(null);
  }

  return <Ctx.Provider value={{ user, login, logout }}>{children}</Ctx.Provider>;
}
