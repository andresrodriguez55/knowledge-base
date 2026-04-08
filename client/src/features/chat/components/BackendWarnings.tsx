import { AnimatePresence, motion } from 'framer-motion';
import { AlertTriangle, X } from 'lucide-react';
import type { BackendWarning } from '../hooks/useBackendWarnings';

interface BackendWarningsProps {
  warnings: BackendWarning[];
  onDismiss: (id: string) => void;
}

export const BackendWarnings = ({ warnings, onDismiss }: BackendWarningsProps) => {
  return (
    <div
      style={{
        position: 'absolute',
        top: '16px',
        right: '16px',
        zIndex: 120,
        width: 'min(360px, calc(100% - 32px))',
        display: 'flex',
        flexDirection: 'column',
        gap: '10px',
        pointerEvents: 'none',
      }}
      aria-live="polite"
      aria-label="backend warnings"
    >
      <AnimatePresence>
        {warnings.map((warning) => (
          <motion.div
            key={warning.id}
            initial={{ opacity: 0, x: 24, scale: 0.98 }}
            animate={{ opacity: 1, x: 0, scale: 1 }}
            exit={{ opacity: 0, x: 24, scale: 0.98 }}
            transition={{ duration: 0.2 }}
            style={{
              pointerEvents: 'auto',
              borderRadius: '12px',
              border: '1px solid rgba(251, 146, 60, 0.35)',
              background: 'rgba(17, 24, 39, 0.95)',
              boxShadow: '0 12px 30px rgba(0, 0, 0, 0.35)',
              backdropFilter: 'blur(8px)',
              padding: '12px 14px',
            }}
            role="status"
          >
            <div style={{ display: 'flex', gap: '10px', alignItems: 'flex-start' }}>
              <AlertTriangle size={18} color="#fb923c" style={{ marginTop: '2px', flexShrink: 0 }} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <p style={{ margin: 0, color: '#fdba74', fontWeight: 600, fontSize: '0.9rem' }}>
                  {warning.title} ({warning.status})
                </p>
                <p style={{ margin: '4px 0 0', color: 'var(--text-secondary)', fontSize: '0.82rem', lineHeight: 1.45 }}>
                  {warning.description}
                </p>
              </div>
              <button
                type="button"
                onClick={() => onDismiss(warning.id)}
                aria-label="Dismiss warning"
                style={{
                  border: 'none',
                  background: 'transparent',
                  color: 'var(--text-secondary)',
                  cursor: 'pointer',
                  display: 'flex',
                  padding: 0,
                }}
              >
                <X size={16} />
              </button>
            </div>
          </motion.div>
        ))}
      </AnimatePresence>
    </div>
  );
};
