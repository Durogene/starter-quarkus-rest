package org.acme.ia.infrastructure;

import jakarta.enterprise.context.ApplicationScoped;

import org.acme.ia.application.Translator;
import org.acme.ia.infrastructure.LlmClient.ChatRequest;
import org.acme.ia.infrastructure.LlmClient.ChatResponse;
import org.acme.ia.infrastructure.LlmClient.Message;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Optional;

/** Vraie implementation : elle appelle le LLM. */
@ApplicationScoped
public class LlmTranslator implements Translator {

    @ConfigProperty(name = "llm.model")
    String model;

    @ConfigProperty(name = "llm.api-key")
    Optional<String> apiKey;

    private final LlmClient client;

    public LlmTranslator(@RestClient LlmClient client) {
        this.client = client;
    }

    @Override
    public String translate(String text, String targetLanguage) {
        // La consigne et le texte de l'utilisateur sont dans deux messages separes
        ChatRequest request = new ChatRequest(model, List.of(
                new Message("system",
                        "Tu es un traducteur. Traduis le message de l'utilisateur en "
                                + targetLanguage
                                + ". Reponds uniquement avec la traduction."),
                new Message("user", text)
        ));

        ChatResponse response =
                client.chat("Bearer " + apiKey.orElse(""), request);

        if (response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("Reponse vide du LLM");
        }
        return response.choices().get(0).message().content();
    }
}
