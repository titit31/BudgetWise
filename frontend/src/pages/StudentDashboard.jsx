import React, { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/apiClient';
import { User, Mail, Shield, Calendar, CheckCircle2, Lock, Sparkles, BookOpen } from 'lucide-react';

export default function StudentDashboard() {
  const { user } = useAuth();
  const [profileData, setProfileData] = useState(user);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchFreshProfile = async () => {
      try {
        setLoading(true);
        const res = await apiClient.get('/api/user/profile');
        if (res.data?.data) {
          setProfileData(res.data.data);
        }
      } catch (err) {
        console.warn('Failed to refresh profile:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchFreshProfile();
  }, []);

  const formatDate = (isoString) => {
    if (!isoString) return 'Just now';
    return new Date(isoString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      {/* Welcome Hero Banner */}
      <div className="bg-gradient-to-r from-emerald-600 to-teal-700 rounded-2xl p-6 sm:p-8 text-white shadow-sm mb-8">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/20 backdrop-blur-sm text-xs font-semibold uppercase tracking-wider mb-3">
              <Sparkles className="w-3.5 h-3.5" />
              Student Portal
            </div>
            <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">
              Welcome back, {profileData?.fullName}!
            </h1>
            <p className="text-emerald-100 text-sm mt-1 max-w-xl">
              You are securely signed in to BudgetWise. Your student profile and session are verified through Spring Security.
            </p>
          </div>

          <div className="flex items-center gap-2 bg-white/10 backdrop-blur-md px-4 py-3 rounded-xl border border-white/20">
            <CheckCircle2 className="w-5 h-5 text-emerald-300" />
            <div className="text-xs">
              <p className="font-semibold text-white">Status: Verified</p>
              <p className="text-emerald-200">Role: STUDENT</p>
            </div>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Profile Card */}
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <div className="flex items-center gap-3 pb-5 border-b border-slate-100">
            <div className="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center font-bold text-lg">
              {profileData?.fullName?.charAt(0).toUpperCase()}
            </div>
            <div>
              <h2 className="font-bold text-slate-800 text-base">{profileData?.fullName}</h2>
              <span className="inline-block px-2.5 py-0.5 text-xs font-semibold rounded-full bg-emerald-100 text-emerald-800 mt-0.5">
                {profileData?.role?.replace('ROLE_', '')}
              </span>
            </div>
          </div>

          <div className="space-y-4 pt-5">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Email Address</p>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mt-1">
                <Mail className="w-4 h-4 text-slate-400" />
                <span className="truncate">{profileData?.email}</span>
              </div>
            </div>

            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Authentication Method</p>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mt-1">
                <Shield className="w-4 h-4 text-slate-400" />
                <span>{profileData?.authProvider === 'GOOGLE' ? 'Google OAuth 2.0' : 'Local Email & BCrypt'}</span>
              </div>
            </div>

            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Account Registered</p>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mt-1">
                <Calendar className="w-4 h-4 text-slate-400" />
                <span>{formatDate(profileData?.createdAt)}</span>
              </div>
            </div>
          </div>
        </div>

        {/* Security & Access Guard Info */}
        <div className="lg:col-span-2 space-y-6">
          <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
            <div className="flex items-center gap-2 text-slate-800 font-bold text-lg mb-2">
              <Lock className="w-5 h-5 text-emerald-600" />
              <h3>Security &amp; Authorization Enforced</h3>
            </div>
            <p className="text-sm text-slate-600 leading-relaxed">
              Your account has the <code className="px-1.5 py-0.5 bg-slate-100 rounded text-emerald-700 font-semibold text-xs">ROLE_STUDENT</code> authority.
              Access to administrative routes and endpoints (<code className="px-1.5 py-0.5 bg-slate-100 rounded text-purple-700 font-semibold text-xs">/api/admin/**</code>) is strictly restricted by Spring Security method authorization (<code className="px-1.5 py-0.5 bg-slate-100 rounded text-slate-700 font-semibold text-xs">@PreAuthorize("hasRole('ADMIN')")</code>) and React protected routes.
            </p>

            <div className="mt-5 p-4 bg-slate-50 border border-slate-200 rounded-xl grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
              <div className="flex items-center gap-2 text-slate-700">
                <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                <span>Secure HttpOnly Session Cookies (JSESSIONID)</span>
              </div>
              <div className="flex items-center gap-2 text-slate-700">
                <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                <span>Synchronized Cross-Site Request Forgery (CSRF) Protection</span>
              </div>
              <div className="flex items-center gap-2 text-slate-700">
                <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                <span>Restricted Cross-Origin Resource Sharing (CORS)</span>
              </div>
              <div className="flex items-center gap-2 text-slate-700">
                <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                <span>Database Password Hashing with BCrypt (Cost 12)</span>
              </div>
            </div>
          </div>

          <div className="bg-emerald-50/60 border border-emerald-100 rounded-2xl p-6">
            <div className="flex items-center gap-2 text-emerald-900 font-bold text-base mb-1">
              <BookOpen className="w-5 h-5 text-emerald-700" />
              <h4>Project Increment 1 Milestone</h4>
            </div>
            <p className="text-xs text-emerald-800 leading-relaxed">
              User Account Creation, Session-Based Login/Logout, and Role-Based Dashboards are operational.
              Financial transaction recording, budget categories, and expense analytics modules will be integrated in subsequent project increments.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
