package com.akshit.healthcareassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import org.springframework.ai.document.Document;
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

    public String askPolicyQuestion(String question) {
        List<Document> relevantChunks = policyRetrievalService.retrieveRelevantChunks(question);
        System.out.println("Retrieved chunks: " + relevantChunks.size());

        for (Document document : relevantChunks) {
            System.out.println("----- Retrieved Document -----");
            System.out.println(document.getText());
            System.out.println("Metadata: " + document.getMetadata());
        }

        String context = relevantChunks.stream()
                .map(Document::getText)
                .reduce("", (a,b)->a+"\n"+b);

        return chatClient.prompt()
                .system("""
                        You are a healthcare insurance policy assistant.
                                                Answer questions using only the policy context provided.
                                                If the context does not contain the answer, say:
                                                "The provided policy document does not contain this information."
                                                Do not invent policy terms or coverage.
                        """)
                .user("""
                        Policy context:
                                                %s
                        
                                                User question:
                                                %s
                        """.formatted(context, question))
                .call()
                .content();
    }
}