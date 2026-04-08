import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService, type CreateFileResponseDto } from '../../../services/api';
import { APP_ROUTES } from '../../../shared/constants/routes';
import { tokenStorage } from '../../../shared/lib/auth/tokenStorage';
import type { DashboardTab } from '../types/dashboard';

export const useDashboardShell = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState<DashboardTab>('chat');

  const handleLogout = async () => {
    const tokens = tokenStorage.getTokens();

    if (tokens) {
      try {
        await authService.logout(tokens.accessToken, tokens.refreshToken);
      } catch (error) {
        console.error('Logout failed', error);
      }
    }

    tokenStorage.clear();
    navigate(APP_ROUTES.login);
  };

  const handleUploadSuccess = (newFile: CreateFileResponseDto) => {
    window.dispatchEvent(new CustomEvent('documentUploaded', { detail: newFile }));
  };

  return {
    activeTab,
    setActiveTab,
    handleLogout,
    handleUploadSuccess,
  };
};
