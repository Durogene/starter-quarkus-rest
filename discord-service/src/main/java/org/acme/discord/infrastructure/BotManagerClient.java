package org.acme.discord.infrastructure;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Client REST de l'application principale.
 * On ecrit l'interface, Quarkus genere les appels HTTP.
 */
@RegisterRestClient(configKey = "bot-manager")
@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface BotManagerClient {

    @POST
    @Path("/users")
    void createUser(NewUser user);

    @POST
    @Path("/translations")
    Translation translate(TranslationRequest request);

    record NewUser(String discordId, String username, String displayName) {
    }

    record TranslationRequest(String text, String targetLanguage) {
    }

    record Translation(String text, boolean fallback) {
    }
}
