
package com.akshit.healthcareassistant.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyDocumentService {

    public List<Document> loadPolicy() {

        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(
                        new ClassPathResource(
                                "policies/sample-policy.pdf"
                        )
                );

        return reader.read();
    }


    public List<Document> loadPolicyChunks() {

        // Step 1: Load the original PDF documents
        List<Document> documents = loadPolicy();

        // Step 2: Create the text splitter
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(150)
                        .withMinChunkSizeChars(80)
                        .withMinChunkLengthToEmbed(20)
                        .withMaxNumChunks(100)
                        .withKeepSeparator(true)
                        .build();

        // Step 3: Split documents into smaller chunks
        return splitter.apply(documents);
    }

}
