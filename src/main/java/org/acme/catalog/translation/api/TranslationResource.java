package org.acme.catalog.translation.api;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.acme.catalog.translation.application.TranslationService;
import org.acme.catalog.translation.application.dto.TranslationDTO;
import org.acme.catalog.translation.application.dto.usecases.TranslateRequest;

/** Permet de tester la traduction dans Swagger, sans passer par Discord. */
@Path("/api/v1/translations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TranslationResource {

    private final TranslationService service;

    public TranslationResource(TranslationService service) {
        this.service = service;
    }

    @POST
    public TranslationDTO translate(@Valid TranslateRequest request) {
        return service.translate(request);
    }
}
