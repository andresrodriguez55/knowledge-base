import React, { useState, useRef, useEffect, useCallback } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Send, ServerCrash, User, Loader2, Plus, MessageSquare, Trash2, X, FileText, Download } from 'lucide-react';
import {
  conversationService,
  fileChunkService,
  documentService,
  refreshTokens,
  type GetConversationResponseDto,
  API_BASE_URL
} from '../services/api';
import { tokenStorage } from '../shared/lib/auth/tokenStorage';
import { TracePanel } from '../features/chat/components/TracePanel';
import type { CachedConversationTrace, Message } from '../features/chat/types/chat';
import { getScoreColor } from '../features/chat/utils/score';
import { useBackendWarnings } from '../features/chat/hooks/useBackendWarnings';
import { BackendWarnings } from '../features/chat/components/BackendWarnings';


const getErrorStatus = (error: unknown): number | null => {
  if (!error || typeof error !== 'object') return null;
  const maybeResponse = (error as { response?: { status?: unknown } }).response;
  const status = maybeResponse?.status;
  return typeof status === 'number' ? status : null;
};

const Chat: React.FC = () => {
  const TRACE_CACHE_KEY = 'kc_trace_cache_v1';
  const [conversations, setConversations] = useState<GetConversationResponseDto[]>([]);
  const [activeConversationId, setActiveConversationId] = useState<string | null>(null);
  
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(true);
  const [isLoadingMore, setIsLoadingMore] = useState(false);
  
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [loadingConversations, setLoadingConversations] = useState(true);
  
  const [chunkModalOpen, setChunkModalOpen] = useState(false);
  const [chunkContent, setChunkContent] = useState<{fileName: string, content: string, fileId?: number, score?: number | null, scoreLevel?: string | null} | null>(null);
  const [chunkLoading, setChunkLoading] = useState(false);
  const [expandedTraceMessages, setExpandedTraceMessages] = useState<Record<string, boolean>>({});
  const { warnings, pushWarning, removeWarning } = useBackendWarnings();

  const handleCitationClick = async (chunkId: number, score?: number | null, scoreLevel?: string | null) => {
    setChunkModalOpen(true);
    setChunkLoading(true);
    try {
      const data = await fileChunkService.getById(chunkId);
      setChunkContent({ 
        fileName: data.filename, 
        content: data.content, 
        fileId: data.fileId,
        score: score ?? data.score,
        scoreLevel: scoreLevel ?? data.scoreLevel
      });
    } catch (e) {
      console.error(e);
      const status = getErrorStatus(e);
      if (status) pushWarning(status);
      setChunkContent({ fileName: 'Error', content: 'Failed to load text text. You may not have permission.' });
    } finally {
      setChunkLoading(false);
    }
  };

  const messagesEndRef = useRef<HTMLDivElement>(null);
  const messageScrollContainerRef = useRef<HTMLDivElement>(null);
  const autoStickToBottomRef = useRef(true);
  const streamAbortControllerRef = useRef<AbortController | null>(null);
  const streamReaderRef = useRef<ReadableStreamDefaultReader<Uint8Array> | null>(null);

  const stopActiveStream = useCallback(() => {
    streamAbortControllerRef.current?.abort();
    streamAbortControllerRef.current = null;
    streamReaderRef.current?.cancel().catch(() => undefined);
    streamReaderRef.current = null;
  }, []);

  const scrollToBottom = (behavior: ScrollBehavior = 'smooth') => {
    messagesEndRef.current?.scrollIntoView({ behavior });
  };

  useEffect(() => {
    if (autoStickToBottomRef.current) {
      scrollToBottom('auto');
    }
  }, [messages]);

  const handleMessageListScroll = (e: React.UIEvent<HTMLDivElement>) => {
    const { scrollTop, scrollHeight, clientHeight } = e.currentTarget;
    const distanceFromBottom = scrollHeight - (scrollTop + clientHeight);
    autoStickToBottomRef.current = distanceFromBottom < 80;
  };

  // Fetch all conversations on component mount
  useEffect(() => {
    fetchConversations();
  }, []);

  useEffect(() => {
    return () => {
      stopActiveStream();
    };
  }, [stopActiveStream]);

  const readTraceCache = (): Record<string, CachedConversationTrace[]> => {
    try {
      const raw = localStorage.getItem(TRACE_CACHE_KEY);
      if (!raw) return {};
      return JSON.parse(raw);
    } catch {
      return {};
    }
  };

  const writeTraceCache = (cache: Record<string, CachedConversationTrace[]>) => {
    localStorage.setItem(TRACE_CACHE_KEY, JSON.stringify(cache));
  };

  const mergeServerMessagesWithTraceCache = (conversationId: string, mappedMessages: Message[]): Message[] => {
    const cache = readTraceCache();
    const cachedMessages = cache[conversationId] || [];
    if (!cachedMessages.length) return mappedMessages;

    const aiCache = cachedMessages.filter(m => m.role === 'ai');
    let aiIndex = 0;

    return mappedMessages.map((msg) => {
      if (msg.type !== 'ai') return msg;

      const exactMatchIndex = aiCache.findIndex((cached, idx) =>
        idx >= aiIndex && cached.content === msg.content
      );
      const matched = exactMatchIndex >= 0 ? aiCache[exactMatchIndex] : aiCache[aiIndex];
      aiIndex = exactMatchIndex >= 0 ? exactMatchIndex + 1 : aiIndex + 1;

      if (!matched) return msg;
      return {
        ...msg,
        citations: matched.citations || msg.citations,
        traceMetadata: matched.traceMetadata || msg.traceMetadata,
      };
    });
  };

  const persistConversationTrace = (conversationId: string, messagesToPersist: Message[]) => {
    if (!conversationId) return;
    const cache = readTraceCache();
    cache[conversationId] = messagesToPersist.map(message => ({
      role: message.type,
      content: message.content,
      citations: message.citations,
      traceMetadata: message.traceMetadata,
    }));
    writeTraceCache(cache);
  };

  useEffect(() => {
    if (!activeConversationId || !messages.length) return;
    persistConversationTrace(activeConversationId, messages);
  }, [activeConversationId, messages]);

  const fetchConversations = async (pageNum = 0, autoSelectId?: string) => {
    try {
      if (pageNum === 0) {
        setLoadingConversations(true);
      } else {
        setIsLoadingMore(true);
      }
      
      const pageData = await conversationService.getAll(pageNum, 20);
      const convs = pageData.content;
      
      if (pageNum === 0) {
        setConversations(convs);
      } else {
        setConversations(prev => {
          const existingIds = new Set(prev.map(c => c.title));
          const newConvs = convs.filter(c => !existingIds.has(c.title));
          return [...prev, ...newConvs];
        });
      }
      
      setPage(pageData.number);
      setHasMore(pageData.number < pageData.totalPages - 1);
      
      if (pageNum === 0) {
        if (autoSelectId) {
          selectConversation(autoSelectId);
        } else if (convs.length > 0 && !activeConversationId) {
          // Auto-select the first conversation if none is active
          selectConversation(convs[0].conversationId);
        } else if (convs.length === 0) {
          setMessages([{ id: 'welcome', type: 'ai', content: 'Hello! I am your Knowledge Copilot. Create a new chat to start asking questions about uploaded documents.' }]);
        }
      }
    } catch (error) {
      console.error('Failed to fetch conversations', error);
      const status = getErrorStatus(error);
      if (status) pushWarning(status);
    } finally {
      setLoadingConversations(false);
      setIsLoadingMore(false);
    }
  };

  const handleDeleteConversation = async (id: string) => {
    try {
      await conversationService.delete(id);
      setConversations(prev => prev.filter(c => c.conversationId !== id));
      if (activeConversationId === id || activeConversationId === conversations.find(c => c.conversationId === id)?.title) {
        setActiveConversationId(null);
        setMessages([{ id: 'welcome', type: 'ai', content: 'Chat deleted. Create or select a new chat.' }]);
      }
    } catch (error) {
      console.error('Failed to delete conversation', error);
      const status = getErrorStatus(error);
      if (status) pushWarning(status);
    }
  };

  const handleNewChat = async () => {
    try {
      setLoading(true);
      const res = await conversationService.create();
      await fetchConversations(0, res.conversationId);
    } catch (error) {
      console.error('Failed to create chat', error);
      const status = getErrorStatus(error);
      if (status) pushWarning(status);
    } finally {
      setLoading(false);
    }
  };

  const handleScroll = (e: React.UIEvent<HTMLDivElement>) => {
    const { scrollTop, scrollHeight, clientHeight } = e.currentTarget;
    if (scrollHeight - scrollTop <= clientHeight + 50) {
      if (hasMore && !isLoadingMore && !loadingConversations) {
        fetchConversations(page + 1);
      }
    }
  };

  const selectConversation = async (id: string) => {
    stopActiveStream();
    setActiveConversationId(id);
    setLoading(true);
    setMessages([]); // Clear current messages while loading
    
    try {
      const history = await conversationService.getById(id);
      if (history && history.length > 0) {
        const mappedMessages: Message[] = history.map((msg, idx) => ({
          id: `${id}-${idx}`,
          type: msg.isUser ? 'user' : 'ai',
          content: msg.content
        }));
        setMessages(mergeServerMessagesWithTraceCache(id, mappedMessages));
      } else {
        setMessages([{ id: 'welcome', type: 'ai', content: 'Hello! I am your Knowledge Copilot. Ask me questions about the uploaded documents.' }]);
      }
    } catch (error) {
      console.error('Failed to load conversation history', error);
      const status = getErrorStatus(error);
      if (status) pushWarning(status);
      setMessages([{ id: 'error', type: 'ai', content: 'Failed to load conversation history.' }]);
    } finally {
      setLoading(false);
    }
  };

  const handleSend = async (e?: React.FormEvent) => {
    e?.preventDefault();
    if (!input.trim() || loading) return;
    stopActiveStream();

    let conversationId = activeConversationId;
    if (!conversationId) {
      try {
        const createdConversation = await conversationService.create();
        const newConversationId = createdConversation.conversationId;
        conversationId = newConversationId;
        setActiveConversationId(newConversationId);
        setConversations(prev => [
          { conversationId: newConversationId, title: newConversationId },
          ...prev,
        ]);
      } catch (error) {
        console.error('Failed to create chat before sending message', error);
        return;
      }
    }

    const userMessage: Message = { id: Date.now().toString(), type: 'user', content: input.trim() };
    setMessages(prev => [...prev, userMessage]);
    autoStickToBottomRef.current = true;
    setInput('');
    setLoading(true);

    try {
      const performStreamRequest = async (tokenToUse: string | null): Promise<Response> => {
        const controller = new AbortController();
        streamAbortControllerRef.current = controller;
        return fetch(`${API_BASE_URL}/queries/stream`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            ...(tokenToUse ? { 'Authorization': `Bearer ${tokenToUse}` } : {})
          },
          signal: controller.signal,
          body: JSON.stringify({ 
            query: userMessage.content,
            conversationId
          })
        });
      };

      const token = tokenStorage.getAccessToken();
      let response = await performStreamRequest(token);

      // If unauthorized, attempt to refresh tokens and retry once
      if (response.status === 401) {
        console.log('[Chat] Streaming request unauthorized, attempting token refresh');
        try {
          const newToken = await refreshTokens();
          console.log('[Chat] Refresh succeeded, retrying stream with new token');
          response = await performStreamRequest(newToken);
        } catch (refreshErr) {
          console.error('[Chat] Refresh failed during streaming', refreshErr);
          // refreshTokens already handles redirect to login, but we catch to stop execution
          return;
        }
      }

      if (!response.ok) {
        if (response.status >= 400) {
          pushWarning(response.status);
        }
        throw new Error('Stream response not ok');
      }

      const reader = response.body?.getReader();
      streamReaderRef.current = reader ?? null;
      const decoder = new TextDecoder('utf-8');

      const aiMessageId = (Date.now() + 1).toString();
      setMessages(prev => [...prev, { id: aiMessageId, type: 'ai', content: '' }]);
      setExpandedTraceMessages(prev => ({ ...prev, [aiMessageId]: false }));
      setLoading(false); // Stop "Thinking..." spinner, stream starts

      if (reader) {
        let currentText = '';
        let buffer = '';

        while (true) {
          const { done, value } = await reader.read();
          if (done) break;

          buffer += decoder.decode(value, { stream: true });
          const parts = buffer.split('\n');
          buffer = parts.pop() || ''; // Keep the last incomplete line for the next iteration

          for (const line of parts) {
            const trimmedLine = line.trim();
            if (!trimmedLine || !trimmedLine.startsWith('data:')) continue;
            
            // Extract JSON after 'data: ' prefix
            const text = trimmedLine.replace(/^data:\s*/, '');
            if (!text) continue;
            
            try {
              const event = JSON.parse(text);
              if (event.type === 'CITATION') {
                const citationContent = event.content;
                if (citationContent && citationContent.filename) {
                  const citation = { 
                    fileName: citationContent.filename, 
                    id: citationContent.fileChunkId,
                    score: citationContent.score,
                    scoreLevel: citationContent.scoreLevel
                  };
                  setMessages(prev => prev.map(msg =>
                    msg.id === aiMessageId 
                      ? { ...msg, citations: [...(msg.citations || []), citation] } 
                      : msg
                  ));
                }
              } else if (event.type === 'META') {
                const metaContent = event.content;
                if (metaContent?.metadata) {
                  setMessages(prev => prev.map(msg =>
                    msg.id === aiMessageId ? { ...msg, traceMetadata: metaContent.metadata } : msg
                  ));
                }
              } else if (event.type === 'TEXT') {
                const textContent = event.content;
                if (textContent && textContent.content) {
                  currentText += textContent.content;
                  setMessages(prev => prev.map(msg =>
                    msg.id === aiMessageId ? { ...msg, content: currentText } : msg
                  ));
                }
              } else if (event.type === 'FINISH') {
                setMessages(prev => prev.map(msg =>
                  msg.id === aiMessageId ? { ...msg, streamFinished: true } : msg
                ));
              }
            } catch (e) {
              console.error('Failed to parse stream event JSON', text, e);
            }
          }
        }
      }
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') {
        setLoading(false);
        return;
      }
      const status = getErrorStatus(error);
      if (status) pushWarning(status);
      setMessages(prev => [...prev, { id: 'error', type: 'ai', content: 'Sorry, I encountered an error while processing your request.' }]);
      setLoading(false);
    } finally {
      streamReaderRef.current = null;
      streamAbortControllerRef.current = null;
    }
  };

  const toggleTrace = (messageId: string) => {
    setExpandedTraceMessages(prev => ({ ...prev, [messageId]: !prev[messageId] }));
  };

  return (
      <div className="glass-panel" style={{ display: 'flex', flexDirection: 'row', height: '650px', overflow: 'hidden' }}>
        
        {/* Sidebar */}
        <div style={{ 
          width: '260px', 
          borderRight: '1px solid var(--panel-border)', 
          background: 'rgba(13, 17, 23, 0.6)',
          display: 'flex',
          flexDirection: 'column',
          zIndex: 10
        }}>
          <div style={{ padding: '20px', borderBottom: '1px solid var(--panel-border)' }}>
            <motion.button 
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              onClick={handleNewChat}
              disabled={loadingConversations}
              style={{
                width: '100%',
                padding: '10px 16px',
                background: 'var(--accent-color)',
                color: '#fff',
                border: 'none',
                borderRadius: '8px',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                gap: '8px',
                cursor: loadingConversations ? 'default' : 'pointer',
                fontWeight: 600,
                fontSize: '0.95rem',
                opacity: loadingConversations ? 0.7 : 1,
                boxShadow: '0 4px 12px rgba(88, 166, 255, 0.2)',
                transition: 'box-shadow 0.2s'
              }}
            >
              {loadingConversations ? <Loader2 size={18} className="animate-spin" /> : <Plus size={18} />}
              New Chat
            </motion.button>
          </div>

          <div 
            style={{ flex: 1, overflowY: 'auto', padding: '12px', display: 'flex', flexDirection: 'column', gap: '4px' }}
            onScroll={handleScroll}
          >
            {loadingConversations && page === 0 ? (
              <>
                {[1, 2, 3, 4, 5, 6].map((_, i) => (
                  <div key={`init-skeleton-${i}`} style={{ padding: '12px 14px', display: 'flex', alignItems: 'center', gap: '12px' }}>
                    <motion.div animate={{ opacity: [0.3, 0.7, 0.3] }} transition={{ repeat: Infinity, duration: 1.5, ease: "easeInOut", delay: i * 0.1 }} style={{ width: '16px', height: '16px', borderRadius: '4px', background: 'rgba(255,255,255,0.1)' }} />
                    <motion.div animate={{ opacity: [0.3, 0.7, 0.3] }} transition={{ repeat: Infinity, duration: 1.5, ease: "easeInOut", delay: i * 0.1 }} style={{ height: '14px', borderRadius: '4px', background: 'rgba(255,255,255,0.1)', width: ['60%', '85%', '45%', '70%', '50%', '80%'][i] }} />
                  </div>
                ))}
              </>
            ) : conversations.length === 0 ? (
              <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                No conversations yet
              </div>
            ) : (
              <>
                {conversations.map((conv) => (
                <motion.div
                  key={conv.conversationId}
                  initial={{ opacity: 0, x: -10 }}
                  animate={{ opacity: 1, x: 0 }}
                  whileHover={{ backgroundColor: activeConversationId === conv.conversationId ? 'rgba(88, 166, 255, 0.15)' : 'rgba(255,255,255,0.05)' }}
                  onClick={() => selectConversation(conv.conversationId)}
                  style={{
                    padding: '12px 14px',
                    borderRadius: '8px',
                    cursor: 'pointer',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '12px',
                    background: activeConversationId === conv.conversationId ? 'rgba(88, 166, 255, 0.15)' : 'transparent',
                    borderLeft: activeConversationId === conv.conversationId ? '3px solid var(--accent-color)' : '3px solid transparent',
                    color: activeConversationId === conv.conversationId ? '#fff' : 'var(--text-secondary)',
                    transition: 'all 0.2s',
                    position: 'relative'
                  }}
                >
                  <MessageSquare size={16} color={activeConversationId === conv.conversationId ? 'var(--accent-color)' : 'var(--text-secondary)'} />
                  <span style={{ 
                    flex: 1, 
                    overflow: 'hidden', 
                    textOverflow: 'ellipsis', 
                    whiteSpace: 'nowrap',
                    fontSize: '0.9rem',
                    fontWeight: activeConversationId === conv.conversationId ? 500 : 400
                  }}>
                    Chat {conv.title.substring(0, 8)}
                  </span>
                  <div
                    onClick={(e) => {
                      e.stopPropagation();
                      handleDeleteConversation(conv.conversationId);
                    }}
                    style={{
                      padding: '4px',
                      borderRadius: '4px',
                      color: 'var(--text-secondary)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      transition: 'all 0.2s'
                    }}
                    onMouseOver={(e) => { e.currentTarget.style.color = '#ef4444'; e.currentTarget.style.background = 'rgba(239, 68, 68, 0.1)'; }}
                    onMouseOut={(e) => { e.currentTarget.style.color = 'var(--text-secondary)'; e.currentTarget.style.background = 'transparent'; }}
                    title="Delete Chat"
                  >
                    <Trash2 size={14} />
                  </div>
                </motion.div>
                ))}
                {isLoadingMore && (
                  <>
                    {[1, 2, 3].map((_, i) => (
                      <div key={`more-skeleton-${i}`} style={{ padding: '12px 14px', display: 'flex', alignItems: 'center', gap: '12px' }}>
                        <motion.div animate={{ opacity: [0.3, 0.7, 0.3] }} transition={{ repeat: Infinity, duration: 1.5, ease: "easeInOut", delay: i * 0.1 }} style={{ width: '16px', height: '16px', borderRadius: '4px', background: 'rgba(255,255,255,0.1)' }} />
                        <motion.div animate={{ opacity: [0.3, 0.7, 0.3] }} transition={{ repeat: Infinity, duration: 1.5, ease: "easeInOut", delay: i * 0.1 }} style={{ height: '14px', borderRadius: '4px', background: 'rgba(255,255,255,0.1)', width: ['60%', '85%', '45%'][i] }} />
                      </div>
                    ))}
                  </>
                )}
              </>
            )}
          </div>
        </div>

        {/* Main Chat Area */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden', position: 'relative' }}>
          <BackendWarnings warnings={warnings} onDismiss={removeWarning} />
          <div style={{ padding: '20px 24px', borderBottom: '1px solid var(--panel-border)', display: 'flex', alignItems: 'center', gap: '12px', background: 'rgba(255,255,255,0.02)' }}>
            <div style={{ padding: '8px', background: 'rgba(88, 166, 255, 0.1)', borderRadius: '10px' }}>
              <ServerCrash size={20} color="var(--accent-color)" />
            </div>
            <div>
              <h2 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Copilot Assistant</h2>
              <div style={{ fontSize: '0.8rem', color: 'var(--success-color)', display: 'flex', alignItems: 'center', gap: '4px' }}>
                <div style={{ width: '6px', height: '6px', borderRadius: '50%', background: 'var(--success-color)' }} /> 
                {activeConversationId ? `Connected (Chat ${activeConversationId.substring(0,8)})` : 'Online'}
              </div>
            </div>
          </div>

          <div
            ref={messageScrollContainerRef}
            onScroll={handleMessageListScroll}
            style={{ flex: 1, overflowY: 'auto', padding: '24px', display: 'flex', flexDirection: 'column', gap: '20px' }}
          >
            <AnimatePresence initial={false}>
              {messages.map((msg) => (
                  <motion.div
                      key={msg.id}
                      initial={{ opacity: 0, y: 10, scale: 0.98 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      transition={{ duration: 0.3 }}
                      style={{
                        display: 'flex',
                        gap: '12px',
                        flexDirection: msg.type === 'user' ? 'row-reverse' : 'row'
                      }}
                  >
                    <div
                        style={{
                          width: '32px', height: '32px', borderRadius: '50%', flexShrink: 0,
                          display: 'flex', alignItems: 'center', justifyContent: 'center',
                          background: msg.type === 'user' ? 'rgba(88, 166, 255, 0.2)' : 'rgba(255,255,255,0.1)',
                          color: msg.type === 'user' ? 'var(--accent-color)' : 'var(--text-primary)',
                          boxShadow: '0 2px 8px rgba(0,0,0,0.2)'
                        }}
                    >
                      {msg.type === 'user' ? <User size={16} /> : <ServerCrash size={16} />}
                    </div>
                    <div
                        style={{
                          background: msg.type === 'user' ? 'var(--accent-color)' : 'rgba(22, 27, 34, 0.8)',
                          color: msg.type === 'user' ? '#fff' : 'var(--text-primary)',
                          padding: '12px 16px',
                          borderRadius: '16px',
                          borderTopRightRadius: msg.type === 'user' ? '4px' : '16px',
                          borderTopLeftRadius: msg.type === 'user' ? '16px' : '4px',
                          border: msg.type === 'ai' ? '1px solid var(--panel-border)' : 'none',
                          maxWidth: '80%',
                          lineHeight: 1.6,
                          fontSize: '0.95rem',
                          boxShadow: '0 2px 6px rgba(0,0,0,0.1)',
                          wordBreak: 'break-word',
                          overflowWrap: 'anywhere',
                          whiteSpace: 'pre-wrap'
                        }}
                    >
                      {msg.content}
                      
                      {/* Citations Badges */}
                      {msg.citations && msg.citations.length > 0 && (
                        <div style={{ marginTop: '12px', paddingTop: '12px', borderTop: '1px solid rgba(255,255,255,0.1)' }}>
                          <span style={{ fontSize: '0.8rem', color: msg.type === 'user' ? 'rgba(255,255,255,0.7)' : 'var(--text-secondary)' }}>Sources:</span>
                          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', marginTop: '6px' }}>
                            {msg.citations.map((cite, i) => (
                              <div key={`${cite.id}-${i}`} style={{ 
                                fontSize: '0.75rem', 
                                padding: '4px 8px', 
                                background: msg.type === 'user' ? 'rgba(0,0,0,0.2)' : 'rgba(88, 166, 255, 0.1)', 
                                color: msg.type === 'user' ? '#fff' : 'var(--accent-color)',
                                borderRadius: '4px',
                                cursor: 'pointer',
                                transition: 'background 0.2s',
                                maxWidth: '100%',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '4px'
                              }}
                              title={`View Chunk ${cite.id}: ${cite.fileName}`}
                              onClick={() => handleCitationClick(cite.id, cite.score, cite.scoreLevel)}
                              onMouseOver={(e) => { e.currentTarget.style.background = msg.type === 'user' ? 'rgba(0,0,0,0.3)' : 'rgba(88, 166, 255, 0.2)'; }}
                              onMouseOut={(e) => { e.currentTarget.style.background = msg.type === 'user' ? 'rgba(0,0,0,0.2)' : 'rgba(88, 166, 255, 0.1)'; }}
                              >
                                <span style={{ flexShrink: 0 }}>📄</span> 
                                <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{cite.fileName}</span> 
                                {cite.scoreLevel && (
                                  <span style={{ 
                                    width: '6px', 
                                    height: '6px', 
                                    borderRadius: '50%', 
                                    background: getScoreColor(cite.scoreLevel),
                                    flexShrink: 0 
                                  }} />
                                )}
                                <span style={{ opacity: 0.6, fontSize: '0.65rem', flexShrink: 0 }}>#{cite.id}</span>
                              </div>
                            ))}
                          </div>
                        </div>
                      )}

                      {msg.type === 'ai' && msg.traceMetadata && (
                        <TracePanel
                          messageId={msg.id}
                          traceMetadata={msg.traceMetadata}
                          isExpanded={expandedTraceMessages[msg.id] ?? false}
                          onToggle={toggleTrace}
                        />
                      )}
                    </div>
                  </motion.div>
              ))}
              {loading && !messages.find(m => m.content === '') && (
                  <motion.div
                      initial={{ opacity: 0, y: 10 }}
                      animate={{ opacity: 1, y: 0 }}
                      style={{ display: 'flex', gap: '12px', flexDirection: 'row' }}
                  >
                    <div style={{ width: '32px', height: '32px', borderRadius: '50%', background: 'rgba(255,255,255,0.1)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-primary)' }}>
                      <ServerCrash size={16} />
                    </div>
                    <div style={{ background: 'rgba(22, 27, 34, 0.8)', padding: '12px 16px', borderRadius: '16px', borderTopLeftRadius: '4px', border: '1px solid var(--panel-border)', display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <Loader2 size={16} color="var(--accent-color)" className="animate-spin" />
                      <span style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Thinking...</span>
                    </div>
                  </motion.div>
              )}
            </AnimatePresence>
            <div ref={messagesEndRef} />
          </div>

          <div style={{ padding: '20px 24px', background: 'rgba(13, 17, 23, 0.6)', borderTop: '1px solid var(--panel-border)', backdropFilter: 'blur(10px)' }}>
            <form onSubmit={handleSend} style={{ display: 'flex', gap: '12px', position: 'relative' }}>
              <input
                  type="text"
                  className="input-field"
                  placeholder={!activeConversationId ? "Ask a question... we'll create a chat automatically" : "Ask a question..."}
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  disabled={loading}
                  style={{ 
                    borderRadius: '24px', 
                    paddingRight: '50px',
                    background: 'rgba(255,255,255,0.05)',
                    border: '1px solid var(--panel-border)',
                    boxShadow: 'inset 0 2px 4px rgba(0,0,0,0.1)'
                   }}
              />
              <motion.button
                  whileHover={{ scale: input.trim() && !loading ? 1.05 : 1 }}
                  whileTap={{ scale: input.trim() && !loading ? 0.95 : 1 }}
                  type="submit"
                  disabled={!input.trim() || loading}
                  style={{
                    position: 'absolute', right: '6px', top: '50%', transform: 'translateY(-50%)',
                    width: '36px', height: '36px', borderRadius: '50%', border: 'none',
                    background: input.trim() && !loading ? 'var(--accent-color)' : 'rgba(255,255,255,0.1)',
                    color: input.trim() && !loading ? '#fff' : 'var(--text-secondary)',
                    display: 'flex', alignItems: 'center', justifyContent: 'center', 
                    cursor: input.trim() && !loading ? 'pointer' : 'default',
                    transition: 'background 0.2s, color 0.2s'
                  }}
              >
                <Send size={16} style={{ transform: 'translateX(-1px) translateY(1px)' }} />
              </motion.button>
            </form>
          </div>
        </div>

        {/* Chunk Modal */}
        <AnimatePresence>
          {chunkModalOpen && (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              style={{
                position: 'absolute', inset: 0,
                background: 'rgba(0,0,0,0.6)',
                backdropFilter: 'blur(4px)',
                zIndex: 100, display: 'flex', alignItems: 'center', justifyContent: 'center',
                padding: '20px'
              }}
              onClick={() => setChunkModalOpen(false)}
            >
              <motion.div
                initial={{ scale: 0.95, y: 10 }}
                animate={{ scale: 1, y: 0 }}
                exit={{ scale: 0.95, y: 10 }}
                onClick={(e) => e.stopPropagation()}
                style={{
                  background: 'rgba(13, 17, 23, 0.95)',
                  border: '1px solid var(--panel-border)',
                  borderRadius: '16px',
                  width: '100%', maxWidth: '600px',
                  maxHeight: '80vh', display: 'flex', flexDirection: 'column',
                  boxShadow: '0 10px 40px rgba(0,0,0,0.6)',
                  overflow: 'hidden'
                }}
              >
                <div style={{ padding: '16px 20px', borderBottom: '1px solid var(--panel-border)', display: 'flex', alignItems: 'center', justifyContent: 'space-between', background: 'rgba(255,255,255,0.02)', gap: '16px' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flex: 1, minWidth: 0 }}>
                    <FileText size={18} color="var(--accent-color)" style={{ flexShrink: 0 }} />
                    <h3 style={{ fontSize: '1rem', fontWeight: 600, margin: 0, color: 'var(--text-primary)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }} title={chunkContent?.fileName || 'Source Document'}>
                      {chunkLoading ? 'Loading Source...' : chunkContent?.fileName || 'Source Document'}
                    </h3>
                  </div>
                   <div style={{ display: 'flex', alignItems: 'center', gap: '12px', flexShrink: 0 }}>
                    {!chunkLoading && chunkContent?.score !== undefined && (
                      <div style={{ 
                        display: 'flex', 
                        alignItems: 'center', 
                        gap: '6px', 
                        padding: '4px 10px', 
                        borderRadius: '20px', 
                        background: 'rgba(255,255,255,0.05)',
                        border: `1px solid ${getScoreColor(chunkContent.scoreLevel)}44`,
                        fontSize: '0.8rem'
                      }}>
                        <span style={{ color: 'var(--text-secondary)' }}>Score:</span>
                        <span style={{ 
                          fontWeight: 700, 
                          color: getScoreColor(chunkContent.scoreLevel) 
                        }}>
                          {chunkContent.score !== null ? chunkContent.score.toFixed(2) : 'N/A'}
                        </span>
                        {chunkContent.scoreLevel && (
                          <span style={{ 
                            fontSize: '0.7rem', 
                            padding: '2px 6px', 
                            borderRadius: '4px', 
                            background: `${getScoreColor(chunkContent.scoreLevel)}22`,
                            color: getScoreColor(chunkContent.scoreLevel),
                            fontWeight: 600,
                            marginLeft: '4px'
                          }}>
                            {chunkContent.scoreLevel}
                          </span>
                        )}
                      </div>
                    )}
                    {!chunkLoading && chunkContent?.fileId && (
                      <button 
                        onClick={() => documentService.downloadDocument(chunkContent.fileId!, chunkContent.fileName)}
                        style={{ background: 'rgba(88, 166, 255, 0.1)', border: 'none', color: 'var(--accent-color)', cursor: 'pointer', padding: '6px 12px', borderRadius: '6px', display: 'flex', alignItems: 'center', gap: '6px', fontSize: '0.85rem', fontWeight: 500, transition: 'all 0.2s' }}
                        onMouseOver={(e) => { e.currentTarget.style.background = 'rgba(88, 166, 255, 0.2)'; }}
                        onMouseOut={(e) => { e.currentTarget.style.background = 'rgba(88, 166, 255, 0.1)'; }}
                      >
                        <Download size={16} /> Download
                      </button>
                    )}
                    <button 
                      onClick={() => setChunkModalOpen(false)}
                      style={{ background: 'transparent', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer', padding: '4px', display: 'flex' }}
                      onMouseOver={(e) => { e.currentTarget.style.color = '#fff'; }}
                      onMouseOut={(e) => { e.currentTarget.style.color = 'var(--text-secondary)'; }}
                    >
                      <X size={18} />
                    </button>
                  </div>
                </div>
                
                <div style={{ padding: '24px', overflowY: 'auto', flex: 1 }}>
                  {chunkLoading ? (
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '40px 0', color: 'var(--text-secondary)' }}>
                       <Loader2 size={32} className="animate-spin" />
                    </div>
                  ) : (
                    <div style={{ 
                      fontSize: '0.95rem', 
                      lineHeight: 1.7, 
                      color: 'var(--text-primary)',
                      background: 'rgba(0,0,0,0.3)',
                      padding: '20px',
                      borderRadius: '8px',
                      borderLeft: '4px solid var(--accent-color)',
                      whiteSpace: 'pre-wrap',
                      wordBreak: 'break-word',
                      overflowWrap: 'anywhere'
                    }}>
                      {chunkContent?.content}
                    </div>
                  )}
                </div>
              </motion.div>
            </motion.div>
          )}
        </AnimatePresence>
      </div>
  );
};

export default Chat;
