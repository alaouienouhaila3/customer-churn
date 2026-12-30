package com.churn.churn_ai_service.genai;

import com.churn.churn_ai_service.xai.ExplanationService.Factor;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/** Composant GenAI : explique en francais le resultat reel du modele (RAG). */
@Service
public class RetentionAdvisor {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RetentionAdvisor(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    public String advise(double riskScore, List<Factor> factors) {
        String up = factors.stream().filter(f -> f.impact() > 0)
                .map(Factor::facteur).collect(Collectors.joining(", "));
        String down = factors.stream().filter(f -> f.impact() < 0)
                .map(Factor::facteur).collect(Collectors.joining(", "));

        // RAG, etape 2 : chercher les fiches les plus proches des facteurs de risque
        String context = vectorStore
                .similaritySearch(SearchRequest.builder().query(up).topK(3).build())
                .stream().map(Document::getText).collect(Collectors.joining("\n\n"));

        // RAG, etape 3 : le LLM redige a partir de ces fiches
        return chatClient.prompt()
                .system("""
                        Tu es un conseiller en fidelisation d'un operateur telecom.
                        Reponds en francais, en 6 phrases maximum.
                        Utilise uniquement les donnees et les fiches fournies.
                        N'invente ni prix, ni remise, ni information sur le client.
                        """)
                .user("""
                        Score de risque : %s %%
                        Facteurs qui augmentent le risque : %s
                        Facteurs qui diminuent le risque : %s

                        Fiches :
                        %s

                        Explique le risque puis propose des actions.
                        """.formatted(riskScore, up, down, context))
                .call()
                .content();
    }
}
