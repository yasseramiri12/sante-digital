import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Heart, Eye, EyeOff, Zap } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import type { UserRole } from '../../types';
import toast from 'react-hot-toast';
import { clsx } from 'clsx';

// Seeded by DataInitializer.java on first backend startup
const DEMO_CREDS: { role: UserRole; label: string; email: string; password: string; desc: string; color: string }[] = [
  { role: 'ADMIN',      label: 'Administrateur', email: 'admin@sante.ma',          password: 'Admin@123',   desc: 'Accès complet',        color: 'border-purple-200 bg-purple-50 hover:bg-purple-100 text-purple-700' },
  { role: 'MEDECIN',    label: 'Médecin',         email: 'k.mansouri@clinique.ma', password: 'Medecin@123', desc: 'Dr. MANSOURI Khalid',  color: 'border-blue-200   bg-blue-50   hover:bg-blue-100   text-blue-700'   },
  { role: 'PATIENT',    label: 'Patient',          email: 'hamid.benali@gmail.com', password: 'Patient@123', desc: 'BENALI Hamid',         color: 'border-green-200  bg-green-50  hover:bg-green-100  text-green-700'  },
  { role: 'PHARMACIEN', label: 'Pharmacien',       email: 'h.ouali@pharma.ma',      password: 'Pharma@123',  desc: 'Hassan Ouali',         color: 'border-orange-200 bg-orange-50 hover:bg-orange-100 text-orange-700' },
];

const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail]       = useState('');
  const [password, setPassword] = useState('');
  const [showPwd, setShowPwd]   = useState(false);
  const [loading, setLoading]   = useState(false);

  const doLogin = async (e: string, p: string) => {
    setLoading(true);
    try {
      await login(e, p);
      toast.success('Connexion réussie');
      navigate('/dashboard');
    } catch (err: unknown) {
      toast.error((err as Error).message ?? 'Erreur de connexion');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email || !password) { toast.error('Email et mot de passe requis'); return; }
    doLogin(email, password);
  };

  const handleQuickLogin = (creds: { email: string; password: string }) => {
    setEmail(creds.email);
    setPassword(creds.password);
    doLogin(creds.email, creds.password);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-brand-900 to-slate-800 flex items-center justify-center p-4">
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute -top-40 -right-40 w-96 h-96 bg-brand-600/20 rounded-full blur-3xl" />
        <div className="absolute -bottom-40 -left-40 w-96 h-96 bg-purple-600/20 rounded-full blur-3xl" />
      </div>

      <div className="relative w-full max-w-md">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-brand-600 mb-4 shadow-xl">
            <Heart size={28} className="text-white" />
          </div>
          <h1 className="text-2xl font-bold text-white">SanteDigital</h1>
          <p className="text-slate-400 text-sm mt-1">Système de Santé Digital Intégré</p>
        </div>

        <div className="bg-white rounded-2xl shadow-2xl p-8">
          <h2 className="text-xl font-bold text-slate-900 mb-1">Connexion</h2>
          <p className="text-sm text-slate-500 mb-6">Entrez vos identifiants pour accéder à votre espace</p>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="label">Adresse email</label>
              <input
                type="email"
                value={email}
                onChange={e => setEmail(e.target.value)}
                placeholder="votre@email.ma"
                className="input"
                autoComplete="email"
              />
            </div>
            <div>
              <label className="label">Mot de passe</label>
              <div className="relative">
                <input
                  type={showPwd ? 'text' : 'password'}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder="••••••••"
                  className="input pr-10"
                  autoComplete="current-password"
                />
                <button
                  type="button"
                  onClick={() => setShowPwd(s => !s)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600"
                >
                  {showPwd ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <button type="submit" className="btn-primary w-full justify-center py-2.5" disabled={loading}>
              {loading ? 'Connexion en cours…' : 'Se connecter'}
            </button>
          </form>

          <div className="flex items-center gap-3 my-6">
            <div className="flex-1 h-px bg-slate-200" />
            <div className="flex items-center gap-1 text-xs text-slate-400 font-medium">
              <Zap size={11} className="text-amber-400" />
              Comptes de démonstration
            </div>
            <div className="flex-1 h-px bg-slate-200" />
          </div>

          <div className="grid grid-cols-2 gap-2">
            {DEMO_CREDS.map(c => (
              <button
                key={c.role}
                onClick={() => handleQuickLogin(c)}
                disabled={loading}
                className={clsx(
                  'text-left p-3 rounded-xl border-2 transition-all duration-150 cursor-pointer disabled:opacity-50',
                  c.color,
                )}
              >
                <p className="text-xs font-bold">{c.label}</p>
                <p className="text-[10px] opacity-75 mt-0.5 truncate">{c.desc}</p>
                <p className="text-[9px] opacity-50 mt-0.5 truncate">{c.email}</p>
              </button>
            ))}
          </div>

          <p className="text-center text-xs text-slate-400 mt-5">
            Authentification JWT — données réelles
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
