
package org.acme.catalog.role.application.dto.usecases;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.acme.catalog.validation.DiscordId;

public record CreateRoleRequest(

        @DiscordId
        String discordId,

        @DiscordId
        String guildDiscordId,

        @NotBlank
        @Size(max = 100)
        String name
) {
}
