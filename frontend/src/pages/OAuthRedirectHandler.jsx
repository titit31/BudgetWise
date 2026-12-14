import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function OAuthRedirectHandler() {
  const { checkAuth } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    const handleRedirect = async () => {
      try {
        await checkAuth();
        navigate('/student/dashboard', { replace: true });
      } catch (err) {
        navigate('/login', { replace: true });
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
