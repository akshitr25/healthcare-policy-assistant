package com.akshit.healthcareassistant.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyRetrievalService {
    private final VectorStore vectorStore;

    public PolicyRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> retrieveRelevantChunks(String question) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.65)
                .build();

        List<Document> results = vectorStore.similaritySearch(searchRequest);
        if(results.isEmpty())
            return List.of();

        for (Document document : results) {
            System.out.println("Retrieved content: " + document.getText());
            System.out.println("Metadata: " + document.getMetadata());
            System.out.println("Similarity score: " + document.getScore());
        }
        return results;
    }
}
