from typing import List, Optional
from pydantic import BaseModel, Field, field_validator


class DocumentInput(BaseModel):
    id: Optional[str] = Field(default=None, description="Optional client-side identifier")
    text: str = Field(..., min_length=1, description="Chunk/document text")
    metadata: Optional[dict] = Field(default=None, description="Arbitrary metadata propagated back")


class RerankRequest(BaseModel):
    query: str = Field(..., min_length=1)
    documents: List[DocumentInput] = Field(..., min_length=1)
    top_n: Optional[int] = Field(default=None, ge=1)
    return_documents: bool = Field(default=True)
    normalize: bool = Field(default=False)

    @field_validator("query")
    @classmethod
    def strip_query(cls, value: str) -> str:
        value = value.strip()
        if not value:
            raise ValueError("query must not be blank")
        return value

    @field_validator("documents")
    @classmethod
    def validate_documents(cls, docs: List[DocumentInput]) -> List[DocumentInput]:
        if not docs:
            raise ValueError("documents must not be empty")
        return docs


class RerankResult(BaseModel):
    index: int
    score: float
    id: Optional[str] = None
    text: Optional[str] = None
    metadata: Optional[dict] = None


class RerankResponse(BaseModel):
    model: str
    query: str
    total_documents: int
    returned_documents: int
    results: List[RerankResult]


class HealthResponse(BaseModel):
    status: str
    model_loaded: bool
    model_name: str
    device: str