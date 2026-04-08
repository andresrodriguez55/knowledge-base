import { DashboardContent } from '../components/DashboardContent';
import { DashboardSidebar } from '../components/DashboardSidebar';
import { useDashboardShell } from '../hooks/useDashboardShell';

const DashboardPage = () => {
  const { activeTab, setActiveTab, handleLogout, handleUploadSuccess } = useDashboardShell();

  return (
    <div className="dashboard-shell">
      <DashboardSidebar activeTab={activeTab} onTabChange={setActiveTab} onLogout={handleLogout} />
      <DashboardContent activeTab={activeTab} onUploadSuccess={handleUploadSuccess} />
    </div>
  );
};

export default DashboardPage;
