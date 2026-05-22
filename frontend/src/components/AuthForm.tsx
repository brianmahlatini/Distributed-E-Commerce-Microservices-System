import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import type { Session, UserRole } from '../types/domain';
import { Brand } from './Brand';
import { Notice } from './Notice';

type AuthMode = 'login' | 'register';

interface AuthFormProps {
  mode: AuthMode;
  message: string;
  setMessage: (message: string) => void;
}

export function AuthForm({ mode, message, setMessage }: AuthFormProps) {
  const navigate = useNavigate();
  const { setAuthenticatedSession } = useAuth();
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'BUYER' as UserRole });

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const path = mode === 'login' ? '/api/users/login' : '/api/users/register';
    const body = mode === 'login'
      ? { email: form.email, password: form.password }
      : form;

    try {
      const session = await api<Session>(path, { method: 'POST', body: JSON.stringify(body) });
      setAuthenticatedSession(session);
      navigate('/dashboard');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Authentication failed');
    }
  }

  return (
    <div className="auth-card">
      <Brand compact />
      <div className="segmented">
        <button className={mode === 'login' ? 'active' : ''} onClick={() => navigate('/login')}>Login</button>
        <button className={mode === 'register' ? 'active' : ''} onClick={() => navigate('/register')}>Register</button>
      </div>
      <form onSubmit={submit} className="form">
        {mode === 'register' && <input placeholder="Full name" value={form.name} onChange={event => setForm({ ...form, name: event.target.value })} required />}
        <input placeholder="Email" type="email" value={form.email} onChange={event => setForm({ ...form, email: event.target.value })} required />
        <input placeholder="Password" type="password" value={form.password} onChange={event => setForm({ ...form, password: event.target.value })} required />
        {mode === 'register' && (
          <select value={form.role} onChange={event => setForm({ ...form, role: event.target.value as UserRole })}>
            <option value="ADMIN">Admin</option>
            <option value="BUYER">Buyer</option>
            <option value="SELLER">Seller</option>
          </select>
        )}
        <button className="primary" type="submit">{mode === 'login' ? 'Login' : 'Create account'}</button>
      </form>
      <Notice slim>{message}</Notice>
    </div>
  );
}

