package org.acme.ia.application;

/** Contrat : CDI injecte la classe qui l'implemente. */
public interface Translator {

    String translate(String text, String targetLanguage);
}
