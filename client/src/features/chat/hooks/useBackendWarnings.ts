import { useCallback, useMemo, useState } from 'react';

export interface BackendWarning {
  id: string;
  title: string;
  description: string;
  status: number;
}

const WARNING_TIMEOUT_MS = 6000;

const buildMessage = (status: number) => {
  if (status >= 500) {
    return {
      title: 'Server error',
      description: 'The server failed to process this request. Please try again in a moment.',
    };
  }

  return {
    title: 'Request error',
    description: 'The server rejected this request. Please review your input and try again.',
  };
};

export const useBackendWarnings = () => {
  const [warnings, setWarnings] = useState<BackendWarning[]>([]);

  const removeWarning = useCallback((id: string) => {
    setWarnings((prev) => prev.filter((warning) => warning.id !== id));
  }, []);

  const pushWarning = useCallback((status: number) => {
    if (status < 400) return;

    const details = buildMessage(status);
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;

    setWarnings((prev) => [
      ...prev,
      {
        id,
        status,
        title: details.title,
        description: details.description,
      },
    ]);

    window.setTimeout(() => {
      setWarnings((prev) => prev.filter((warning) => warning.id !== id));
    }, WARNING_TIMEOUT_MS);
  }, []);

  return useMemo(
    () => ({
      warnings,
      pushWarning,
      removeWarning,
    }),
    [warnings, pushWarning, removeWarning]
  );
};
