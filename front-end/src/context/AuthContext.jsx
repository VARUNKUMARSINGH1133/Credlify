import React, { createContext, useState } from 'react';
import {jwtDecode} from 'jwt-decode';

export const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token') || null);

  React.useEffect(() => {
    if (token) {
      try {
        const decoded = jwtDecode(token);
        setUser({
          email: decoded.sub,
          role: decoded.role,
          userId:decoded.userId
        });
      } catch (e) {
        console.error("JWT decode error:", e);
        setUser(null);
        setToken(null);
        localStorage.removeItem('token');
      }
    }
  }, [token]);

  const login = async (userData) => {
    try {
      const response = await fetch(`${API_BASE_URL}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userData),
      });
      const result = await response.json();

      if (response.ok && result.token) {
        setToken(result.token);
        localStorage.setItem('token', result.token);

        const decoded = jwtDecode(result.token);
        setUser({
          email: decoded.sub,
          role:  decoded && decoded.role ? decoded.role : "CUSTOMER"
        });

        return true;
      } else {
        alert(result.error || 'Login failed');
        return false;
      }
    } catch (error) {
      console.error('Login error:', error);
      alert('Login error');
      return false;
    }
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('token');
  };

  return (
    <AuthContext.Provider value={{ user, token, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};
