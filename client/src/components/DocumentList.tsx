import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { FileText, Database, ChevronLeft, ChevronRight, Loader2, Search, Download, Trash2 } from 'lucide-react';
import { documentService } from '../services/api';
import type { DocumentDto, Page, CreateFileResponseDto } from '../services/api';

const DocumentList: React.FC = () => {
  const [page, setPage] = useState<Page<DocumentDto> | null>(null);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [activeSearch, setActiveSearch] = useState('');
  
  const activeIdsRef = React.useRef<number[]>([]);

  const fetchDocuments = async (pageIndex: number, name?: string) => {
    setLoading(true);
    try {
      const data = await documentService.getAll(pageIndex, 6, name);
      setPage(data);
    } catch (err) {
      console.error("Failed to fetch documents", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDocuments(currentPage, activeSearch);
  }, [currentPage, activeSearch]);

  // Listen to new uploads
  useEffect(() => {
    const handleUpload = (e: Event) => {
      const customEvent = e as CustomEvent<CreateFileResponseDto>;
      const newFile = customEvent.detail;
      const doc: DocumentDto = {
        id: newFile.id,
        name: newFile.name,
        size: newFile.size,
        extension: newFile.name.split('.').pop() || '',
        statusCode: newFile.statusCode
      };
      
      setPage(prev => {
         if (!prev) return prev;
         return { ...prev, content: [doc, ...prev.content] };
      });
    };
    
    window.addEventListener('documentUploaded', handleUpload);
    return () => window.removeEventListener('documentUploaded', handleUpload);
  }, []);

  // 300ms Short Polling Logic
  useEffect(() => {
    activeIdsRef.current = page?.content
      .filter(doc => (doc.statusCode === 'PROCESSING' || doc.statusCode === 'UPLOADED') && doc.id != null)
      .map(doc => doc.id!) || [];
  }, [page?.content]);

  useEffect(() => {
    const intervalId = setInterval(async () => {
         const ids = activeIdsRef.current;
         if (ids.length === 0) return;
         try {
           const statuses = await documentService.getStatuses(ids);
           setPage(prev => {
             if (!prev) return prev;
             
             let didUpdate = false;
             const updatedContent = prev.content.map(doc => {
               if (!doc.id) return doc;
               
               const statusUpdate = statuses.find(s => s.id === doc.id);
               if (statusUpdate) {
                 if (doc.statusCode !== statusUpdate.status || 
                     doc.totalChunks !== statusUpdate.totalChunks || 
                     doc.processedChunks !== statusUpdate.processedChunks) {
                   didUpdate = true;
                   return {
                     ...doc,
                     statusCode: statusUpdate.status,
                     totalChunks: statusUpdate.totalChunks,
                     processedChunks: statusUpdate.processedChunks
                   };
                 }
               }
               return doc;
             });
             
             if (!didUpdate) return prev;
             return { ...prev, content: updatedContent };
           });
         } catch (e) {
           console.error('Failed to fetch statuses during polling', e);
         }
    }, 300);

    return () => clearInterval(intervalId);
  }, []);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setCurrentPage(0); // Reset to first page on new search
    setActiveSearch(searchQuery.trim());
  };

  const handleDelete = async (id: number) => {
    try {
      await documentService.delete(id);
      setPage(prev => {
        if (!prev) return prev;
        return {
          ...prev,
          content: prev.content.filter(doc => doc.id !== id),
          totalElements: prev.totalElements - 1
        };
      });
    } catch (err) {
      console.error("Failed to delete document", err);
    }
  };

  const formatSize = (bytes?: number) => {
    if (bytes === undefined || bytes === null || isNaN(bytes)) return 'Unknown Size';
    if (bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
  };

  const getStatusColor = (status?: string) => {
    switch(status) {
      case 'COMPLETED': return 'var(--success-color)';
      case 'PROCESSING': return 'var(--accent-color)';
      case 'FAILED': return 'var(--error-color)';
      case 'UPLOADED': return 'var(--text-secondary)';
      default: return 'var(--text-secondary)';
    }
  };

  const getStatusLabel = (status?: string) => {
    if (!status) return 'Unknown';
    return status.charAt(0) + status.slice(1).toLowerCase();
  };

  return (
    <div className="glass-panel" style={{ display: 'flex', flexDirection: 'column', flex: 1, overflow: 'hidden' }}>
      
      {/* Header & Search */}
      <div style={{ padding: '24px', borderBottom: '1px solid var(--panel-border)', display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '16px' }}>
        <h3 style={{ fontSize: '1.1rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '8px', margin: 0 }}>
          <Database size={20} color="var(--accent-color)" />
          Knowledge Library
        </h3>
        
        <form onSubmit={handleSearch} style={{ display: 'flex', alignItems: 'center', background: 'rgba(13, 17, 23, 0.6)', borderRadius: '8px', border: '1px solid var(--panel-border)', padding: '4px 12px', minWidth: '300px' }}>
          <Search size={16} color="var(--text-secondary)" />
          <input 
            type="text" 
            placeholder="Search by name..." 
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            style={{ background: 'transparent', border: 'none', color: 'var(--text-primary)', padding: '8px', outline: 'none', flex: 1, fontSize: '0.9rem' }}
          />
          <button type="submit" style={{ display: 'none' }}>Search</button>
        </form>
      </div>

      {/* List Area */}
      <div style={{ flex: 1, overflowY: 'auto', padding: '24px' }}>
        {loading ? (
          <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%', color: 'var(--text-secondary)' }}>
            <Loader2 size={32} className="animate-spin" />
          </div>
        ) : page && page.content && page.content.length > 0 ? (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '16px' }}>
            {page.content.map((doc, i) => (
              <motion.div 
                key={i} 
                initial={{ opacity: 0, scale: 0.95 }} animate={{ opacity: 1, scale: 1 }} transition={{ delay: i * 0.05 }}
                style={{ display: 'flex', alignItems: 'center', gap: '16px', padding: '16px', background: 'var(--bg-color)', borderRadius: '12px', border: '1px solid var(--panel-border)', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}
              >
                <div style={{ padding: '12px', background: 'rgba(88, 166, 255, 0.1)', borderRadius: '10px', color: 'var(--accent-color)' }}>
                  <FileText size={24} />
                </div>
                <div style={{ flex: 1, overflow: 'hidden' }}>
                  <div style={{ fontWeight: 500, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis', fontSize: '0.95rem' }} title={doc.name || 'Unknown Document'}>
                    {doc.name || 'Unknown Document'}
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginTop: '6px', fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                    {doc.extension && <span style={{ textTransform: 'uppercase', background: 'rgba(255,255,255,0.05)', padding: '2px 6px', borderRadius: '4px' }}>{doc.extension}</span>}
                    <span style={{ display: 'flex', alignItems: 'center' }}>{formatSize(doc.size)}</span>
                    
                    {doc.statusCode && (
                      <span style={{ display: 'flex', alignItems: 'center', gap: '6px', color: getStatusColor(doc.statusCode), background: 'rgba(255,255,255,0.03)', padding: '2px 6px', borderRadius: '4px' }}>
                        <div style={{ width: '6px', height: '6px', borderRadius: '50%', backgroundColor: getStatusColor(doc.statusCode) }}></div>
                        <span style={{ fontWeight: 500, letterSpacing: '0.5px' }}>{getStatusLabel(doc.statusCode)}</span>
                      </span>
                    )}

                    {(doc.statusCode === 'PROCESSING' || doc.statusCode === 'UPLOADED' || doc.statusCode === 'FAILED') && doc.totalChunks != null && doc.processedChunks != null && doc.totalChunks > 0 && (
                      <span style={{ display: 'flex', alignItems: 'center', gap: '8px', width: '100%', marginTop: '4px' }}>
                        <div style={{ flex: 1, height: '4px', background: 'rgba(255,255,255,0.1)', borderRadius: '2px', overflow: 'hidden', position: 'relative' }}>
                           <div style={{ position: 'absolute', top: 0, left: 0, height: '100%', width: `${Math.min(100, Math.round((doc.processedChunks / doc.totalChunks) * 100))}%`, background: doc.statusCode === 'FAILED' ? 'var(--error-color)' : 'var(--accent-color)', transition: 'width 0.3s ease-out' }}></div>
                        </div>
                        <span style={{ fontSize: '0.75rem', fontFamily: 'monospace', color: 'var(--text-secondary)' }}>
                          {doc.processedChunks}/{doc.totalChunks}
                        </span>
                      </span>
                    )}
                  </div>
                </div>
                
                <div style={{ display: 'flex', gap: '8px', marginLeft: 'auto' }}>
                  {doc.id && (
                    <button
                      onClick={(e) => { e.stopPropagation(); documentService.downloadDocument(doc.id!, doc.name); }}
                      style={{ background: 'rgba(255,255,255,0.05)', border: 'none', borderRadius: '8px', width: '32px', height: '32px', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-primary)', cursor: 'pointer', transition: 'all 0.2s' }}
                      onMouseOver={(e) => { e.currentTarget.style.background = 'rgba(88, 166, 255, 0.15)'; e.currentTarget.style.color = 'var(--accent-color)'; }}
                      onMouseOut={(e) => { e.currentTarget.style.background = 'rgba(255,255,255,0.05)'; e.currentTarget.style.color = 'var(--text-primary)'; }}
                      title="Download File"
                    >
                      <Download size={16} />
                    </button>
                  )}
                  {doc.id && (
                    <button
                      onClick={(e) => { e.stopPropagation(); handleDelete(doc.id!); }}
                      style={{ background: 'rgba(255,255,255,0.05)', border: 'none', borderRadius: '8px', width: '32px', height: '32px', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-secondary)', cursor: 'pointer', transition: 'all 0.2s' }}
                      onMouseOver={(e) => { e.currentTarget.style.background = 'rgba(239, 68, 68, 0.1)'; e.currentTarget.style.color = '#ef4444'; }}
                      onMouseOut={(e) => { e.currentTarget.style.background = 'rgba(255,255,255,0.05)'; e.currentTarget.style.color = 'var(--text-secondary)'; }}
                      title="Delete File"
                    >
                      <Trash2 size={16} />
                    </button>
                  )}
                </div>
              </motion.div>
            ))}
          </div>
        ) : (
           <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'var(--text-secondary)' }}>
             <Database size={48} style={{ opacity: 0.2, marginBottom: '16px' }} />
             <p style={{ fontSize: '1.1rem', fontWeight: 500, color: 'var(--text-primary)' }}>No documents found.</p>
             <p style={{ fontSize: '0.9rem', marginTop: '4px' }}>{activeSearch ? `No matches for "${activeSearch}"` : 'Your knowledge base is currently empty.'}</p>
           </div>
        )}
      </div>

      {/* Pagination Container */}
      {page && page.totalPages > 1 && (
        <div style={{ padding: '16px 24px', borderTop: '1px solid var(--panel-border)', background: 'rgba(0,0,0,0.2)', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <span style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>
            Showing page <span style={{ color: 'var(--text-primary)', fontWeight: 600 }}>{page.number + 1}</span> of {page.totalPages}
          </span>
          <div style={{ display: 'flex', gap: '8px' }}>
            <button 
              onClick={() => setCurrentPage(p => Math.max(0, p - 1))} 
              disabled={page.number === 0 || loading}
              style={{ background: page.number === 0 ? 'rgba(255,255,255,0.05)' : 'var(--accent-color)', border: 'none', color: page.number === 0 ? 'var(--text-secondary)' : '#fff', padding: '8px 12px', borderRadius: '6px', cursor: page.number === 0 ? 'not-allowed' : 'pointer', transition: 'all 0.2s', display: 'flex', alignItems: 'center', gap: '4px' }}
            >
              <ChevronLeft size={16} /> Prev
            </button>
            <button 
              onClick={() => setCurrentPage(p => Math.min(page.totalPages - 1, p + 1))} 
              disabled={page.number >= page.totalPages - 1 || loading}
              style={{ background: page.number >= page.totalPages - 1 ? 'rgba(255,255,255,0.05)' : 'var(--accent-color)', border: 'none', color: page.number >= page.totalPages - 1 ? 'var(--text-secondary)' : '#fff', padding: '8px 12px', borderRadius: '6px', cursor: page.number >= page.totalPages - 1 ? 'not-allowed' : 'pointer', transition: 'all 0.2s', display: 'flex', alignItems: 'center', gap: '4px' }}
            >
              Next <ChevronRight size={16} />
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default DocumentList;
