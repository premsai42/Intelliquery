package com.intelliquery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {
    @NotBlank
    private String message;

    /** Use RAG (vector search over ingested PDFs) */
    private boolean useRag = true;

    /** Top K documents to fetch from vector store */
    private int topK = 5;
}
