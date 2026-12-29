
package org.acme.catalog.channel.domain;

import java.time.LocalDateTime;

/** Objet metier en Java pur, sans dependance technique. */
public record Channel(
        String discordId,
        String guildDiscordId,
        String name,
        String type,
        LocalDateTime createdAt
) {
    public static Channel of(
            String discordId,
            String guildDiscordId,
            String name,
            String type,
            LocalDateTime createdAt
    ) {
        return new Channel(
                discordId,
                guildDiscordId,
                name,
                type,
                createdAt
        );
    }
}
