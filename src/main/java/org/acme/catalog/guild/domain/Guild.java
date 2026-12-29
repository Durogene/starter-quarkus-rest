package org.acme.catalog.guild.domain;

import java.time.LocalDateTime;

/** Objet metier en Java pur, sans dependance technique. */
public record Guild(
        String discordId,
        String name,
        String description,
        LocalDateTime createdAt
) {
    public static Guild of(
            String discordId,
            String name,
            String description,
            LocalDateTime createdAt
    ) {
        return new Guild(
                discordId,
                name,
                description,
                createdAt
        );
    }
}