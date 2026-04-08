import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../../../services/api';
import { APP_ROUTES } from '../../../shared/constants/routes';
import { tokenStorage } from '../../../shared/lib/auth/tokenStorage';

interface LoginFormState {
  username: string;
  password: string;
}

export const useLoginForm = () => {
  const navigate = useNavigate();
  const [form, setForm] = useState<LoginFormState>({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const updateField = (field: keyof LoginFormState, value: string) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const submit = async (e: FormEvent) => {
    e.preventDefault();

    if (!form.username || !form.password) {
      setError('Please fill out all fields.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const { accessToken, refreshToken } = await authService.login(form.username, form.password);
      tokenStorage.setTokens({ accessToken, refreshToken });
      navigate(APP_ROUTES.dashboard);
    } catch (err: unknown) {
      const message = typeof err === 'object' && err !== null && 'response' in err
        ? (err as { response?: { data?: { message?: string } } }).response?.data?.message
        : undefined;
      setError(message || 'Authentication failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return {
    form,
    error,
    loading,
    updateField,
    submit,
  };
};
