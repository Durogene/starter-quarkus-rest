package org.acme.catalog.translation.infrastructure.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.acme.catalog.translation.application.dto.usecases.TranslateRequest;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Client REST du microservice ia-service.
 * On ecrit seulement l'interface : Quarkus genere le code des appels HTTP.
 * L'adresse vient de quarkus.rest-client.ia-service.url.
 */
@RegisterRestClient(configKey = "ia-service")
@Path("/api/v1/ia")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IaClient {

    @POST
    @Path("/translate")
    IaTranslation translate(TranslateRequest request);

    /** JSON renvoye par ia-service. */
    record IaTranslation(String text) {
    }
}
