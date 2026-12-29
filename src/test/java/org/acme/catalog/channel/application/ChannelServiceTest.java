package org.acme.catalog.channel.application;

import org.acme.catalog.guild.infrastructure.persistence.GuildRepository;
import org.acme.catalog.channel.application.dto.usecases.CreateChannelRequest;
import org.acme.catalog.channel.infrastructure.mapper.ChannelMapper;
import org.acme.catalog.channel.infrastructure.persistence.ChannelEntity;
import org.acme.catalog.channel.infrastructure.persistence.ChannelRepository;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ChannelServiceTest {

    private static final String ID = "223456789012345678";
    private static final String GUILD_ID = "123456789012345678";

    private final ChannelRepository repository = mock(ChannelRepository.class);
    private final GuildRepository guildRepository = mock(GuildRepository.class);
    private final ChannelService service =
            new ChannelService(repository, new ChannelMapper(), guildRepository);
    private final CreateChannelRequest request =
            new CreateChannelRequest(ID, GUILD_ID, "general", "TEXT");

    @Test
    void createPersistsWhenTheGuildExists() {
        when(guildRepository.existsByDiscordId(GUILD_ID)).thenReturn(true);

        assertEquals(ID, service.create(request).discordId());
        verify(repository).persist(any(ChannelEntity.class));
    }

    @Test
    void createFailsWhenTheGuildIsUnknown() {
        assertThrows(NoSuchElementException.class, () -> service.create(request));
    }

    @Test
    void createRefusesADuplicate() {
        when(repository.existsByDiscordId(ID)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.create(request));
    }
}
