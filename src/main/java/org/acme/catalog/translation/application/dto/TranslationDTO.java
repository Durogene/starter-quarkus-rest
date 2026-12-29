package org.acme.catalog.translation.application.dto;

/**
 * @param text     texte traduit, ou message de secours
 * @param fallback true si le microservice d'IA n'a pas repondu
 */
public record TranslationDTO(
        String text,
        boolean fallback
) {
}
