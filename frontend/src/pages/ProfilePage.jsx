import React, {useEffect, useState} from 'react';
import {Link, useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';
import api from '../api/apiClient';
import {FormCard, FormField, Message, buttonClass, errorText, validateNew} from '../components/AccountForm';

export default function ProfilePage() {
  const {user, setUser} = useAuth();
  const navigate = useNavigate();
  const [name, setName] = useState(user?.fullName || '');
  const [profile, setProfile] = useState(user);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [changing, setChanging] = useState(false);
  const [profileError, setProfileError] = useState('');
  const [saved, setSaved] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [current, setCurrent] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  useEffect(() => {
    let active = true;
    api.get('/api/user/profile').then(({data}) => { if (active) {setProfile(data.data); setName(data.data.fullName); setUser(data.data);} })
      .catch(err => { if (active) {setProfileError(errorText(err)); if (err.status === 401) setUser(null);} })
      .finally(() => {if(active) setLoading(false);});
    return () => { active = false; };
  }, [setUser]);
  async function save(e) {
    e.preventDefault(); setSaved(''); setProfileError('');
    if (name.trim().length < 2 || name.trim().length > 100) {setProfileError('Full name must be 2 to 100 characters.'); return;}
    setSaving(true);
    try {
      await api.get('/api/auth/csrf');
      const {data} = await api.put('/api/user/profile', {fullName: name.trim()});
      setProfile(data.data); setUser(data.data); setName(data.data.fullName); setSaved(data.message);
    } catch(err) {setProfileError(errorText(err)); if(err.status === 401) setUser(null);} finally {setSaving(false);}
  }
  async function change(e) {
    e.preventDefault(); setPasswordError('');
    const invalid = validateNew(password, confirm);
    if(invalid) {setPasswordError(invalid); return;}
    setChanging(true);
    try {
      await api.get('/api/auth/csrf');
      const {data} = await api.post('/api/user/change-password', {currentPassword: current, newPassword: password, confirmPassword: confirm});
      setCurrent(''); setPassword(''); setConfirm(''); setUser(null);
      navigate('/login', {replace:true, state:{message:data.message}});
    } catch(err) {setPasswordError(errorText(err)); if(err.status === 401) setUser(null);} finally {setChanging(false);}
  }
  return <div className="max-w-5xl mx-auto px-4 py-8 space-y-6">
    <Link className="text-sm font-semibold text-emerald-700 hover:underline" to="/">← Back to dashboard</Link>
    <div className="grid gap-6 md:grid-cols-2">
      <FormCard title="My profile" subtitle="View your account and update your display name.">
        <form onSubmit={save} className="space-y-4" noValidate>
          <Message error={profileError} success={saved}/>
          <FormField label="Full name" value={name} onChange={e=>setName(e.target.value)} required minLength={2} maxLength={100} autoComplete="name" disabled={loading}/>
          <FormField label="Email address (read-only)" value={profile?.email || ''} readOnly type="email"/>
          <FormField label="Account role (read-only)" value={profile?.role === 'ROLE_ADMIN' ? 'Administrator' : 'Student'} readOnly/>
          <FormField label="Sign-in provider" value={profile?.authProvider || ''} readOnly/>
          <button className={buttonClass} disabled={loading || saving || !profile}>{saving ? 'Saving…' : 'Save changes'}</button>
        </form>
      </FormCard>
      <FormCard title="Change password" subtitle="Protect your account with a new password.">
        {loading ? <p>Loading account…</p> : !profile?.passwordManagedLocally ? <p className="text-sm text-slate-600">Your password is managed by Google. <a className="text-emerald-700 underline" href="https://myaccount.google.com/security">Manage your Google account security.</a></p> :
        <form onSubmit={change} className="space-y-4" noValidate>
          <Message error={passwordError}/>
          <FormField label="Current password" type="password" autoComplete="current-password" required value={current} onChange={e=>setCurrent(e.target.value)}/>
          <FormField label="New password (at least 8 characters)" type="password" autoComplete="new-password" required value={password} onChange={e=>setPassword(e.target.value)}/>
          <FormField label="Confirm new password" type="password" autoComplete="new-password" required value={confirm} onChange={e=>setConfirm(e.target.value)}/>
          <button className={buttonClass} disabled={changing}>{changing ? 'Changing…' : 'Change password'}</button>
          <p className="text-xs text-slate-500">Changing your password signs you out and invalidates prior sessions.</p>
        </form>}
      </FormCard>
    </div>
  </div>;
}
