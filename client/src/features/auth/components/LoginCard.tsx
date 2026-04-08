import type { FormEvent } from 'react';
import { motion } from 'framer-motion';
import { Lock, LogIn, ServerCrash, User } from 'lucide-react';

interface LoginCardProps {
  username: string;
  password: string;
  error: string;
  loading: boolean;
  onUsernameChange: (value: string) => void;
  onPasswordChange: (value: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export const LoginCard = ({
  username,
  password,
  error,
  loading,
  onUsernameChange,
  onPasswordChange,
  onSubmit,
}: LoginCardProps) => {
  return (
    <div className="login-page">
      <motion.div
        initial={{ opacity: 0, scale: 0.95, y: 20 }}
        animate={{ opacity: 1, scale: 1, y: 0 }}
        transition={{ duration: 0.5, ease: 'easeOut' }}
        className="glass-panel login-card"
      >
        <div className="login-card__blur" />

        <div className="login-card__header">
          <div className="login-card__logo">
            <ServerCrash size={36} color="var(--accent-color)" />
          </div>
          <h1>Knowledge Copilot</h1>
          <p>Login to access your workspace</p>
        </div>

        <form onSubmit={onSubmit} className="login-card__form">
          {error && (
            <motion.div initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: 'auto' }} className="login-card__error">
              {error}
            </motion.div>
          )}

          <div className="login-card__input-wrap">
            <span className="login-card__input-icon"><User size={18} /></span>
            <input
              type="text"
              className="input-field login-card__input"
              placeholder="Username"
              value={username}
              onChange={(e) => onUsernameChange(e.target.value)}
            />
          </div>

          <div className="login-card__input-wrap">
            <span className="login-card__input-icon"><Lock size={18} /></span>
            <input
              type="password"
              className="input-field login-card__input"
              placeholder="Password"
              value={password}
              onChange={(e) => onPasswordChange(e.target.value)}
            />
          </div>

          <button type="submit" className="btn-primary login-card__submit" disabled={loading}>
            {loading ? (
              <motion.div
                animate={{ rotate: 360 }}
                transition={{ repeat: Infinity, duration: 1, ease: 'linear' }}
                className="login-card__spinner"
              />
            ) : (
              <>
                <span>Sign In</span>
                <LogIn size={18} />
              </>
            )}
          </button>
        </form>
      </motion.div>
    </div>
  );
};
