import { LoginCard } from '../components/LoginCard';
import { useLoginForm } from '../hooks/useLoginForm';

const LoginPage = () => {
  const { form, error, loading, updateField, submit } = useLoginForm();

  return (
    <LoginCard
      username={form.username}
      password={form.password}
      error={error}
      loading={loading}
      onUsernameChange={(value) => updateField('username', value)}
      onPasswordChange={(value) => updateField('password', value)}
      onSubmit={submit}
    />
  );
};

export default LoginPage;
