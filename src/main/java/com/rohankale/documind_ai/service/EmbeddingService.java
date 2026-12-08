package com.rohankale.documind_ai.service;


import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel)
    {
        this.embeddingModel = embeddingModel;
    }


    public float[] generateEmbedding(String text) {

        float[] embedding =  embeddingModel.embed(text);

        System.out.println("Embedding dimensions: " + embedding.length);

        return embedding;
    }

    public byte[] convertToBytes(float[] embedding) {

        ByteBuffer buffer = ByteBuffer.allocate(embedding.length * 4);

        for (float value : embedding) {
            buffer.putFloat(value);
        }

        return buffer.array();
    }

    public float[] convertToFloat(byte[] bytes) {

        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        float[] embedding = new float[bytes.length / 4];

        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = buffer.getFloat();
        }

        return embedding;
    }

    public List<float[]> generateEmbeddings(List<String> texts) {
        return embeddingModel.embed(texts);
    }

    public double calculateCosineSimilarity(float[] question, float[] chunk) {

        double sum = 0;
        double questionLength = 0;
        double chunkLength = 0;

        for (int i = 0; i < question.length; i++) {

            sum += question[i] * chunk[i];

            questionLength += question[i] * question[i];

            chunkLength += chunk[i] * chunk[i];
        }

        return sum / (Math.sqrt(questionLength) * Math.sqrt(chunkLength));
    }


}
