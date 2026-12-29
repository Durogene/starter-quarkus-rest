package org.acme.catalog.guild.application;

import org.acme.catalog.guild.application.dto.usecases.CreateGuildRequest;
import org.acme.catalog.guild.infrastructure.mapper.GuildMapper;
import org.acme.catalog.guild.infrastructure.persistence.GuildEntity;
import org.acme.catalog.guild.infrastructure.persistence.GuildRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GuildServiceTest {

    private static final String ID = "123456789012345678";

    private final GuildRepository repository = mock(GuildRepository.class);
    private final GuildService service = new GuildService(repository, new GuildMapper());
    private final CreateGuildRequest request =
            new CreateGuildRequest(ID, "Mon serveur", "Test");

    @Test
    void createPersistsTheGuild() {
        assertEquals(ID, service.create(request).discordId());
        verify(repository).persist(any(GuildEntity.class));
    }

    @Test
    void createRefusesADuplicate() {
        when(repository.existsByDiscordId(ID)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.create(request));
    }

    @Test
    void refusesAnInvalidPage() {
        assertThrows(IllegalArgumentException.class, () -> service.findAll(-1, 20, null));
    }
}
