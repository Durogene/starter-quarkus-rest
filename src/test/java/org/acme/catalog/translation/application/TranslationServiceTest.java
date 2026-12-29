package org.acme.catalog.translation.application;

import org.acme.catalog.translation.application.dto.TranslationDTO;
import org.acme.catalog.translation.application.dto.usecases.TranslateRequest;
import org.acme.catalog.translation.infrastructure.client.IaClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Test unitaire : un faux client remplace ia-service, sans demarrer Quarkus. */
class TranslationServiceTest {

    private final TranslateRequest request =
            new TranslateRequest("Bonjour", "anglais");

    @Test
    void returnsTheTextFromTheIaService() {
        IaClient fakeClient = r -> new IaClient.IaTranslation("Hello");

        TranslationDTO result =
                new TranslationService(fakeClient).translate(request);

        assertEquals("Hello", result.text());
        assertFalse(result.fallback());
    }

    @Test
    void fallbackIsMarkedAsSuch() {
        IaClient unused = r -> null;

        TranslationDTO result =
                new TranslationService(unused).translationUnavailable(request);

        assertTrue(result.fallback());
    }
}
