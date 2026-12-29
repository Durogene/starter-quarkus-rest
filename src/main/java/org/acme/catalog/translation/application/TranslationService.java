package org.acme.catalog.translation.application;

import io.micrometer.core.annotation.Counted;
import jakarta.enterprise.context.ApplicationScoped;

import org.acme.catalog.translation.application.dto.TranslationDTO;
import org.acme.catalog.translation.application.dto.usecases.TranslateRequest;
import org.acme.catalog.translation.infrastructure.client.IaClient;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Appelle ia-service en se protegeant de ses pannes.
 */
@ApplicationScoped
public class TranslationService {

    private final IaClient iaClient;

    public TranslationService(@RestClient IaClient iaClient) {
        this.iaClient = iaClient;
    }

    @Counted("bot.translations")
    @Timeout(10_000)                                          // 10 s maximum par essai
    @Retry(maxRetries = 2, delay = 500)                       // 2 nouveaux essais, espaces de 0,5 s
    @CircuitBreaker(requestVolumeThreshold = 4, delay = 10_000) // trop d'echecs : on arrete d'appeler 10 s
    @Fallback(fallbackMethod = "translationUnavailable")      // tout a echoue : reponse de secours
    public TranslationDTO translate(TranslateRequest request) {
        return new TranslationDTO(iaClient.translate(request).text(), false);
    }

    /** Memes parametres et meme type de retour que translate : c'est obligatoire. */
    TranslationDTO translationUnavailable(TranslateRequest request) {
        return new TranslationDTO(
                "Le service de traduction est indisponible, reessayez plus tard.",
                true
        );
    }
}
