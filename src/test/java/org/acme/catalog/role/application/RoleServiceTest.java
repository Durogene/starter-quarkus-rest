package org.acme.catalog.role.application;

import org.acme.catalog.guild.infrastructure.persistence.GuildRepository;
import org.acme.catalog.role.application.dto.usecases.CreateRoleRequest;
import org.acme.catalog.role.infrastructure.mapper.RoleMapper;
import org.acme.catalog.role.infrastructure.persistence.RoleEntity;
import org.acme.catalog.role.infrastructure.persistence.RoleRepository;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RoleServiceTest {

    private static final String ID = "223456789012345678";
    private static final String GUILD_ID = "123456789012345678";

    private final RoleRepository repository = mock(RoleRepository.class);
    private final GuildRepository guildRepository = mock(GuildRepository.class);
    private final RoleService service =
            new RoleService(repository, new RoleMapper(), guildRepository);
    private final CreateRoleRequest request =
            new CreateRoleRequest(ID, GUILD_ID, "Moderateur");

    @Test
    void createPersistsWhenTheGuildExists() {
        when(guildRepository.existsByDiscordId(GUILD_ID)).thenReturn(true);

        assertEquals(ID, service.create(request).discordId());
        verify(repository).persist(any(RoleEntity.class));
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
