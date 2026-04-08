import { AnimatePresence, motion } from 'framer-motion';
import type { CreateFileResponseDto } from '../../../services/api';
import Chat from '../../../components/Chat';
import DocumentList from '../../../components/DocumentList';
import Upload from '../../../components/Upload';
import type { DashboardTab } from '../types/dashboard';

interface DashboardContentProps {
  activeTab: DashboardTab;
  onUploadSuccess: (file: CreateFileResponseDto) => void;
}

export const DashboardContent = ({ activeTab, onUploadSuccess }: DashboardContentProps) => {
  return (
    <main className="dashboard-main">
      <AnimatePresence mode="wait">
        {activeTab === 'chat' && (
          <motion.section
            key="chat"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -10 }}
            transition={{ duration: 0.2 }}
            className="dashboard-view dashboard-view--chat"
          >
            <div className="dashboard-view__header">
              <h2>Chat Interface</h2>
              <p>Ask questions based on your uploaded documents.</p>
            </div>
            <Chat />
          </motion.section>
        )}

        {activeTab === 'library' && (
          <motion.section
            key="library"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -10 }}
            transition={{ duration: 0.2 }}
            className="dashboard-view dashboard-view--library"
          >
            <div className="dashboard-library-grid">
              <div>
                <div className="dashboard-view__header">
                  <h2>Data Sources</h2>
                  <p>Manage the AI's knowledge.</p>
                </div>
                <Upload onUploadSuccess={onUploadSuccess} />
              </div>

              <div className="dashboard-library-list">
                <div className="dashboard-view__header dashboard-view__header--spacer"><h2>Spacer</h2></div>
                <DocumentList />
              </div>
            </div>
          </motion.section>
        )}
      </AnimatePresence>
    </main>
  );
};
