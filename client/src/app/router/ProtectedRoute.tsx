import type { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { APP_ROUTES } from '../../shared/constants/routes';
import { tokenStorage } from '../../shared/lib/auth/tokenStorage';

interface ProtectedRouteProps {
  children: ReactNode;
}

export const ProtectedRoute = ({ children }: ProtectedRouteProps) => {
  const token = tokenStorage.getAccessToken();

  if (!token) {
    return <Navigate to={APP_ROUTES.login} replace />;
  }

  return <>{children}</>;
};
