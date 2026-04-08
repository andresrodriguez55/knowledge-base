import os
from functools import lru_cache
from pydantic import BaseModel, Field

class Settings(BaseModel):
    app_name: str = Field(default=os.getenv("APP_NAME", "reranker-service"))
    app_version: str = Field(default=os.getenv("APP_VERSION", "1.0.0"))
    host: str = Field(default=os.getenv("HOST", "0.0.0.0"))
    port: int = Field(default=int(os.getenv("PORT", "8000")))

    model_name: str = Field(default=os.getenv("RERANK_MODEL_NAME", "BAAI/bge-reranker-base"))
    device: str = Field(default=os.getenv("RERANK_DEVICE", "cpu"))
    max_batch_size: int = Field(default=int(os.getenv("MAX_BATCH_SIZE", "64")))
    max_documents_per_request: int = Field(default=int(os.getenv("MAX_DOCUMENTS_PER_REQUEST", "100")))
    max_query_length: int = Field(default=int(os.getenv("MAX_QUERY_LENGTH", "2000")))
    max_document_length: int = Field(default=int(os.getenv("MAX_DOCUMENT_LENGTH", "12000")))

    log_level: str = Field(default=os.getenv("LOG_LEVEL", "INFO"))
    preload_model: bool = Field(default=os.getenv("PRELOAD_MODEL", "true").lower() == "true")

@lru_cache
def get_settings() -> Settings:
    return Settings()