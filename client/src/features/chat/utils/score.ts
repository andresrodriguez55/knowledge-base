export const getScoreColor = (level?: string | null) => {
  switch (level) {
    case 'HIGH': return '#22c55e';
    case 'MEDIUM': return '#f59e0b';
    case 'LOW': return '#ef4444';
    case 'VERY_GOOD': return '#238636';
    case 'GOOD': return '#2ea043';
    case 'INTERMEDIATE': return '#d29922';
    case 'BAD': return '#db6d28';
    case 'VERY_BAD': return '#f85149';
    default: return '#8b949e';
  }
};

export const getConfidenceGlow = (level?: string) => {
  switch (level) {
    case 'HIGH': return '0 0 18px rgba(34,197,94,0.35)';
    case 'MEDIUM': return '0 0 18px rgba(245,158,11,0.35)';
    default: return '0 0 18px rgba(239,68,68,0.25)';
  }
};
