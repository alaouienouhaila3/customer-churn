package com.churn.churn_ai_service.genai;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** RAG, etape 1 : decoupe le playbook et le stocke dans pgvector. */
@Component
public class PlaybookLoader implements CommandLineRunner {

    private final VectorStore vectorStore;

    public PlaybookLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) throws Exception {
        String text = new ClassPathResource("retention-playbook.md")
                .getContentAsString(StandardCharsets.UTF_8);
        List<Document> documents = new ArrayList<>();
        for (String section : text.split("(?m)^## ")) {
            if (section.isBlank() || section.startsWith("# ")) {
                continue;
            }
            // id fixe : un redemarrage ne cree pas de doublons
            String id = UUID.nameUUIDFromBytes(section.getBytes(StandardCharsets.UTF_8)).toString();
            documents.add(Document.builder().id(id).text(section.strip()).build());
        }
        vectorStore.add(documents);
        System.out.println(documents.size() + " fiches du playbook indexees");
    }
}
