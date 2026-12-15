import React,{useState} from 'react';
import {Link} from 'react-router-dom';
import api from '../api/apiClient';
import {FormCard, FormField, Message, buttonClass, errorText} from '../components/AccountForm';

export default function ForgotPasswordPage(){
  const [email,setEmail]=useState(''); const [busy,setBusy]=useState(false);
  const [error,setError]=useState(''); const [success,setSuccess]=useState('');
  async function submit(e){e.preventDefault();setError('');setSuccess('');setBusy(true);
    try {await api.get('/api/auth/csrf'); const {data}=await api.post('/api/auth/forgot-password',{email:email.trim()});setSuccess(data.message);}
    catch(err){setError(errorText(err));}finally{setBusy(false);}
  }
  return <div className="max-w-md mx-auto px-4 py-12"><FormCard title="Forgot password?" subtitle="Enter the email associated with your BudgetWise account.">
    <form onSubmit={submit} className="space-y-4"><Message error={error} success={success}/><FormField label="Email address" type="email" required maxLength={150} value={email} onChange={e=>setEmail(e.target.value)} autoComplete="email"/><button className={buttonClass} disabled={busy}>{busy?'Sending…':'Send reset link'}</button></form>
    <p className="text-xs text-slate-500 mt-4">Google-only accounts can recover access through <a href="https://accounts.google.com/signin/recovery" className="text-emerald-700 underline">Google account recovery</a>.</p>
    <Link to="/login" className="block mt-5 text-sm font-semibold text-emerald-700 hover:underline">← Back to sign in</Link>
  </FormCard></div>;
}
