package com.emna.demo.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    @Autowired
    private GeminiClient geminiClient;

    @Autowired
    private PromptBuilder promptBuilder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode generatePattern(String gridSize) {
        String prompt = promptBuilder.buildPatternGenerationPrompt(gridSize);
        String rawResponse = geminiClient.generateContent(prompt);
        return parseJsonResponse(rawResponse);
    }

    public JsonNode scoreAttempt(String targetGridJson, String playerGridJson) {
        String prompt = promptBuilder.buildScoringPrompt(targetGridJson, playerGridJson);
        String rawResponse = geminiClient.generateContent(prompt);
        return parseJsonResponse(rawResponse);
    }

    public JsonNode generateCoaching(String historySummary) {
        String prompt = promptBuilder.buildCoachingPrompt(historySummary);
        String rawResponse = geminiClient.generateContent(prompt);
        return parseJsonResponse(rawResponse);
    }

    public JsonNode recommendDifficulty(String historySummary) {
        String prompt = promptBuilder.buildDifficultyPrompt(historySummary);
        String rawResponse = geminiClient.generateContent(prompt);
        return parseJsonResponse(rawResponse);
    }

    private JsonNode parseJsonResponse(String rawResponse) {
        try {
            String cleaned = cleanJsonMarkdown(rawResponse);
            return objectMapper.readTree(cleaned);
        } catch (Exception e) {
            throw new RuntimeException("Réponse invalide de l'IA : " + rawResponse, e);
        }
    }

    private String cleanJsonMarkdown(String text) {
        // Au cas où Gemini entoure sa réponse de ```json ... ``` malgré nos instructions
        String cleaned = text.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("```json", "").replaceAll("```", "").trim();
        }
        return cleaned;
    }
}
