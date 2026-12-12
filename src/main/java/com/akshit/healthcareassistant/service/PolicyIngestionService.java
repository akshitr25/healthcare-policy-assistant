package com.akshit.healthcareassistant.service;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyIngestionService {
    private final PolicyDocumentService policyDocumentService;
    private final VectorStore vectorStore;

    public PolicyIngestionService(PolicyDocumentService policyDocumentService, VectorStore vectorStore) {
        this.policyDocumentService = policyDocumentService;
        this.vectorStore = vectorStore;
    }

    public void ingestPolicy() {
        // 1. Load the PDF and split it into chunks
        List<Document> chunks = policyDocumentService.loadPolicyChunks();

        // 2. Generate embeddings and store the chunks
        vectorStore.add(chunks);
        System.out.println(
                "Successfully ingested " + chunks.size() + " chunks."
        );
    }
}
