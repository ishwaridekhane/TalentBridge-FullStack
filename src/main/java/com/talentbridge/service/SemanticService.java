package com.talentbridge.service;

import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SemanticService {

    private final EmbeddingModel model =
        new AllMiniLmL6V2EmbeddingModel();

    public double similarity(String first, String second) {
        float[] a = model.embed(first).content().vector();
        float[] b = model.embed(second).content().vector();

        double dot = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) return 0;

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public double semanticScore(String resume, String job) {
        double score = similarity(resume, job);
        return Math.round(Math.max(0, Math.min(1, score))
            * 10000.0) / 100.0;
    }

    public String retrieveEvidence(String resume, String job) {
        List<String> chunks = new ArrayList<>();

        for (String line : resume.split("[\\n.!?;]+")) {
            if (!line.isBlank()) {
                chunks.add(line.trim());
            }
        }

        if (chunks.isEmpty()) return resume;

        Map<String, Double> scores = new HashMap<>();

        for (String chunk : chunks) {
            scores.put(chunk, similarity(chunk, job));
        }

        chunks.sort((a, b) ->
            Double.compare(scores.get(b), scores.get(a)));

        return String.join(" | ",
            chunks.subList(0, Math.min(3, chunks.size())));
    }
}
