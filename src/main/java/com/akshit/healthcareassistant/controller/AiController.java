
package com.akshit.healthcareassistant.controller;

import com.akshit.healthcareassistant.dto.PolicyAnswerResponse;
import com.akshit.healthcareassistant.service.AiService;
import com.akshit.healthcareassistant.service.PolicyDocumentService;
import com.akshit.healthcareassistant.service.PolicyIngestionService;
import com.akshit.healthcareassistant.service.PolicyRetrievalService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final PolicyDocumentService policyDocumentService;
    private final PolicyIngestionService policyIngestionService;
    private final PolicyRetrievalService policyRetrievalService;

    public AiController(
            AiService aiService,
            PolicyDocumentService policyDocumentService,
            PolicyIngestionService policyIngestionService,
            PolicyRetrievalService policyRetrievalService) {
        this.aiService = aiService;
        this.policyDocumentService = policyDocumentService;
        this.policyIngestionService = policyIngestionService;
        this.policyRetrievalService = policyRetrievalService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody ChatRequest request) {
        return aiService.chat(request.question());
    }

    @GetMapping("/policy/read")
    public List<Document> readPolicy() {
        return policyDocumentService.loadPolicy();
    }

    @GetMapping("/policy/chunks")
    public List<Document> readPolicyChunks() {
        return policyDocumentService.loadPolicyChunks();
    }

    @PostMapping("/policy/ingest")
    public String ingestPolicy() {
        policyIngestionService.ingestPolicy();
        return "Policy ingestion completed successfully.";
    }

    @PostMapping("/policy/ask")
    public PolicyAnswerResponse retrievePolicy(@RequestBody ChatRequest request) {
        return aiService.askPolicyQuestion(request.question);
    }

    public record ChatRequest(String question) {}
}
