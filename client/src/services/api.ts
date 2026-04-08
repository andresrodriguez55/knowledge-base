import axios from 'axios';
import { APP_ROUTES } from '../shared/constants/routes';
import { tokenStorage } from '../shared/lib/auth/tokenStorage';

const base = import.meta.env.VITE_BACKEND_URL || '';
export const API_BASE_URL = `${base}/api/v1`;

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
});

apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.getAccessToken();
  if (token && config.headers) {
    if (typeof config.headers.set === 'function') {
      config.headers.set('Authorization', `Bearer ${token}`);
    } else {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
  }
  return config;
});

const clearLocalStorage = () => {
  tokenStorage.clear();
};

const obtainNewAccessToken = async () => {
  console.log('[Auth Interceptor] Refreshing access token...');
  const refreshToken = tokenStorage.getRefreshToken();
  if (!refreshToken) {
    console.error('[Auth Interceptor] No refresh token available, redirecting to login');
    clearLocalStorage();
    window.location.href = APP_ROUTES.login;
    throw new Error('No refresh token available');
  }

  try {
    const res = await axios.post<ApiResponse<RefreshResponseDto>>(`${API_BASE_URL}/sessions/refresh`, {
      refreshToken,
    });
    
    if (!res.data?.data) {
      throw new Error('Invalid refresh response structure');
    }

    const { accessToken, refreshToken: newRefreshToken } = res.data.data;
    console.log('[Auth Interceptor] Token refresh successful');
    
    tokenStorage.setTokens({ accessToken, refreshToken: newRefreshToken });
    
    const common = apiClient.defaults.headers.common as any;
    if (typeof common.set === 'function') {
      common.set('Authorization', `Bearer ${accessToken}`);
    } else {
      common['Authorization'] = `Bearer ${accessToken}`;
    }
    
    return accessToken;
  } catch (error) {
    console.error('[Auth Interceptor] Token refresh process failed:', error);
    clearLocalStorage();
    window.location.href = APP_ROUTES.login;
    throw error;
  }
};

const refreshExpiredTokenClosure = () => {
  let runningPromise: Promise<string> | null = null;
  return () => {
    if (runningPromise) {
      return runningPromise;
    }
    runningPromise = obtainNewAccessToken().finally(() => {
      runningPromise = null;
    });
    return runningPromise;
  };
};

const refreshExpiredToken = refreshExpiredTokenClosure();

/**
 * Global utility to refresh tokens, can be used by both Axios and Fetch.
 * Returns the new access token.
 */
export const refreshTokens = async (): Promise<string> => {
  return refreshExpiredToken();
};

apiClient.interceptors.response.use(
  (response) => {
    return response;
  },

  async (error: any) => {
    const originalRequest = error.config;
    
    if (error.response?.status === 401) {
      // If we got 401 on the refresh endpoint itself, we must logout immediately
      if (originalRequest.url?.includes("sessions/refresh")) {
        console.error('[Auth Interceptor] Unauthorized on refresh endpoint, forcing logout');
        clearLocalStorage();
        window.location.href = APP_ROUTES.login;
        return Promise.reject(error);
      }

      // First-time 401: attempt to refresh tokens and retry
      if (!originalRequest._retry) {
        originalRequest._retry = true;
        try {
          const newToken = await refreshExpiredToken();
          console.log('[Auth Interceptor] Retrying original request with new token');
          
          if (originalRequest.headers && typeof originalRequest.headers.set === 'function') {
            originalRequest.headers.set('Authorization', `Bearer ${newToken}`);
          } else if (originalRequest.headers) {
            originalRequest.headers['Authorization'] = `Bearer ${newToken}`;
          }
          
          return apiClient.request(originalRequest);
        } catch (refreshError) {
          // If refresh fails, it will already have handled logout/redirect
          return Promise.reject(refreshError);
        }
      }
    }

    return Promise.reject(error);
  }
);

export interface ApiResponse<T> {
  data: T;
  timestamp: string;
}

export interface AuthenticationResponseDto {
  accessToken: string;
  refreshToken: string;
}

export interface RefreshResponseDto {
  accessToken: string;
  refreshToken: string;
}

export interface QueryResponseDto {
  response: string;
}

export type StreamChunkType = 'META' | 'CITATION' | 'TEXT' | 'FINISH';

export interface StreamChunkResponseCitationDto {
  filename: string;
  fileChunkId: number;
  score: number | null;
  scoreLevel: string | null;
  selectionReason?: string | null;
}

export interface StreamChunkResponseTextDto {
  content: string;
}

export interface StreamChunkResponseMetaDto {
  metadata: ExplainableQueryMetadata;
}

export interface StreamChunkResponseFinishDto {
  message: string;
}

export interface StreamChunkResponseDto {
  type: StreamChunkType;
  content: StreamChunkResponseCitationDto | StreamChunkResponseTextDto | StreamChunkResponseMetaDto | StreamChunkResponseFinishDto;
}

export interface QueryTransformationView {
  type: string;
  value: string;
}

export interface PipelineStepMetric {
  step: string;
  durationMs: number;
  success: boolean;
  details?: string | null;
}

export interface ConfidenceMetadata {
  level: 'HIGH' | 'MEDIUM' | 'LOW';
  score: number;
  explanation: string;
}

export interface EvidenceMetadata {
  totalRetrievedChunks: number;
  usedChunks: number;
  bm25Hits: number;
  vectorHits: number;
  rerankedHits: number;
  coverage: number;
}

export interface SystemInsightsMetadata {
  partialAnswer: boolean;
  conflictingSources: boolean;
  fallbackUsed: boolean;
  fallbackReason?: string | null;
  warnings: string[];
}

export interface RetrievedChunkMetadata {
  fileChunkId: number;
  filename: string;
  text: string;
  bm25Score?: number | null;
  vectorScore?: number | null;
  rerankScore?: number | null;
  finalScore?: number | null;
  selectedForAnswer: boolean;
  selectionReason?: string | null;
  scoreLevel?: string | null;
  retrievedByBm25: boolean;
  retrievedByVector: boolean;
  reranked: boolean;
}

export interface ExplainableQueryMetadata {
  queryEvolution: QueryTransformationView[];
  retrievedChunks: RetrievedChunkMetadata[];
  confidence?: ConfidenceMetadata;
  evidence?: EvidenceMetadata;
  systemInsights?: SystemInsightsMetadata;
  timings: PipelineStepMetric[];
}

export interface CreateUserConversationResponseDto {
  conversationId: string;
}

export interface GetConversationResponseDto {
  title: string;
  conversationId: string;
}

export interface GetConversationMessageResponseDto {
  content: string;
  isUser: boolean;
}

export type FileStatusCode = 'UPLOADED' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

export interface CreateFileResponseDto {
  id: number;
  name: string;
  size: number;
  statusCode: FileStatusCode;
}

export interface GetAllTagResponseDto {
  id: number;
  name: string;
}

export interface GeatAllLdapGroupResponseDto {
  id: number;
  name: string;
}

export interface DocumentDto {
  id?: number | null;
  name: string;
  extension: string;
  size: number;
  statusCode?: FileStatusCode;
  totalChunks?: number | null;
  processedChunks?: number | null;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  last: boolean;
  first: boolean;
}

export const authService = {
  login: async (username: string, password: string): Promise<AuthenticationResponseDto> => {
    const res = await apiClient.post<ApiResponse<AuthenticationResponseDto>>('sessions/login', {
      username,
      password,
    });
    return res.data.data;
  },
  refresh: async (refreshToken: string): Promise<RefreshResponseDto> => {
    const res = await apiClient.post<ApiResponse<RefreshResponseDto>>('sessions/refresh', {
      refreshToken,
    });
    return res.data.data;
  },
  logout: async (accessToken: string, refreshToken: string): Promise<void> => {
    await apiClient.post('sessions/logout', {
      accessToken,
      refreshToken,
    });
  },
};

export interface QueryFileStatusResponseDto {
  id: number;
  status: FileStatusCode;
  totalChunks: number | null;
  processedChunks: number | null;
}

export const documentService = {
  getAll: async (page = 0, size = 10, name?: string): Promise<Page<DocumentDto>> => {
    let url = `files?page=${page}&size=${size}`;
    if (name) url += `&name=${encodeURIComponent(name)}`;
    const res = await apiClient.get<ApiResponse<Page<DocumentDto>>>(url);
    return res.data.data;
  },
  getStatuses: async (ids: number[]): Promise<QueryFileStatusResponseDto[]> => {
    if (!ids.length) return [];
    const params = new URLSearchParams();
    ids.forEach(id => params.append('idList', id.toString()));
    params.append('_t', Date.now().toString());
    const res = await apiClient.get<ApiResponse<QueryFileStatusResponseDto[]>>(`files/status?${params.toString()}`);
    return res.data.data;
  },
  downloadDocument: async (id: number, filename: string) => {
    const res = await apiClient.get(`files/${id}/download`, {
      responseType: 'blob'
    });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
  upload: async (file: File, tagIds: number[] = [], externalLdapGroupIds: number[] = []): Promise<CreateFileResponseDto> => {
    const formData = new FormData();
    formData.append('multipartFile', file);
    const metadata = new Blob([JSON.stringify({ 
      tagIdSet: tagIds,
      externalLdapGroupIdSet: externalLdapGroupIds
    })], { type: 'application/json' });
    formData.append('uploadMetadataRequestDto', metadata);
    const res = await apiClient.post<CreateFileResponseDto>('files', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return res.data;
  },
  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`files/${id}`);
  },
};

export interface GetFileChunkResponseDto {
  id: number;
  content: string;
  filename: string;
  fileId?: number;
  score?: number | null;
  scoreLevel?: string | null;
}

export const fileChunkService = {
  getById: async (id: number): Promise<GetFileChunkResponseDto> => {
    const res = await apiClient.get<ApiResponse<GetFileChunkResponseDto>>(`file-chunks/${id}`);
    return res.data.data;
  }
};

export const queryService = {
  query: async (query: string, conversationId: string): Promise<string> => {
    const res = await apiClient.post<ApiResponse<QueryResponseDto>>('queries', { query, conversationId });
    return res.data.data.response;
  },
};

export const conversationService = {
  create: async (): Promise<CreateUserConversationResponseDto> => {
    const res = await apiClient.post<ApiResponse<CreateUserConversationResponseDto>>('conversations');
    return res.data.data;
  },
  getAll: async (page = 0, size = 20): Promise<Page<GetConversationResponseDto>> => {
    const res = await apiClient.get<ApiResponse<Page<GetConversationResponseDto>>>(`conversations?page=${page}&size=${size}`);
    return res.data.data;
  },
  getById: async (id: string): Promise<GetConversationMessageResponseDto[]> => {
    const res = await apiClient.get<ApiResponse<GetConversationMessageResponseDto[]>>(`conversations/${id}`);
    return res.data.data;
  },
  delete: async (id: string): Promise<void> => {
    await apiClient.delete(`conversations/${id}`);
  },
};

export const tagService = {
  getAll: async (name?: string, page = 0, size = 20): Promise<Page<GetAllTagResponseDto>> => {
    let url = `tags?page=${page}&size=${size}`;
    if (name) url += `&name=${encodeURIComponent(name)}`;
    const res = await apiClient.get<ApiResponse<Page<GetAllTagResponseDto>>>(url);
    return res.data.data;
  },
};

export const ldapGroupService = {
  getNotBelonging: async (page = 0, size = 20): Promise<Page<GeatAllLdapGroupResponseDto>> => {
    const res = await apiClient.get<ApiResponse<Page<GeatAllLdapGroupResponseDto>>>(`ldap-groups/not-belonging?page=${page}&size=${size}`);
    return res.data.data;
  }
};
