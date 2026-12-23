import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import apiClient from '../api/apiClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [oauthStatus, setOauthStatus] = useState({
    googleConfigured: false,
    message: ''
  });

  // Fetch CSRF cookie and check current session on initialization
  const checkAuth = useCallback(async () => {
    try {
      // Warm up CSRF token cookie from backend
      try {
        await apiClient.get('/api/auth/csrf');
      } catch (err) {
        // Non-blocking if CSRF endpoint fails
      }

      // Check active session
      const res = await apiClient.get('/api/auth/me');
      if (res.data && res.data.success && res.data.data) {
        setUser(res.data.data);
        return res.data.data;
      } else {
        setUser(null);
        return null;
      }
    } catch (err) {
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  const checkOAuthStatus = useCallback(async () => {
    try {
      const res = await apiClient.get('/api/auth/oauth2-status');
      if (res.data) {
        setOauthStatus({
          googleConfigured: res.data.googleConfigured,
          message: res.data.message || ''
        });
      }
    } catch (err) {
      setOauthStatus({
        googleConfigured: false,
        message: 'Unable to query OAuth 2.0 status from backend server.'
      });
    }
  }, []);

  useEffect(() => {
    checkAuth();
    checkOAuthStatus();
    const expired = () => setUser(null);
    window.addEventListener('budgetwise-session-expired', expired);
    return () => window.removeEventListener('budgetwise-session-expired', expired);
  }, [checkAuth, checkOAuthStatus]);

  // Login handler
  const login = async (email, password) => {
    await apiClient.get('/api/auth/csrf');
    const res = await apiClient.post('/api/auth/login', { email, password });
    if (res.data && res.data.success && res.data.data) {
      setUser(res.data.data);
      await apiClient.get('/api/auth/csrf').catch(() => {});
      return res.data.data;
    }
    throw new Error(res.data?.message || 'Login failed');
  };

  // Register handler
  const register = async (registerData) => {
    await apiClient.get('/api/auth/csrf');
    const res = await apiClient.post('/api/auth/register', registerData);
    return res.data;
  };

  // Logout handler
  const logout = async () => {
    await apiClient.get('/api/auth/csrf');
    await apiClient.post('/api/auth/logout');
    setUser(null);
  };

  const isStudent = user?.role === 'ROLE_STUDENT';
  const isAdmin = user?.role === 'ROLE_ADMIN';

  const value = {
    user,
    loading,
    oauthStatus,
    isStudent,
    isAdmin,
    login,
    register,
    logout,
    checkAuth,
    setUser,
    checkOAuthStatus
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
