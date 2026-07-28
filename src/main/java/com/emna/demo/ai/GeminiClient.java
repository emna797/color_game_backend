package com.emna.demo.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    // Clé API récupérée depuis application.properties
    @Value("${gemini.api.key}")
    private String apiKey;

    // URL de l'API Gemini récupérée depuis application.properties
    @Value("${gemini.api.url}")
    private String apiUrl;

    // Objet permettant d'envoyer des requêtes HTTP
    private final RestTemplate restTemplate = new RestTemplate();

    
    public String generateContent(String prompt) {

        // Construction de l'URL avec la clé API
        String url = apiUrl + "?key=" + apiKey;

        // Construction du corps de la requête JSON attendu par Gemini
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        // Création des en-têtes HTTP
        HttpHeaders headers = new HttpHeaders();

        // Indique que le corps de la requête est au format JSON
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-goog-api-key", apiKey); 

        // Création de la requête HTTP complète (body + headers)
        HttpEntity<Map<String, Object>> request =new HttpEntity<>(requestBody, headers);

        // Envoi de la requête POST vers l'API Gemini
        // La réponse JSON est convertie automatiquement en Map
        Map<String, Object> response =restTemplate.postForObject(url, request, Map.class);

        // Extraction du texte généré par Gemini
        return extractTextFromResponse(response);
    }

    /**
     * Extrait le texte généré à partir de la réponse JSON de Gemini.
     */
    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(Map<String, Object> response) {

        // Récupère la liste des réponses proposées par Gemini
        List<Map<String, Object>> candidates =
                (List<Map<String, Object>>) response.get("candidates");

        // Récupère le contenu du premier résultat
        Map<String, Object> content =
                (Map<String, Object>) candidates.get(0).get("content");

        // Récupère la liste des parties du contenu
        List<Map<String, Object>> parts =
                (List<Map<String, Object>>) content.get("parts");

        // Retourne le texte de la première partie
        return (String) parts.get(0).get("text");
    }
}