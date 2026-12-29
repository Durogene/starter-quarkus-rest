package org.acme.discord.infrastructure;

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

import org.acme.discord.application.CommandService;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Optional;

/**
 * Fait le lien avec Discord : il ecoute, puis delegue a CommandService.
 */
@ApplicationScoped
public class DiscordBot {

    private static final Logger LOG = LoggerFactory.getLogger(DiscordBot.class);

    @ConfigProperty(name = "discord.token")
    Optional<String> token;

    @ConfigProperty(name = "discord.welcome-role-id")
    String welcomeRoleId;

    private final CommandService commandService;

    private volatile GatewayDiscordClient gateway;

    public DiscordBot(CommandService commandService) {
        this.commandService = commandService;
    }

    void onStart(@Observes StartupEvent event) {
        if (!isEnabled()) {
            LOG.warn("Bot Discord desactive : DISCORD_TOKEN est absent");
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
            // Le service reste allume, mais /q/health/ready passe a DOWN
            LOG.error("Connexion a Discord impossible", e);
        }

        if (gateway != null) {
            listenToMessages();
            listenToNewMembers();
            LOG.info("Bot Manager connecte a Discord");
        }
    }

    void onStop(@Observes ShutdownEvent event) {
        if (gateway != null) {
            gateway.logout().block();
        }
    }

    public boolean isEnabled() {
        return token.filter(t -> !t.isBlank()).isPresent();
    }

    public boolean isConnected() {
        return gateway != null;
    }

    private void listenToMessages() {
        gateway.on(MessageCreateEvent.class)
                .filter(this::isFromHuman)
                .flatMap(this::answer)
                .subscribe();
    }

    private Mono<Void> answer(MessageCreateEvent event) {
        String message = event.getMessage().getContent();

        // Les appels REST sont bloquants : on les sort du thread de Discord4J
        return Mono.fromCallable(() -> commandService.answer(message))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(error -> {
                    LOG.error("Erreur pendant une commande", error);
                    return Mono.just(Optional.of("Une erreur est survenue, reessayez plus tard."));
                })
                .flatMap(answer -> Mono.justOrEmpty(answer))
                .flatMap(text -> event.getMessage().getChannel()
                        .flatMap(channel -> channel.createMessage(text)))
                .then()
                .onErrorResume(error -> {
                    LOG.error("Reponse Discord impossible", error);
                    return Mono.empty();
                });
    }

    /** Nouveau membre : enregistrement en base, puis attribution du role. */
    private void listenToNewMembers() {
        gateway.on(MemberJoinEvent.class)
                .flatMap(this::welcome)
                .subscribe();
    }

    private Mono<Void> welcome(MemberJoinEvent event) {
        var member = event.getMember();

        return Mono.fromRunnable(() -> commandService.registerMember(
                        member.getId().asString(),
                        member.getUsername(),
                        member.getDisplayName()))
                .subscribeOn(Schedulers.boundedElastic())
                .then(member.addRole(Snowflake.of(welcomeRoleId)))
                .onErrorResume(error -> {
                    LOG.error("Erreur pour le membre {}", member.getUsername(), error);
                    return Mono.empty();
                });
    }

    private boolean isFromHuman(MessageCreateEvent event) {
        return !event.getMessage()
                .getAuthor()
                .map(user -> user.isBot())
                .orElse(false);
    }
}
