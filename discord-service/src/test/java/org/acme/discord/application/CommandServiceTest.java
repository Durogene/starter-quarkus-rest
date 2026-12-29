package org.acme.discord.application;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.acme.discord.infrastructure.BotManagerClient;
import org.acme.discord.infrastructure.BotManagerClient.Translation;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests unitaires : ni Discord, ni application principale. */
class CommandServiceTest {

    private final BotManagerClient client = mock(BotManagerClient.class);
    private final CommandService service = new CommandService(client);

    @Test
    void answersToPing() {
        assertEquals(Optional.of("Pong!"), service.answer("!ping"));
    }

    @Test
    void ignoresNormalMessages() {
        assertTrue(service.answer("ping").isEmpty());
        verifyNoInteractions(client);
    }

    @Test
    void translatesWithTheMainApplication() {
        when(client.translate(any())).thenReturn(new Translation("Hello", false));

        assertEquals(Optional.of("Hello"), service.answer("!traduire Bonjour"));
    }

    @Test
    void aKnownMemberIsNotAnError() {
        Response conflict = mock(Response.class);
        when(conflict.getStatus()).thenReturn(409);
        WebApplicationException error = mock(WebApplicationException.class);
        when(error.getResponse()).thenReturn(conflict);
        doThrow(error).when(client).createUser(any());

        assertDoesNotThrow(() -> service.registerMember(
                "123456789012345678", "judy", "Judy"));
    }
}
