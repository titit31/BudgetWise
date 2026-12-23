import React, { useEffect, useState, useCallback,useRef } from 'react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/apiClient';
import { Shield, Users, GraduationCap, Search, RefreshCw, AlertCircle, CheckCircle2, UserCheck } from 'lucide-react';

export default function AdminDashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalStudents: 0,
    totalAdmins: 0,
    users: [], page: 0, totalPages: 0, matchingUsers: 0
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [page,setPage] = useState(0);
  const loadSequence = useRef(0);

  const loadData = useCallback(async () => {
    const seq = ++loadSequence.current;
    try {
      setLoading(true);
      setError('');
      const res = await apiClient.get('/api/admin/stats', {params:{page,size:20,search:searchQuery.trim()}});
      if (seq !== loadSequence.current) return;
      if (res.data?.data) {
        setStats(res.data.data);
      }
    } catch (err) {
      if (seq === loadSequence.current) setError(err.message || 'Failed to fetch administrator data.');
    } finally {
      if (seq === loadSequence.current) setLoading(false);
    }
  }, [page, searchQuery]);

  useEffect(() => {
    const timeout = setTimeout(loadData, 200);
    return () => { clearTimeout(timeout); ++loadSequence.current; };
  }, [loadData]);

  const filteredUsers = stats.users || [];

  const formatDate = (isoString) => {
    if (!isoString) return '—';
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
      {/* Admin Hero Header */}
      <div className="bg-gradient-to-r from-purple-800 to-indigo-900 rounded-2xl p-6 sm:p-8 text-white shadow-sm mb-8">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/20 backdrop-blur-sm text-xs font-semibold uppercase tracking-wider mb-3">
              <Shield className="w-3.5 h-3.5" />
              Administrative Console
            </div>
            <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">
              User Management System
            </h1>
            <p className="text-purple-200 text-sm mt-1 max-w-xl">
              Live database-backed user records. Role-Based Access Control guarantees that only verified administrators can view and manage this console.
            </p>
          </div>

          <button
            onClick={loadData}
            disabled={loading}
            className="flex items-center gap-2 px-4 py-2.5 bg-white/10 hover:bg-white/20 text-white rounded-xl text-sm font-semibold border border-white/20 backdrop-blur-sm transition self-start sm:self-auto disabled:opacity-50"
          >
            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
            Refresh Data
          </button>
        </div>
      </div>

      {error && (
        <div className="mb-6 p-4 bg-rose-50 border border-rose-200 rounded-xl flex items-start gap-3 text-rose-800 text-sm">
          <AlertCircle className="w-5 h-5 text-rose-600 shrink-0 mt-0.5" />
          <span>{error}</span>
        </div>
      )}

      {/* Summary KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-8">
        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex items-center gap-4">
          <div className="p-3.5 bg-blue-50 text-blue-600 rounded-xl">
            <Users className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs uppercase font-semibold text-slate-400">Total Users</p>
            <h3 className="text-2xl font-bold text-slate-800">{stats.totalUsers}</h3>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex items-center gap-4">
          <div className="p-3.5 bg-emerald-50 text-emerald-600 rounded-xl">
            <GraduationCap className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs uppercase font-semibold text-slate-400">Registered Students</p>
            <h3 className="text-2xl font-bold text-slate-800">{stats.totalStudents}</h3>
          </div>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm flex items-center gap-4">
          <div className="p-3.5 bg-purple-50 text-purple-600 rounded-xl">
            <Shield className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs uppercase font-semibold text-slate-400">Administrators</p>
            <h3 className="text-2xl font-bold text-slate-800">{stats.totalAdmins}</h3>
          </div>
        </div>
      </div>

      {/* Database User Listing Table */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="p-5 sm:p-6 border-b border-slate-200 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-bold text-slate-800">MySQL Registered User Directory</h2>
            <p className="text-xs text-slate-500 mt-0.5">Real-time database records queried from Spring Boot JPA</p>
          </div>

          <div className="relative w-full sm:w-72">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchQuery}
              maxLength={150}
              onChange={(e) => {setPage(0);setSearchQuery(e.target.value);}}
              placeholder="Search by name, email, or role..."
              className="w-full pl-9 pr-4 py-2 text-xs bg-slate-50 border border-slate-300 rounded-xl focus:bg-white focus:outline-none focus:ring-2 focus:ring-purple-500 transition"
            />
          </div>
        </div>

        {loading ? (
          <div className="py-16 flex flex-col items-center justify-center">
            <div className="w-8 h-8 border-4 border-purple-600 border-t-transparent rounded-full animate-spin mb-3"></div>
            <p className="text-xs text-slate-500">Loading user database records...</p>
          </div>
        ) : filteredUsers.length === 0 ? (
          <div className="py-16 text-center text-slate-500 text-sm">
            No registered users found matching your search.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs border-collapse">
              <thead>
                <tr className="bg-slate-50 text-slate-500 uppercase font-semibold tracking-wider border-b border-slate-200">
                  <th className="py-3 px-4">ID</th>
                  <th className="py-3 px-4">Full Name</th>
                  <th className="py-3 px-4">Email Address</th>
                  <th className="py-3 px-4">System Role</th>
                  <th className="py-3 px-4">Provider</th>
                  <th className="py-3 px-4">Registration Date</th>
                  <th className="py-3 px-4">Account Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-slate-700">
                {filteredUsers.map((u) => (
                  <tr key={u.id} className="hover:bg-slate-50/60 transition">
                    <td className="py-3.5 px-4 font-mono font-medium text-slate-400">#{u.id}</td>
                    <td className="py-3.5 px-4 font-semibold text-slate-900">{u.fullName}</td>
                    <td className="py-3.5 px-4 text-slate-600 font-mono text-xs">{u.email}</td>
                    <td className="py-3.5 px-4">
                      {u.role === 'ROLE_ADMIN' ? (
                        <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-purple-100 text-purple-800">
                          <Shield className="w-3 h-3" />
                          ADMIN
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800">
                          <GraduationCap className="w-3 h-3" />
                          STUDENT
                        </span>
                      )}
                    </td>
                    <td className="py-3.5 px-4">
                      <span className="px-2 py-0.5 bg-slate-100 rounded text-slate-600 font-medium text-[11px]">
                        {u.authProvider}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 text-slate-500">{formatDate(u.createdAt)}</td>
                    <td className="py-3.5 px-4">
                      <span className="inline-flex items-center gap-1 text-emerald-600 font-medium">
                        {u.enabled && <CheckCircle2 className="w-3.5 h-3.5" />}
                        {u.enabled ? "Active" : "Disabled"}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <div className="flex items-center justify-center gap-3 p-4 text-sm">
          <button type="button" className="rounded border px-3 py-2 disabled:opacity-40" disabled={loading || page===0} onClick={()=>setPage(p=>p-1)}>Previous</button>
          <span>Page {page+1} of {Math.max(1,stats.totalPages)} ({stats.matchingUsers} matching users)</span>
          <button type="button" className="rounded border px-3 py-2 disabled:opacity-40" disabled={loading || page+1>=stats.totalPages} onClick={()=>setPage(p=>p+1)}>Next</button>
        </div>
      </div>
    </div>
  );
}
