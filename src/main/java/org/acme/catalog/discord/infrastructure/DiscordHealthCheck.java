package org.acme.catalog.discord.infrastructure;

import jakarta.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/**
 * Ajoute l'etat du bot a /q/health/ready.
 * La base de donnees est deja verifiee automatiquement par Quarkus.
 */
@Readiness
@ApplicationScoped
public class DiscordHealthCheck implements HealthCheck {

    private final DiscordBot bot;

    public DiscordHealthCheck(DiscordBot bot) {
        this.bot = bot;
    }

    @Override
    public HealthCheckResponse call() {
        // Un bot volontairement desactive n'est pas une panne
        boolean ok = !bot.isEnabled() || bot.isConnected();

        return HealthCheckResponse.named("Connexion Discord")
                .status(ok)
                .withData("enabled", bot.isEnabled())
                .build();
    }
}
