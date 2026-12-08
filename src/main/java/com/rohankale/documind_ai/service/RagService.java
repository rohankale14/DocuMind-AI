
package com.rohankale.documind_ai.service;

import com.rohankale.documind_ai.entity.DocumentChunk;
import com.rohankale.documind_ai.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final DocumentChunkRepository documentChunkRepository;
    private final EmbeddingService embeddingService;
    private final GeminiChatService geminiChatService;

    public RagService(
            DocumentChunkRepository documentChunkRepository,
            EmbeddingService embeddingService,
            GeminiChatService geminiChatService) {

        this.documentChunkRepository = documentChunkRepository;
        this.embeddingService = embeddingService;
        this.geminiChatService = geminiChatService;
    }

    // Find top 3 relevant chunks using cosine similarity
    public List<DocumentChunk> findRelevantChunks(
            Long documentId, String question) {

        float[] questionEmbedding =
                embeddingService.generateEmbedding(question);

        List<DocumentChunk> chunks =
                documentChunkRepository.findByDocument_Id(documentId);

        List<DocumentChunk> relevantChunks = new ArrayList<>();

        for (DocumentChunk chunk : chunks) {

            if (chunk.getEmbedding() != null) {
                relevantChunks.add(chunk);
            }
        }

        Map<DocumentChunk, Double> similarityScores = new HashMap<>();

        for (DocumentChunk chunk : relevantChunks) {

            float[] chunkEmbedding =
                    embeddingService.convertToFloat(chunk.getEmbedding());

            double score = embeddingService.calculateCosineSimilarity(
                    questionEmbedding,
                    chunkEmbedding
            );

            similarityScores.put(chunk, score);
        }

        relevantChunks.sort((chunk1, chunk2) ->
                Double.compare(
                        similarityScores.get(chunk2),
                        similarityScores.get(chunk1)
                )
        );

        List<DocumentChunk> matchedChunks = new ArrayList<>();

        for (DocumentChunk chunk : relevantChunks) {

            double score = similarityScores.get(chunk);

            if (score >= 0.50) {
                matchedChunks.add(chunk);
            }

            if (matchedChunks.size() == 3) {
                break;
            }
        }

        return matchedChunks;
    }


    public String askQuestion(Long documentId, String question) {

        List<DocumentChunk> relevantChunks =
                findRelevantChunks(documentId, question);

        if (relevantChunks.isEmpty()) {
            return "The uploaded document does not contain this information.";
        }

        List<String> chunkTexts = relevantChunks.stream()
                .map(DocumentChunk::getChunkText)
                .toList();

        return geminiChatService.generateAnswerUsingChunks(
                question,
                chunkTexts
        );
    }

}
