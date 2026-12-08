
package com.rohankale.documind_ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeminiChatService {

    private final ChatClient chatClient;

    public GeminiChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String generateResponse(String prompt) {

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    public String generateAnswerUsingChunks(
            String question,
            List<String> relevantChunks) {

        String documentContent = String.join(
                "\n\n--- Next Relevant Chunk ---\n\n",
                relevantChunks
        );

        String prompt = """
                You are a document question-answering assistant.

                Answer the user's question using only the provided document content.

                Question:
                %s

                Document Content:
                %s

                Instructions:
                - Use only the provided document content.
                - Do not use outside knowledge.
                - Use information from multiple chunks when required.
                - If the answer is not available in the content, say:
                  "The uploaded document does not contain this information."
                - Give a clear and concise answer.
                """.formatted(question, documentContent);

        return generateResponse(prompt);
    }
}
