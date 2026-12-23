import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function OAuthRedirectHandler() {
  const { checkAuth } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    const handleRedirect = async () => {
      try {
        const current = await checkAuth();
        navigate(current ? (current.role === 'ROLE_ADMIN' ? '/admin/dashboard' : '/student/dashboard') : '/login?oauthError=1', { replace: true });
      } catch (err) {
        navigate('/login?oauthError=1', { replace: true });
      }
    };
    handleRedirect();
  }, [checkAuth, navigate]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50">
      <div className="flex flex-col items-center gap-3">
        <div className="w-10 h-10 border-4 border-emerald-600 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-slate-600 font-medium text-sm">Processing Google authentication...</p>
      </div>
    </div>
  );
}
