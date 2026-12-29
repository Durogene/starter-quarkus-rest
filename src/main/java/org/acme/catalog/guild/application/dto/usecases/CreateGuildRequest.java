
package org.acme.catalog.guild.application.dto.usecases;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.acme.catalog.validation.DiscordId;

public record CreateGuildRequest(

        @DiscordId
        String discordId,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 1000)
        String description
) {
}
