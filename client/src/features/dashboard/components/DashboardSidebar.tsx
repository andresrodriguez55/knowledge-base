import { Library, LogOut, MessageSquare, ServerCrash } from 'lucide-react';
import type { DashboardTab } from '../types/dashboard';

interface DashboardSidebarProps {
  activeTab: DashboardTab;
  onTabChange: (tab: DashboardTab) => void;
  onLogout: () => Promise<void>;
}

export const DashboardSidebar = ({ activeTab, onTabChange, onLogout }: DashboardSidebarProps) => {
  return (
    <aside className="dashboard-sidebar">
      <div className="dashboard-sidebar__brand">
        <div className="dashboard-sidebar__brand-icon"><ServerCrash size={24} color="#fff" /></div>
        <h1>Knowledge Copilot</h1>
      </div>

      <nav className="dashboard-sidebar__nav">
        <button
          onClick={() => onTabChange('chat')}
          className={`dashboard-sidebar__tab ${activeTab === 'chat' ? 'dashboard-sidebar__tab--active' : ''}`}
        >
          <MessageSquare size={20} />
          Chat Assistant
        </button>

        <button
          onClick={() => onTabChange('library')}
          className={`dashboard-sidebar__tab ${activeTab === 'library' ? 'dashboard-sidebar__tab--active' : ''}`}
        >
          <Library size={20} />
          Knowledge Base
        </button>
      </nav>

      <div className="dashboard-sidebar__footer">
        <button onClick={onLogout} className="dashboard-sidebar__logout">
          <LogOut size={20} /> Logout
        </button>
      </div>
    </aside>
  );
};
