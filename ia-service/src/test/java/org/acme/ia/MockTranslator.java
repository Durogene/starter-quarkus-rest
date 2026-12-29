package org.acme.ia;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import org.acme.ia.application.Translator;

/**
 * Bean alternatif : pendant les tests, CDI l'injecte a la place de LlmTranslator.
 * Aucun appel au LLM, donc des tests gratuits, rapides et previsibles.
 */
@Alternative
@Priority(1)
@ApplicationScoped
public class MockTranslator implements Translator {

    @Override
    public String translate(String text, String targetLanguage) {
        return "[" + targetLanguage + "] " + text;
    }
}
