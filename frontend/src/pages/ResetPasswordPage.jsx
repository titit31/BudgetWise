import React,{useState,useEffect} from 'react';
import {Link,useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';
import api from '../api/apiClient';
import {FormCard, FormField, Message, buttonClass, errorText,validateNew} from '../components/AccountForm';

export default function ResetPasswordPage(){
  const [token] = useState(()=>new URLSearchParams(window.location.hash.slice(1)).get('token') || '');
  const [password,setPassword]=useState(''); const [confirm,setConfirm]=useState('');
  const [error,setError]=useState(''); const [busy,setBusy]=useState(false);
  const {checkAuth}=useAuth(); const navigate=useNavigate();
  // Remove the token from the visible address bar as soon as it is captured.
  useEffect(()=>{if(window.location.hash) window.history.replaceState(window.history.state,'',window.location.pathname+window.location.search);},[]);
  async function submit(e){e.preventDefault();setError('');const invalid=validateNew(password,confirm);if(invalid){setError(invalid);return;}setBusy(true);
    try {await api.get('/api/auth/csrf');const {data}=await api.post('/api/auth/reset-password',{token,newPassword:password,confirmPassword:confirm});setPassword('');setConfirm('');await checkAuth();navigate('/login',{replace:true,state:{message:data.message}});}
    catch(err){setError(errorText(err));}finally{setBusy(false);}
  }
  const validToken=/^[A-Za-z0-9_-]{43}$/.test(token);
  return <div className="max-w-md mx-auto px-4 py-12"><FormCard title="Reset your password" subtitle="Choose a new password for your BudgetWise account.">
    {!validToken ? <Message error="This reset link is missing or invalid. Request a new one."/> : <form onSubmit={submit} className="space-y-4" noValidate><Message error={error}/><FormField label="New password (at least 8 characters)" type="password" autoComplete="new-password" required value={password} onChange={e=>setPassword(e.target.value)}/><FormField label="Confirm new password" type="password" autoComplete="new-password" required value={confirm} onChange={e=>setConfirm(e.target.value)}/><button className={buttonClass} disabled={busy}>{busy?'Resetting…':'Reset password'}</button></form>}
    <Link to="/forgot-password" className="block mt-5 text-sm font-semibold text-emerald-700 hover:underline">Request another reset link</Link><Link to="/login" className="block mt-3 text-sm text-slate-600 hover:underline">Back to sign in</Link>
  </FormCard></div>;
}
