package org.acme.discord.application;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;

import org.acme.discord.infrastructure.BotManagerClient;
import org.acme.discord.infrastructure.BotManagerClient.NewUser;
import org.acme.discord.infrastructure.BotManagerClient.TranslationRequest;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.Optional;

/**
 * Decide quoi repondre. Cette classe ne connait pas Discord4J :
 * on peut donc la tester sans se connecter a Discord.
 */
@ApplicationScoped
public class CommandService {

    private static final String TRANSLATE_COMMAND = "!traduire ";
    private static final int MAX_TEXT_LENGTH = 1000;

    private final BotManagerClient botManager;

    public CommandService(@RestClient BotManagerClient botManager) {
        this.botManager = botManager;
    }

    /** Renvoie la reponse du bot, ou rien si le message n'est pas une commande. */
    public Optional<String> answer(String message) {
        if (message.equalsIgnoreCase("!ping")) {
            return Optional.of("Pong!");
        }
        if (message.startsWith(TRANSLATE_COMMAND)) {
            return Optional.of(translate(
                    message.substring(TRANSLATE_COMMAND.length()).trim()));
        }
        return Optional.empty();
    }

    private String translate(String text) {
        if (text.isEmpty() || text.length() > MAX_TEXT_LENGTH) {
            return "Utilisation : !traduire <texte de 1 a "
                    + MAX_TEXT_LENGTH + " caracteres>";
        }
        return botManager.translate(new TranslationRequest(text, "anglais")).text();
    }

    /** Enregistre un nouveau membre. S'il est deja connu (409), il n'y a rien a faire. */
    public void registerMember(String discordId, String username, String displayName) {
        try {
            botManager.createUser(new NewUser(discordId, username, displayName));
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() != 409) {
                throw e;
            }
        }
    }
}
