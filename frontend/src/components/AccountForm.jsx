import React from 'react';

export const inputClass = 'w-full px-4 py-2.5 text-sm bg-slate-50 border border-slate-300 rounded-xl focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-500';
export const buttonClass = 'w-full py-2.5 px-4 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-xl disabled:opacity-50 text-sm';
export function FormField({label, ...props}) {
  return <label className="block text-sm font-semibold text-slate-700">{label}<input className={inputClass + ' mt-1.5'} {...props}/></label>;
}
export function Message({error, success}) {
  if (!error && !success) return null;
  return <div role={error ? 'alert' : 'status'} className={'p-3 rounded-xl text-sm border ' + (error ? 'bg-rose-50 text-rose-800 border-rose-200' : 'bg-emerald-50 text-emerald-800 border-emerald-200')}>{error || success}</div>;
}
export function errorText(err) {
  return err.validationErrors ? Object.values(err.validationErrors).join(' ') : err.message || 'Request failed.';
}
export function validateNew(password, confirm) {
  if (password.length < 8 || !password.trim() || new TextEncoder().encode(password).length > 72) return 'Password must contain at least 8 characters and at most 72 UTF-8 bytes.';
  if (password !== confirm) return 'Passwords do not match.';
  return '';
}
export function FormCard({title, subtitle, children}) {
  return <section className="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 sm:p-8"><h1 className="text-2xl font-bold text-slate-900">{title}</h1><p className="text-sm text-slate-500 mt-2 mb-6">{subtitle}</p>{children}</section>;
}
