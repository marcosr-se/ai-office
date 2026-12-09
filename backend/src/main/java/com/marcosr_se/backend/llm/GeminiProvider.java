package com.marcosr_se.backend.llm;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class GeminiProvider implements LLMProvider {

    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private static final int MAX_ATTEMPTS = 4;

    private final String apiKey;
    private final JsonMapper json = new JsonMapper();
    private final HttpClient http = HttpClient.newHttpClient();

    public GeminiProvider(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String complete(String prompt) {
        String responseBody = send(buildBody(prompt));
        return extractText(responseBody);
    }

    // 1) Monta el JSON que espera Gemini: {"contents":[{"parts":[{"text":"..."}]}]}
    private String buildBody(String prompt) {
        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );
        return json.writeValueAsString(body);
    }

    // 2) Lo envía por HTTP (lo mismo que hacía curl) y devuelve el JSON de la respuesta
    private String send(String body) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            for (int attempt = 1; ; attempt++) {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    return response.body();
                }
                // 503 = Google saturado: esperamos un poco y lo volvemos a intentar
                if (response.statusCode() == 503 && attempt < MAX_ATTEMPTS) {
                    System.out.println("[Gemini] Saturado (503), reintento " + attempt + " en "
                            + (attempt * 5) + " s...");
                    Thread.sleep(attempt * 5000L);
                    continue;
                }
                if (response.statusCode() == 429){
                    throw new IllegalStateException("Se acabo la cuota gratuita de Gemini (429). Espera un rato o prueba manana.");
                }
                throw new IllegalStateException(
                        "Gemini respondio HTTP " + response.statusCode() + ": " + response.body());

            }
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("No se pudo conectar con Gemini", e);
        }
    }

    // 3) Busca candidates[0].content.parts y junta el "text" de todos los trozos
    private String extractText(String responseBody) {
        JsonNode parts = json.readTree(responseBody)
                .path("candidates").path(0)
                .path("content").path("parts");
        StringBuilder text = new StringBuilder();
        for (JsonNode part : parts) {
            text.append(part.path("text").asString(""));
        }
        if (text.isEmpty()) {
            throw new IllegalStateException("Gemini respondio sin texto: " + responseBody);
        }
        return text.toString();
    }
}
