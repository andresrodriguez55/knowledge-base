import React, { useState, useRef, useEffect, useCallback } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { UploadCloud, FileType, CheckCircle, AlertCircle, Tag, X, Search, ChevronDown } from 'lucide-react';
import { documentService, tagService, ldapGroupService } from '../services/api';
import type { CreateFileResponseDto, GetAllTagResponseDto, GeatAllLdapGroupResponseDto } from '../services/api';

interface UploadProps {
  onUploadSuccess?: (newFile: CreateFileResponseDto) => void;
}

const Upload: React.FC<UploadProps> = ({ onUploadSuccess }) => {
  const [dragActive, setDragActive] = useState(false);
  const [file, setFile] = useState<File | null>(null);
  const [status, setStatus] = useState<'idle' | 'uploading' | 'success' | 'error'>('idle');
  const [errorMessage, setErrorMessage] = useState('');
  const [serverFileStatus, setServerFileStatus] = useState<string>('');
  const inputRef = useRef<HTMLInputElement>(null);

  // Tag state
  const [selectedTags, setSelectedTags] = useState<GetAllTagResponseDto[]>([]);
  const [tagSearch, setTagSearch] = useState('');
  const [tagResults, setTagResults] = useState<GetAllTagResponseDto[]>([]);
  const [tagDropdownOpen, setTagDropdownOpen] = useState(false);
  const [tagLoading, setTagLoading] = useState(false);
  const tagContainerRef = useRef<HTMLDivElement>(null);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  // Infinite scroll state for tags
  const [tagPage, setTagPage] = useState(0);
  const [hasMoreTags, setHasMoreTags] = useState(true);

  // Group state
  const [selectedGroups, setSelectedGroups] = useState<GeatAllLdapGroupResponseDto[]>([]);
  const [groupSearch, setGroupSearch] = useState('');
  const [groupResults, setGroupResults] = useState<GeatAllLdapGroupResponseDto[]>([]);
  const [groupDropdownOpen, setGroupDropdownOpen] = useState(false);
  const [groupLoading, setGroupLoading] = useState(false);
  const groupContainerRef = useRef<HTMLDivElement>(null);
  const groupDebounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  // Infinite scroll state for groups
  const [groupPage, setGroupPage] = useState(0);
  const [hasMoreGroups, setHasMoreGroups] = useState(true);

  // Close tag dropdown on outside click
  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (tagContainerRef.current && !tagContainerRef.current.contains(e.target as Node)) {
        setTagDropdownOpen(false);
      }
      if (groupContainerRef.current && !groupContainerRef.current.contains(e.target as Node)) {
        setGroupDropdownOpen(false);
      }
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  const fetchTags = useCallback(async (search: string, page: number, isAppend: boolean) => {
    setTagLoading(true);
    try {
      const data = await tagService.getAll(search || undefined, page);
      const selectedIds = new Set(selectedTags.map(t => t.id));
      const filteredResults = data.content.filter(t => !selectedIds.has(t.id));
      
      setTagResults(prev => isAppend ? [...prev, ...filteredResults] : filteredResults);
      setHasMoreTags(!data.last);
    } catch {
      if (!isAppend) setTagResults([]);
      setHasMoreTags(false);
    } finally {
      setTagLoading(false);
    }
  }, [selectedTags]);

  // Handle scroll in tag dropdown
  const handleTagScroll = (e: React.UIEvent<HTMLDivElement>) => {
    const { scrollTop, scrollHeight, clientHeight } = e.currentTarget;
    if (scrollHeight - scrollTop <= clientHeight + 20 && hasMoreTags && !tagLoading) {
      setTagPage(prev => prev + 1);
    }
  };

  // Reset and fetch tags when search changes or dropdown opens
  useEffect(() => {
    if (!tagDropdownOpen) return;
    if (debounceRef.current) clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      setTagPage(0);
      setHasMoreTags(true);
      fetchTags(tagSearch, 0, false);
    }, 250);
  }, [tagSearch, tagDropdownOpen, fetchTags]);

  // Fetch more tags when page increments
  useEffect(() => {
    if (tagPage > 0 && tagDropdownOpen) {
      fetchTags(tagSearch, tagPage, true);
    }
  }, [tagPage, tagDropdownOpen, tagSearch, fetchTags]);

  const openTagDropdown = () => {
    setTagDropdownOpen(true);
    // Initial fetch is handled by useEffect
  };

  const selectTag = (tag: GetAllTagResponseDto) => {
    setSelectedTags(prev => [...prev, tag]);
    setTagResults(prev => prev.filter(t => t.id !== tag.id));
    setTagSearch('');
  };

  const removeTag = (tagId: number) => {
    setSelectedTags(prev => prev.filter(t => t.id !== tagId));
  };

  const fetchGroups = useCallback(async (page: number, isAppend: boolean) => {
    setGroupLoading(true);
    try {
      const data = await ldapGroupService.getNotBelonging(page);
      const selectedIds = new Set(selectedGroups.map(g => g.id));
      const filteredResults = data.content.filter(g => !selectedIds.has(g.id));
      
      setGroupResults(prev => isAppend ? [...prev, ...filteredResults] : filteredResults);
      setHasMoreGroups(!data.last);
    } catch {
      if (!isAppend) setGroupResults([]);
      setHasMoreGroups(false);
    } finally {
      setGroupLoading(false);
    }
  }, [selectedGroups]);

  const handleGroupScroll = (e: React.UIEvent<HTMLDivElement>) => {
    const { scrollTop, scrollHeight, clientHeight } = e.currentTarget;
    if (scrollHeight - scrollTop <= clientHeight + 20 && hasMoreGroups && !groupLoading) {
      setGroupPage(prev => prev + 1);
    }
  };

  useEffect(() => {
    if (!groupDropdownOpen) return;
    if (groupDebounceRef.current) clearTimeout(groupDebounceRef.current);
    groupDebounceRef.current = setTimeout(() => {
      setGroupPage(0);
      setHasMoreGroups(true);
      fetchGroups(0, false);
    }, 250);
  }, [groupSearch, groupDropdownOpen, fetchGroups]);

  useEffect(() => {
    if (groupPage > 0 && groupDropdownOpen) {
      fetchGroups(groupPage, true);
    }
  }, [groupPage, groupDropdownOpen, fetchGroups]);

  const selectGroup = (group: GeatAllLdapGroupResponseDto) => {
    setSelectedGroups(prev => [...prev, group]);
    setGroupResults(prev => prev.filter(g => g.id !== group.id));
    setGroupSearch('');
  };

  const removeGroup = (groupId: number) => {
    setSelectedGroups(prev => prev.filter(g => g.id !== groupId));
  };

  const handleDrag = (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') setDragActive(true);
    else if (e.type === 'dragleave') setDragActive(false);
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      setFile(e.dataTransfer.files[0]);
      setStatus('idle');
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    e.preventDefault();
    if (e.target.files && e.target.files[0]) {
      setFile(e.target.files[0]);
      setStatus('idle');
    }
  };

  const handleUpload = async () => {
    if (!file) return;
    setStatus('uploading');
    try {
      const tagIds = selectedTags.map(t => t.id);
      const groupIds = selectedGroups.map(g => g.id);
      const res = await documentService.upload(file, tagIds, groupIds);
      setServerFileStatus(res.statusCode || '');
      setStatus('success');
      setFile(null);
      setSelectedTags([]);
      setSelectedGroups([]);
      setTagSearch('');
      setGroupSearch('');
      if (onUploadSuccess) onUploadSuccess(res);
      setTimeout(() => {
        setStatus('idle');
        setServerFileStatus('');
      }, 4000);
    } catch (err: any) {
      setStatus('error');
      setErrorMessage(err.response?.data?.message || 'Error uploading document');
    }
  };

  return (
    <div className="glass-panel" style={{ padding: '24px', display: 'flex', flexDirection: 'column', gap: '20px' }}>
      {/* Header */}
      <div>
        <h2 style={{ fontSize: '1.25rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '8px' }}>
          <UploadCloud color="var(--accent-color)" />
          Document Upload
        </h2>
        <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginTop: '4px' }}>
          Upload PDFs or text files to add to the Copilot's knowledge base.
        </p>
      </div>

      {/* Drop zone */}
      <div
        onDragEnter={handleDrag}
        onDragLeave={handleDrag}
        onDragOver={handleDrag}
        onDrop={handleDrop}
        onClick={() => inputRef.current?.click()}
        style={{
          border: `2px dashed ${dragActive ? 'var(--accent-color)' : 'var(--panel-border)'}`,
          borderRadius: '12px',
          background: dragActive ? 'rgba(88, 166, 255, 0.05)' : 'rgba(13, 17, 23, 0.5)',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          cursor: 'pointer',
          transition: 'all 0.2s',
          minHeight: '160px',
          position: 'relative',
        }}
      >
        <input ref={inputRef} type="file" onChange={handleChange} style={{ display: 'none' }} />

        <AnimatePresence mode="wait">
          {!file ? (
            <motion.div
              key="prompt"
              initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -10 }}
              style={{ textAlign: 'center', display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '12px' }}
            >
              <div style={{ padding: '16px', background: 'rgba(255,255,255,0.05)', borderRadius: '50%' }}>
                <UploadCloud size={32} color="var(--text-secondary)" />
              </div>
              <div>
                <span style={{ fontWeight: 600, color: 'var(--accent-color)' }}>Click to upload</span>
                <span style={{ color: 'var(--text-secondary)' }}> or drag and drop</span>
              </div>
              <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>PDF, TXT, DOCX</p>
            </motion.div>
          ) : (
            <motion.div
              key="file"
              initial={{ opacity: 0, scale: 0.95 }} animate={{ opacity: 1, scale: 1 }} exit={{ opacity: 0, scale: 0.95 }}
              style={{ display: 'flex', alignItems: 'center', gap: '16px', background: 'rgba(255,255,255,0.05)', padding: '16px 24px', borderRadius: '8px' }}
            >
              <FileType size={32} color="var(--accent-color)" />
              <div style={{ textAlign: 'left' }}>
                <div style={{ fontWeight: 600 }}>{file.name}</div>
                <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>{(file.size / 1024 / 1024).toFixed(2)} MB</div>
              </div>
              <button
                onClick={(e) => { e.stopPropagation(); setFile(null); setStatus('idle'); }}
                style={{ background: 'transparent', border: 'none', cursor: 'pointer', color: 'var(--text-secondary)', padding: '4px', marginLeft: '8px', display: 'flex', alignItems: 'center', borderRadius: '4px' }}
                onMouseOver={(e) => { e.currentTarget.style.color = '#f85149'; e.currentTarget.style.background = 'rgba(248,81,73,0.1)'; }}
                onMouseOut={(e) => { e.currentTarget.style.color = 'var(--text-secondary)'; e.currentTarget.style.background = 'transparent'; }}
                title="Remove file"
              >
                <X size={16} />
              </button>
            </motion.div>
          )}
        </AnimatePresence>
      </div>

      {/* Tag Selector - visible when file is selected */}
      <AnimatePresence>
        {file && (
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            style={{ overflow: 'visible' }}
          >
            <div style={{
              background: 'rgba(13, 17, 23, 0.6)',
              border: '1px solid var(--panel-border)',
              borderRadius: '10px',
              padding: '16px',
            }}>
              {/* Tag header */}
              <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginBottom: '12px' }}>
                <Tag size={14} color="var(--accent-color)" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>Tags</span>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', marginLeft: '2px' }}>(optional)</span>
              </div>

              {/* Selected tags */}
              {selectedTags.length > 0 && (
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px', marginBottom: '12px' }}>
                  {selectedTags.map(tag => (
                    <motion.div
                      key={tag.id}
                      initial={{ scale: 0.8, opacity: 0 }}
                      animate={{ scale: 1, opacity: 1 }}
                      exit={{ scale: 0.8, opacity: 0 }}
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        gap: '5px',
                        padding: '3px 10px',
                        background: 'rgba(88, 166, 255, 0.15)',
                        border: '1px solid rgba(88, 166, 255, 0.3)',
                        borderRadius: '20px',
                        fontSize: '0.8rem',
                        color: 'var(--accent-color)',
                        fontWeight: 500,
                      }}
                    >
                      {tag.name}
                      <button
                        onClick={() => removeTag(tag.id)}
                        style={{ background: 'transparent', border: 'none', cursor: 'pointer', color: 'rgba(88,166,255,0.6)', padding: '0', display: 'flex', alignItems: 'center', lineHeight: 1 }}
                        onMouseOver={(e) => { e.currentTarget.style.color = '#f85149'; }}
                        onMouseOut={(e) => { e.currentTarget.style.color = 'rgba(88,166,255,0.6)'; }}
                      >
                        <X size={12} />
                      </button>
                    </motion.div>
                  ))}
                </div>
              )}

              {/* Tag search */}
              <div ref={tagContainerRef} style={{ position: 'relative' }}>
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '8px',
                    padding: '8px 12px',
                    background: 'rgba(255,255,255,0.04)',
                    border: `1px solid ${tagDropdownOpen ? 'var(--accent-color)' : 'var(--panel-border)'}`,
                    borderRadius: tagDropdownOpen ? '8px 8px 0 0' : '8px',
                    cursor: 'text',
                    transition: 'border-color 0.2s',
                  }}
                  onClick={openTagDropdown}
                >
                  <Search size={14} color="var(--text-secondary)" style={{ flexShrink: 0 }} />
                  <input
                    type="text"
                    value={tagSearch}
                    onChange={(e) => setTagSearch(e.target.value)}
                    onFocus={openTagDropdown}
                    placeholder="Search tags..."
                    style={{
                      flex: 1,
                      background: 'transparent',
                      border: 'none',
                      outline: 'none',
                      color: 'var(--text-primary)',
                      fontSize: '0.85rem',
                    }}
                  />
                  <ChevronDown
                    size={14}
                    color="var(--text-secondary)"
                    style={{ flexShrink: 0, transform: tagDropdownOpen ? 'rotate(180deg)' : 'rotate(0deg)', transition: 'transform 0.2s' }}
                  />
                </div>

                {/* Dropdown */}
                <AnimatePresence>
                  {tagDropdownOpen && (
                    <motion.div
                      initial={{ opacity: 0, y: -4 }}
                      animate={{ opacity: 1, y: 0 }}
                      exit={{ opacity: 0, y: -4 }}
                      transition={{ duration: 0.15 }}
                      onScroll={handleTagScroll}
                      style={{
                        position: 'absolute',
                        top: '100%',
                        left: 0,
                        right: 0,
                        background: 'rgba(22, 27, 34, 0.98)',
                        border: '1px solid var(--accent-color)',
                        borderTop: 'none',
                        borderRadius: '0 0 8px 8px',
                        maxHeight: '180px',
                        overflowY: 'auto',
                        zIndex: 50,
                        boxShadow: '0 8px 24px rgba(0,0,0,0.4)',
                      }}
                    >
                      {tagLoading ? (
                        <div style={{ padding: '12px 14px', color: 'var(--text-secondary)', fontSize: '0.85rem', textAlign: 'center' }}>
                          Loading...
                        </div>
                      ) : tagResults.length === 0 ? (
                        <div style={{ padding: '12px 14px', color: 'var(--text-secondary)', fontSize: '0.85rem', textAlign: 'center' }}>
                          {tagSearch ? 'No tags found' : 'No more tags'}
                        </div>
                      ) : (
                        tagResults.map(tag => (
                          <div
                            key={tag.id}
                            onClick={() => selectTag(tag)}
                            style={{
                              padding: '9px 14px',
                              fontSize: '0.85rem',
                              color: 'var(--text-primary)',
                              cursor: 'pointer',
                              display: 'flex',
                              alignItems: 'center',
                              gap: '8px',
                              transition: 'background 0.1s',
                            }}
                            onMouseOver={(e) => { e.currentTarget.style.background = 'rgba(88,166,255,0.1)'; }}
                            onMouseOut={(e) => { e.currentTarget.style.background = 'transparent'; }}
                          >
                            <Tag size={12} color="var(--accent-color)" />
                            {tag.name}
                          </div>
                        ))
                      )}
                    </motion.div>
                  )}
                </AnimatePresence>
              </div>

              {/* External Departments Sector */}
              <div style={{ display: 'flex', alignItems: 'center', gap: '6px', margin: '20px 0 12px' }}>
                <CheckCircle size={14} color="var(--accent-color)" />
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-primary)' }}>External Departments</span>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', marginLeft: '2px' }}>(optional)</span>
              </div>

              {/* Selected groups */}
              {selectedGroups.length > 0 && (
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px', marginBottom: '12px' }}>
                  {selectedGroups.map(group => (
                    <motion.div
                      key={group.id}
                      initial={{ scale: 0.8, opacity: 0 }}
                      animate={{ scale: 1, opacity: 1 }}
                      exit={{ scale: 0.8, opacity: 0 }}
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        gap: '5px',
                        padding: '3px 10px',
                        background: 'rgba(56, 139, 253, 0.15)',
                        border: '1px solid rgba(56, 139, 253, 0.3)',
                        borderRadius: '20px',
                        fontSize: '0.8rem',
                        color: 'var(--accent-color)',
                        fontWeight: 500,
                      }}
                    >
                      {group.name}
                      <button
                        onClick={() => removeGroup(group.id)}
                        style={{ background: 'transparent', border: 'none', cursor: 'pointer', color: 'rgba(88,166,255,0.6)', padding: '0', display: 'flex', alignItems: 'center', lineHeight: 1 }}
                        onMouseOver={(e) => { e.currentTarget.style.color = '#f85149'; }}
                        onMouseOut={(e) => { e.currentTarget.style.color = 'rgba(88,166,255,0.6)'; }}
                      >
                        <X size={12} />
                      </button>
                    </motion.div>
                  ))}
                </div>
              )}

              {/* Group search */}
              <div ref={groupContainerRef} style={{ position: 'relative' }}>
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '8px',
                    padding: '8px 12px',
                    background: 'rgba(255,255,255,0.04)',
                    border: `1px solid ${groupDropdownOpen ? 'var(--accent-color)' : 'var(--panel-border)'}`,
                    borderRadius: groupDropdownOpen ? '8px 8px 0 0' : '8px',
                    cursor: 'text',
                    transition: 'border-color 0.2s',
                  }}
                  onClick={() => setGroupDropdownOpen(true)}
                >
                  <Search size={14} color="var(--text-secondary)" style={{ flexShrink: 0 }} />
                  <input
                    type="text"
                    value={groupSearch}
                    onChange={(e) => setGroupSearch(e.target.value)}
                    onFocus={() => setGroupDropdownOpen(true)}
                    placeholder="Search departments..."
                    style={{
                      flex: 1,
                      background: 'transparent',
                      border: 'none',
                      outline: 'none',
                      color: 'var(--text-primary)',
                      fontSize: '0.85rem',
                    }}
                  />
                  <ChevronDown
                    size={14}
                    color="var(--text-secondary)"
                    style={{ flexShrink: 0, transform: groupDropdownOpen ? 'rotate(180deg)' : 'rotate(0deg)', transition: 'transform 0.2s' }}
                  />
                </div>

                {/* Dropdown */}
                <AnimatePresence>
                  {groupDropdownOpen && (
                    <motion.div
                      initial={{ opacity: 0, y: -4 }}
                      animate={{ opacity: 1, y: 0 }}
                      exit={{ opacity: 0, y: -4 }}
                      transition={{ duration: 0.15 }}
                      onScroll={handleGroupScroll}
                      style={{
                        position: 'absolute',
                        top: '100%',
                        left: 0,
                        right: 0,
                        background: 'rgba(22, 27, 34, 0.98)',
                        border: '1px solid var(--accent-color)',
                        borderTop: 'none',
                        borderRadius: '0 0 8px 8px',
                        maxHeight: '180px',
                        overflowY: 'auto',
                        zIndex: 50,
                        boxShadow: '0 8px 24px rgba(0,0,0,0.4)',
                      }}
                    >
                      {groupLoading ? (
                        <div style={{ padding: '12px 14px', color: 'var(--text-secondary)', fontSize: '0.85rem', textAlign: 'center' }}>
                          Loading...
                        </div>
                      ) : groupResults.length === 0 ? (
                        <div style={{ padding: '12px 14px', color: 'var(--text-secondary)', fontSize: '0.85rem', textAlign: 'center' }}>
                          No departments found
                        </div>
                      ) : (
                        groupResults.map(group => (
                          <div
                            key={group.id}
                            onClick={() => selectGroup(group)}
                            style={{
                              padding: '9px 14px',
                              fontSize: '0.85rem',
                              color: 'var(--text-primary)',
                              cursor: 'pointer',
                              display: 'flex',
                              alignItems: 'center',
                              gap: '8px',
                              transition: 'background 0.1s',
                            }}
                            onMouseOver={(e) => { e.currentTarget.style.background = 'rgba(88,166,255,0.1)'; }}
                            onMouseOut={(e) => { e.currentTarget.style.background = 'transparent'; }}
                          >
                            <CheckCircle size={12} color="var(--accent-color)" />
                            {group.name}
                          </div>
                        ))
                      )}
                    </motion.div>
                  )}
                </AnimatePresence>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Footer: status + button */}
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', minHeight: '44px' }}>
        <div style={{ flex: 1 }}>
          <AnimatePresence mode="wait">
            {status === 'error' && (
              <motion.div initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }} exit={{ opacity: 0 }} style={{ color: 'var(--error-color)', display: 'flex', alignItems: 'center', gap: '8px', fontSize: '0.9rem' }}>
                <AlertCircle size={16} /> {errorMessage}
              </motion.div>
            )}
            {status === 'success' && (
              <motion.div initial={{ opacity: 0, x: -10 }} animate={{ opacity: 1, x: 0 }} exit={{ opacity: 0 }} style={{ color: 'var(--success-color)', display: 'flex', alignItems: 'center', gap: '8px', fontSize: '0.9rem' }}>
                <CheckCircle size={16} /> Upload successful!{' '}
                {serverFileStatus && (
                  <span style={{ background: 'rgba(255,255,255,0.1)', padding: '2px 6px', borderRadius: '4px', fontSize: '0.8rem', marginLeft: '4px' }}>
                    Status: {serverFileStatus}
                  </span>
                )}
              </motion.div>
            )}
          </AnimatePresence>
        </div>

        <button
          className="btn-primary"
          onClick={(e) => { e.stopPropagation(); handleUpload(); }}
          disabled={!file || status === 'uploading'}
          style={{ width: '120px', flexShrink: 0 }}
        >
          {status === 'uploading' ? (
            <motion.div
              animate={{ rotate: 360 }}
              transition={{ repeat: Infinity, duration: 1, ease: 'linear' }}
              style={{ width: '16px', height: '16px', border: '2px solid rgba(255,255,255,0.3)', borderTopColor: '#fff', borderRadius: '50%' }}
            />
          ) : 'Upload'}
        </button>
      </div>
    </div>
  );
};

export default Upload;
