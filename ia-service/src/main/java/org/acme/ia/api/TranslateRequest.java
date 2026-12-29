package org.acme.ia.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TranslateRequest(

        @NotBlank
        @Size(max = 1000)
        String text,

        @NotBlank
        @Size(max = 30)
        String targetLanguage
) {
}
