package org.acme.catalog.user.application;

import org.acme.catalog.user.application.dto.UserDTO;
import org.acme.catalog.user.application.dto.usecases.CreateUserRequest;
import org.acme.catalog.user.infrastructure.mapper.UserMapper;
import org.acme.catalog.user.infrastructure.persistence.UserEntity;
import org.acme.catalog.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Test unitaire : le repository est simule, donc pas de base de donnees. */
class UserServiceTest {

    private static final String ID = "123456789012345678";

    private UserRepository repository;
    private UserService service;

    @BeforeEach
    void setup() {
        repository = mock(UserRepository.class);
        service = new UserService(repository, new UserMapper());
    }

    @Test
    void createPersistsTheUser() {
        when(repository.existsByDiscordId(ID)).thenReturn(false);

        UserDTO result = service.create(
                new CreateUserRequest(ID, "judy", "Judy"));

        assertEquals(ID, result.discordId());
        verify(repository).persist(any(UserEntity.class));
    }

    @Test
    void createRefusesADuplicate() {
        when(repository.existsByDiscordId(ID)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.create(
                new CreateUserRequest(ID, "judy", "Judy")));
        verify(repository, never()).persist(any(UserEntity.class));
    }

    @Test
    void findFailsWhenTheUserIsUnknown() {
        when(repository.findByDiscordId(ID)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.findByDiscordId(ID));
    }
}
