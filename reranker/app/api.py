import logging

from fastapi import APIRouter, HTTPException

from app.config import get_settings
from app.model import RerankerModel
from app.schemas import HealthResponse, RerankRequest, RerankResponse, RerankResult

logger = logging.getLogger(__name__)

router = APIRouter()
settings = get_settings()
reranker = RerankerModel()


def _truncate(text: str, max_len: int) -> str:
    if len(text) <= max_len:
        return text
    return text[:max_len]


@router.get("/health", response_model=HealthResponse)
def health() -> HealthResponse:
    return HealthResponse(
        status="ok",
        model_loaded=reranker.is_loaded,
        model_name=settings.model_name,
        device=settings.device,
    )


@router.post("/v1/rerank", response_model=RerankResponse)
def rerank(request: RerankRequest) -> RerankResponse:
    if len(request.documents) > settings.max_documents_per_request:
        raise HTTPException(
            status_code=400,
            detail=f"Too many documents. Max allowed: {settings.max_documents_per_request}",
        )

    query = _truncate(request.query.strip(), settings.max_query_length)

    docs = []
    for doc in request.documents:
        text = doc.text.strip()
        if not text:
            continue
        docs.append(
            {
                "id": doc.id,
                "text": _truncate(text, settings.max_document_length),
                "metadata": doc.metadata,
            }
        )

    if not docs:
        raise HTTPException(status_code=400, detail="No valid non-empty documents provided")

    top_n = request.top_n or len(docs)
    top_n = min(top_n, len(docs))

    try:
        ranked = reranker.rerank(
            query=query,
            documents=[d["text"] for d in docs],
            top_n=top_n,
            normalize=request.normalize,
        )
    except Exception as exc:
        logger.exception("Reranking failed")
        raise HTTPException(status_code=500, detail=f"Reranking failed: {exc}") from exc

    results = []
    for index, score in ranked:
        source = docs[index]
        results.append(
            RerankResult(
                index=index,
                score=float(score),
                id=source["id"],
                text=source["text"] if request.return_documents else None,
                metadata=source["metadata"],
            )
        )

    return RerankResponse(
        model=settings.model_name,
        query=query,
        total_documents=len(docs),
        returned_documents=len(results),
        results=results,
    )