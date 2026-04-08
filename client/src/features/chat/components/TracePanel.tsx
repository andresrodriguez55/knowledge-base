import { ChevronDown, ChevronUp, FileText, Gauge, GitBranch, Sparkles, Timer, TriangleAlert } from 'lucide-react';
import type { ExplainableQueryMetadata } from '../../../services/api';
import { getConfidenceGlow, getScoreColor } from '../utils/score';

interface TracePanelProps {
  messageId: string;
  traceMetadata: ExplainableQueryMetadata;
  isExpanded: boolean;
  onToggle: (messageId: string) => void;
}

export const TracePanel = ({ messageId, traceMetadata, isExpanded, onToggle }: TracePanelProps) => {
  const confidence = traceMetadata.confidence;
  const evidence = traceMetadata.evidence;
  const insights = traceMetadata.systemInsights;
  const topChunks = [...(traceMetadata.retrievedChunks || [])]
    .sort((a, b) => (b.finalScore ?? 0) - (a.finalScore ?? 0))
    .slice(0, 5);

  return (
    <div style={{ marginTop: 14, borderTop: '1px solid rgba(255,255,255,0.08)', paddingTop: 12 }}>
      <button
        onClick={() => onToggle(messageId)}
        style={{
          width: '100%',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          background: 'rgba(88, 166, 255, 0.08)',
          border: '1px solid rgba(88, 166, 255, 0.3)',
          color: '#9ecbff',
          borderRadius: 10,
          padding: '8px 10px',
          cursor: 'pointer'
        }}
      >
        <span style={{ display: 'flex', gap: 8, alignItems: 'center', fontSize: '0.82rem', fontWeight: 600 }}>
          <Sparkles size={14} />
          Trace Intelligence Panel
        </span>
        {isExpanded ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
      </button>

      {isExpanded && (
        <div style={{ marginTop: 10, display: 'grid', gap: 10 }}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0,1fr))', gap: 8 }}>
            <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.72rem', color: '#8b949e' }}><Gauge size={12} />Confidence</div>
              <div style={{ marginTop: 4, display: 'flex', alignItems: 'center', gap: 8 }}>
                <span style={{ fontSize: '0.9rem', fontWeight: 700, color: getScoreColor(confidence?.level), textShadow: getConfidenceGlow(confidence?.level) }}>
                  {confidence?.level || 'LOW'}
                </span>
                <span style={{ fontSize: '0.78rem', color: '#c9d1d9' }}>{typeof confidence?.score === 'number' ? confidence.score.toFixed(3) : '-'}</span>
              </div>
            </div>
            <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.72rem', color: '#8b949e' }}><FileText size={12} />Evidence</div>
              <div style={{ marginTop: 4, fontSize: '0.82rem' }}>{evidence?.usedChunks ?? 0}/{evidence?.totalRetrievedChunks ?? 0} chunks used</div>
              <div style={{ marginTop: 3, fontSize: '0.72rem', color: '#8b949e' }}>Coverage {(evidence?.coverage ?? 0).toFixed(3)}</div>
            </div>
            <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.72rem', color: '#8b949e' }}><Timer size={12} />Pipeline</div>
              <div style={{ marginTop: 4, fontSize: '0.82rem' }}>{traceMetadata.timings?.length ?? 0} steps</div>
              <div style={{ marginTop: 3, fontSize: '0.72rem', color: '#8b949e' }}>{(traceMetadata.timings || []).reduce((acc, s) => acc + (s.durationMs || 0), 0)} ms total</div>
            </div>
          </div>

          <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.78rem', marginBottom: 8, color: '#9ecbff' }}>
              <Timer size={13} /> Pipeline Timeline
            </div>
            <div style={{ display: 'grid', gap: 6 }}>
              {(traceMetadata.timings || []).map((step, idx) => (
                <div key={`${step.step}-${idx}`} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.75rem', padding: '6px 8px', background: 'rgba(0,0,0,0.25)', borderRadius: 8 }}>
                  <span>{step.step}</span>
                  <span style={{ color: step.success ? '#4ade80' : '#f87171' }}>{step.durationMs} ms</span>
                </div>
              ))}
            </div>
          </div>

          <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.78rem', marginBottom: 8, color: '#9ecbff' }}>
              <GitBranch size={13} /> Query Evolution
            </div>
            <div style={{ display: 'grid', gap: 6 }}>
              {(traceMetadata.queryEvolution || []).slice(-6).map((q, idx) => (
                <div key={`${q.type}-${idx}`} style={{ fontSize: '0.74rem', padding: '6px 8px', background: 'rgba(0,0,0,0.25)', borderRadius: 8 }}>
                  <strong>{q.type}</strong>
                  <div style={{ opacity: 0.85, marginTop: 3 }}>{q.value}</div>
                </div>
              ))}
            </div>
          </div>

          {insights?.warnings?.length ? (
            <div style={{ background: 'rgba(239,68,68,0.08)', border: '1px solid rgba(239,68,68,0.25)', borderRadius: 10, padding: 10 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.78rem', marginBottom: 8, color: '#fca5a5' }}>
                <TriangleAlert size={13} /> System Warnings
              </div>
              <ul style={{ margin: 0, paddingLeft: 18, fontSize: '0.75rem' }}>
                {insights.warnings.map((w, idx) => <li key={`${w}-${idx}`}>{w}</li>)}
              </ul>
            </div>
          ) : null}

          <div style={{ background: 'rgba(255,255,255,0.03)', border: '1px solid rgba(255,255,255,0.08)', borderRadius: 10, padding: 10 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontSize: '0.78rem', marginBottom: 8, color: '#9ecbff' }}>
              <Sparkles size={13} /> Top Evidence Chunks
            </div>
            <div style={{ display: 'grid', gap: 6 }}>
              {topChunks.map((chunk, idx) => (
                <div key={`${chunk.fileChunkId}-${idx}`} style={{ fontSize: '0.74rem', padding: '8px', background: 'rgba(0,0,0,0.25)', borderRadius: 8 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                    <span style={{ fontWeight: 600 }}>{chunk.filename || 'unknown file'} #{chunk.fileChunkId}</span>
                    <span style={{ color: getScoreColor(chunk.scoreLevel) }}>{chunk.finalScore?.toFixed?.(3) ?? '-'}</span>
                  </div>
                  {chunk.selectionReason && <div style={{ marginTop: 4, opacity: 0.85 }}>{chunk.selectionReason}</div>}
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
