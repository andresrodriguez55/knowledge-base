import type { ExplainableQueryMetadata } from '../../../services/api';

export interface Citation {
  fileName: string;
  id: number;
  score?: number | null;
  scoreLevel?: string | null;
}

export interface Message {
  id: string;
  type: 'user' | 'ai';
  content: string;
  citations?: Citation[];
  traceMetadata?: ExplainableQueryMetadata;
  streamFinished?: boolean;
}

export interface CachedConversationTrace {
  role: 'user' | 'ai';
  content: string;
  citations?: Citation[];
  traceMetadata?: ExplainableQueryMetadata;
}
