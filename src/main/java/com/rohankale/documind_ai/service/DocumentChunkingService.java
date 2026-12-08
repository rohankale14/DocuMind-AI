
package com.rohankale.documind_ai.service;

import com.rohankale.documind_ai.entity.DocumentChunk;
import com.rohankale.documind_ai.entity.Document;
import com.rohankale.documind_ai.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentChunkingService {

    private final DocumentChunkRepository documentChunkRepository;
    private final EmbeddingService embeddingService;

    public DocumentChunkingService(
            DocumentChunkRepository documentChunkRepository,
            EmbeddingService embeddingService) {

        this.documentChunkRepository = documentChunkRepository;
        this.embeddingService = embeddingService;
    }

    private static final int CHUNK_SIZE = 1000;

    // Split text while preserving paragraph boundaries
    public List<String> splitTextIntoChunks(String text) {

        List<String> chunks = new ArrayList<>();

        String[] paragraphs = text.split("\\R\\s*\\R");

        StringBuilder currentChunk = new StringBuilder();

        for (String paragraph : paragraphs) {

            paragraph = paragraph.trim();

            if (paragraph.isEmpty()) {
                continue;
            }

            // Handle paragraphs larger than chunk size
            if (paragraph.length() > CHUNK_SIZE) {

                if (!currentChunk.isEmpty()) {
                    chunks.add(currentChunk.toString().trim());
                    currentChunk.setLength(0);
                }

                int start = 0;

                while (start < paragraph.length()) {

                    int end = Math.min(
                            start + CHUNK_SIZE,
                            paragraph.length()
                    );

                    if (end < paragraph.length()) {

                        // Prefer splitting at a sentence boundary
                        int sentenceEnd = -1;

                        for (int i = end - 1; i > start; i--) {

                            char ch = paragraph.charAt(i);

                            if ((ch == '.' || ch == '?' || ch == '!')
                                    && (i + 1 == paragraph.length()
                                    || Character.isWhitespace(paragraph.charAt(i + 1)))) {

                                sentenceEnd = i + 1;
                                break;
                            }
                        }

                        if (sentenceEnd > start) {
                            end = sentenceEnd;
                        } else {

                            // If no sentence boundary exists, split at a word boundary
                            int lastSpace = paragraph.lastIndexOf(' ', end);

                            if (lastSpace > start) {
                                end = lastSpace;
                            }
                        }
                    }

                    chunks.add(
                            paragraph.substring(start, end).trim()
                    );

                    start = end;

                    // Skip spaces before the next chunk
                    while (start < paragraph.length()
                            && Character.isWhitespace(paragraph.charAt(start))) {
                        start++;
                    }
                }

                continue;
            }

            // Check whether paragraph fits in current chunk
            int requiredLength = currentChunk.length();

            if (!currentChunk.isEmpty()) {
                requiredLength += 2;
            }

            requiredLength += paragraph.length();

            if (requiredLength > CHUNK_SIZE) {

                chunks.add(currentChunk.toString().trim());

                // Start a fresh chunk
                currentChunk.setLength(0);
            }

            if (!currentChunk.isEmpty()) {
                currentChunk.append("\n\n");
            }

            currentChunk.append(paragraph);
        }

        // Save remaining text
        if (!currentChunk.isEmpty()) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    // Generate embeddings and save chunks
    public void saveChunks(List<String> chunks, Document document) {

        List<DocumentChunk> documentChunks = new ArrayList<>();

        List<float[]> embeddings =
                embeddingService.generateEmbeddings(chunks);

        for (int i = 0; i < chunks.size(); i++) {

            String chunkText = chunks.get(i);

            byte[] embeddingBytes =
                    embeddingService.convertToBytes(embeddings.get(i));

            DocumentChunk documentChunk = new DocumentChunk(
                    chunkText,
                    i,
                    document,
                    embeddingBytes
            );

            documentChunks.add(documentChunk);
        }

        documentChunkRepository.saveAll(documentChunks);
    }
}
