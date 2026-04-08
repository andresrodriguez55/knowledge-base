import logging
from typing import List, Tuple

import numpy as np
from sentence_transformers import CrossEncoder

from app.config import get_settings

logger = logging.getLogger(__name__)


class RerankerModel:
    def __init__(self) -> None:
        self.settings = get_settings()
        self._model: CrossEncoder | None = None

    @property
    def is_loaded(self) -> bool:
        return self._model is not None

    def load(self) -> None:
        if self._model is not None:
            return

        logger.info(
            "Loading reranker model: model_name=%s device=%s",
            self.settings.model_name,
            self.settings.device,
        )
        self._model = CrossEncoder(
            self.settings.model_name,
            device=self.settings.device,
            trust_remote_code=False,
        )
        logger.info("Reranker model loaded successfully")

    def _ensure_loaded(self) -> None:
        if self._model is None:
            self.load()

    def rerank(
        self,
        query: str,
        documents: List[str],
        top_n: int | None = None,
        normalize: bool = False,) -> List[Tuple[int, float]]:
        self._ensure_loaded()
        assert self._model is not None

        pairs = [[query, doc] for doc in documents]

        logger.info("Running rerank: documents=%d top_n=%s", len(documents), top_n)

        scores = self._model.predict(
            pairs,
            batch_size=self.settings.max_batch_size,
            show_progress_bar=False,
            convert_to_numpy=True,
        )

        if normalize:
            scores = self._minmax_normalize(scores)

        indexed_scores = list(enumerate(scores.tolist()))
        indexed_scores.sort(key=lambda x: x[1], reverse=True)

        if top_n is not None:
            indexed_scores = indexed_scores[:top_n]

        return indexed_scores

    @staticmethod
    def _minmax_normalize(scores: np.ndarray) -> np.ndarray:
        if len(scores) == 0:
            return scores
        min_score = float(np.min(scores))
        max_score = float(np.max(scores))
        if max_score == min_score:
            return np.ones_like(scores, dtype=np.float32)
        return (scores - min_score) / (max_score - min_score)