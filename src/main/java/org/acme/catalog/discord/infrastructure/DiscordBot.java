package org.acme.catalog.discord.infrastructure;

import discord4j.common.util.Snowflake;
import discord4j.core.DiscordClientBuilder;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.guild.MemberJoinEvent;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.gateway.intent.Intent;
import discord4j.gateway.intent.IntentSet;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import org.acme.catalog.translation.application.TranslationService;
import org.acme.catalog.translation.application.dto.TranslationDTO;
import org.acme.catalog.translation.application.dto.usecases.TranslateRequest;
import org.acme.catalog.user.application.UserService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Optional;

/**
 * Fait le lien entre Discord et l'application.
 * Le bot ne contient pas de logique metier : il ecoute, puis delegue aux services.
 */
@ApplicationScoped
public class DiscordBot {

    private static final Logger LOG = LoggerFactory.getLogger(DiscordBot.class);
    private static final String TRANSLATE_COMMAND = "!traduire ";
    private static final int MAX_TEXT_LENGTH = 1000;

    @ConfigProperty(name = "discord.enabled", defaultValue = "true")
    boolean enabled;

    // Optional : une variable DISCORD_TOKEN absente ne bloque plus le demarrage
    @ConfigProperty(name = "discord.token")
    Optional<String> token;

    @ConfigProperty(name = "discord.welcome-role-id")
    String welcomeRoleId;

    private final UserService userService;
    private final TranslationService translationService;

    private volatile GatewayDiscordClient gateway;

    public DiscordBot(
            UserService userService,
            TranslationService translationService
    ) {
        this.userService = userService;
        this.translationService = translationService;
    }

    void onStart(@Observes StartupEvent event) {
        if (!isEnabled()) {
            LOG.warn("Bot Discord desactive (discord.enabled=false ou DISCORD_TOKEN absent)");
            return;
        }

        try {
            gateway = DiscordClientBuilder.create(token.get())
                    .build()
                    .gateway()
                    .setEnabledIntents(IntentSet.of(
                            Intent.GUILDS,
                            Intent.GUILD_MEMBERS,
                            Intent.GUILD_MESSAGES,
                            Intent.MESSAGE_CONTENT
                    ))
                    .login()
                    .block();
        } catch (RuntimeException e) {
            // L'API REST reste utilisable ; /q/health/ready passe a DOWN
            LOG.error("Connexion a Discord impossible", e);
            return;
        }

        if (gateway == null) {
            LOG.error("Connexion a Discord impossible");
            return;
        }

        listenToPing();
        listenToTranslate();
        listenToNewMembers();

        LOG.info("Bot Manager connecte a Discord");
    }

    void onStop(@Observes ShutdownEvent event) {
        if (gateway != null) {
            gateway.logout().block();
        }
    }

    public boolean isEnabled() {
        return enabled && token.filter(t -> !t.isBlank()).isPresent();
    }

    public boolean isConnected() {
        return gateway != null;
    }

    /** !ping -> Pong! */
    private void listenToPing() {
        gateway.on(MessageCreateEvent.class)
                .filter(this::isFromHuman)
                .filter(event -> event.getMessage()
                        .getContent()
                        .equalsIgnoreCase("!ping"))
                .flatMap(event -> reply(event, "Pong!"))
                .subscribe();
    }

    /** !traduire Bonjour -> demande la traduction au microservice d'IA */
    private void listenToTranslate() {
        gateway.on(MessageCreateEvent.class)
                .filter(this::isFromHuman)
                .filter(event -> event.getMessage()
                        .getContent()
                        .startsWith(TRANSLATE_COMMAND))
                .flatMap(this::translateAndReply)
                .subscribe();
    }

    private Mono<Void> translateAndReply(MessageCreateEvent event) {
        String text = event.getMessage()
                .getContent()
                .substring(TRANSLATE_COMMAND.length())
                .trim();

        if (text.isEmpty() || text.length() > MAX_TEXT_LENGTH) {
            return reply(event, "Utilisation : !traduire <texte de 1 a "
                    + MAX_TEXT_LENGTH + " caracteres>");
        }

        // L'appel REST est bloquant : on le sort du thread de Discord4J
        return Mono.fromCallable(() -> translationService.translate(
                        new TranslateRequest(text, "anglais")))
                .subscribeOn(Schedulers.boundedElastic())
                .map(TranslationDTO::text)
                .flatMap(answer -> reply(event, answer))
                .onErrorResume(error -> {
                    LOG.error("Erreur pendant la commande !traduire", error);
                    return Mono.empty();
                });
    }

    /** Nouveau membre -> enregistrement en base, puis attribution du role */
    private void listenToNewMembers() {
        gateway.on(MemberJoinEvent.class)
                .flatMap(event -> {
                    var member = event.getMember();

                    return Mono.fromRunnable(() ->
                                    userService.registerDiscordMember(
                                            member.getId().asString(),
                                            member.getUsername(),
                                            member.getDisplayName()
                                    ))
                            .subscribeOn(Schedulers.boundedElastic())
                            .then(member.addRole(Snowflake.of(welcomeRoleId)))
                            .doOnSuccess(ignored -> LOG.info(
                                    "Membre enregistre et role attribue : {}",
                                    member.getUsername()))
                            .onErrorResume(error -> {
                                LOG.error("Erreur pour le membre {}",
                                        member.getUsername(), error);
                                return Mono.empty();
                            });
                })
                .subscribe();
    }

    private boolean isFromHuman(MessageCreateEvent event) {
        return !event.getMessage()
                .getAuthor()
                .map(user -> user.isBot())
                .orElse(false);
    }

    private Mono<Void> reply(MessageCreateEvent event, String text) {
        return event.getMessage()
                .getChannel()
                .flatMap(channel -> channel.createMessage(text))
                .then()
                .onErrorResume(error -> {
                    LOG.error("Reponse Discord impossible", error);
                    return Mono.empty();
                });
    }
}
