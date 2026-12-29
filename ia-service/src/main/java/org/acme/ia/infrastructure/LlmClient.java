package org.acme.ia.infrastructure;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

/** Client REST d'une API au format OpenAI. */
@RegisterRestClient(configKey = "llm")
@Path("/chat/completions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface LlmClient {

    @POST
    ChatResponse chat(
            @HeaderParam("Authorization") String authorization,
            ChatRequest request
    );

    record Message(String role, String content) {
    }

    record ChatRequest(String model, List<Message> messages) {
    }

    record Choice(Message message) {
    }

    record ChatResponse(List<Choice> choices) {
    }
}
