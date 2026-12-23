import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Wallet, LogOut, User, Shield, LogIn, UserPlus } from 'lucide-react';

export default function Navbar() {
  const { user, logout, isStudent, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    try { await logout(); navigate('/login'); }
    catch (err) { window.alert(err.message || 'Could not sign out. Please retry.'); }
  };

  return (
    <header className="bg-white border-b border-slate-200 sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        <Link to="/" className="flex items-center gap-2.5 text-emerald-600 font-bold text-xl tracking-tight">
          <div className="p-2 bg-emerald-50 rounded-lg text-emerald-600">
            <Wallet className="w-5 h-5" />
          </div>
          <span>BudgetWise</span>
        </Link>

        <div className="flex items-center gap-3">
          {user ? (
            <>
              {isStudent && (
                <Link
                  to="/student/dashboard"
                  className="px-3.5 py-1.5 text-sm font-medium text-slate-700 hover:text-emerald-600 hover:bg-slate-50 rounded-lg transition"
                >
                  Student Dashboard
                </Link>
              )}
              {isAdmin && (
                <Link
                  to="/admin/dashboard"
                  className="flex items-center gap-1.5 px-3.5 py-1.5 text-sm font-medium text-purple-700 bg-purple-50 hover:bg-purple-100 rounded-lg transition"
                >
                  <Shield className="w-4 h-4" />
                  Admin Console
                </Link>
              )}

              <Link to="/profile" className="flex items-center gap-1 px-2 py-1.5 text-sm font-semibold text-emerald-700 hover:bg-emerald-50 rounded-lg" title="My profile"><User className="w-4 h-4" /> Profile</Link>
              <div className="h-5 w-px bg-slate-200 mx-1"></div>

              <div className="flex items-center gap-2 pl-2">
                <div className="w-8 h-8 rounded-full bg-emerald-100 text-emerald-800 flex items-center justify-center font-semibold text-xs">
                  {user.fullName ? user.fullName.charAt(0).toUpperCase() : 'U'}
                </div>
                <div className="hidden sm:block text-left text-xs leading-tight">
                  <p className="font-semibold text-slate-800 truncate max-w-[140px]">{user.fullName}</p>
                  <p className="text-slate-500">{user.role === 'ROLE_ADMIN' ? 'Administrator' : 'Student'}</p>
                </div>
              </div>

              <button
                onClick={handleLogout}
                className="ml-2 p-2 text-slate-500 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition"
                title="Log out"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </>
          ) : (
            <div className="flex items-center gap-2">
              <Link
                to="/login"
                className="flex items-center gap-1.5 px-4 py-2 text-sm font-semibold text-slate-700 hover:text-emerald-600 transition"
              >
                <LogIn className="w-4 h-4" />
                Sign In
              </Link>
              <Link
                to="/register"
                className="flex items-center gap-1.5 px-4 py-2 text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg shadow-sm transition"
              >
                <UserPlus className="w-4 h-4" />
                Register
              </Link>
            </div>
          )}
        </div>
      </div>
    </header>
  );
}
