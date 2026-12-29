package org.acme.ia.api;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.acme.ia.application.Translator;

/** Points d'entree metier : l'appelant demande une traduction, pas un prompt. */
@Path("/api/v1/ia")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IaResource {

    // On depend du contrat (l'interface), jamais de la classe concrete
    private final Translator translator;

    public IaResource(Translator translator) {
        this.translator = translator;
    }

    @POST
    @Path("/translate")
    public TranslationDTO translate(@Valid TranslateRequest request) {
        return new TranslationDTO(
                translator.translate(request.text(), request.targetLanguage())
        );
    }
}
