package com.akshit.healthcareassistant.service;

import com.akshit.healthcareassistant.dto.PolicyAnswerResponse;
import com.akshit.healthcareassistant.dto.SourceReference;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import org.springframework.ai.document.Document;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final PolicyRetrievalService policyRetrievalService;

    public AiService(ChatClient chatClient,
                     PolicyRetrievalService policyRetrievalService) {
        this.chatClient = chatClient;
        this.policyRetrievalService = policyRetrievalService;
    }

    public String chat(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public PolicyAnswerResponse askPolicyQuestion(String question) {
        List<Document> relevantChunks = policyRetrievalService.retrieveRelevantChunks(question);
        System.out.println("Retrieved chunks: " + relevantChunks.size());

        if (relevantChunks.isEmpty()) {
            return new PolicyAnswerResponse(
                    "The provided policy document does not contain this information.",
                    List.of()
            );
        }
        StringBuilder contextBuilder = new StringBuilder();

        for(Document document:relevantChunks) {
            Object page=document.getMetadata().get("page_number");
            contextBuilder.append("[Page")
                    .append(page)
                    .append("]\n")
                    .append(document.getText())
                    .append("\n\n");
        }
        String context=contextBuilder.toString();
        String answer=chatClient.prompt().system("""
                You are a healthcare insurance policy assistant.
                
                                    Answer using only the provided policy context.
                                    If the context does not contain the answer, say:
                                    "The provided policy document does not contain this information."
                
                                    Mention the source page number when answering.
                                    Do not invent policy terms or coverage.
                """)
                .user("""
                        Policy context:
                                            %s
                        
                                            User question:
                                            %s
                        """.formatted(context,question))
                .call()
                .content();
        String fallback =
                "The provided policy document does not contain this information.";

        if (answer.contains(fallback)) {
            return new PolicyAnswerResponse(fallback, List.of());
        }
        List<SourceReference> sources = new ArrayList<>();
        for(Document document:relevantChunks){
            Object page = document.getMetadata().get("page_number");

            Integer pageNumber = page instanceof Number
                    ? ((Number) page).intValue()
                    : null;

            if (pageNumber != null) {
                sources.add(new SourceReference(
                        pageNumber,
                        document.getText().trim()
                ));
            }
        }
        return new PolicyAnswerResponse(answer, sources);
    }
}