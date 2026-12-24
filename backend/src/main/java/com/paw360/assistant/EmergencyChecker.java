package com.paw360.assistant;

import java.util.List;
import java.util.Locale;

/**
 * Looks for clear emergency words in a question. The AI checks for emergencies too, but this
 * simple list still works when the AI is busy, wrong or switched off. It may warn too often.
 */
final class EmergencyChecker {

    static final String ADVICE = """
            This could be an emergency. Contact a vet or an animal hospital now, and tell them what happened. \
            Don't wait for an answer here, and don't give any medicine unless a vet tells you to.""";

    private static final List<String> SIGNS = List.of(
            "not breathing", "can't breathe", "cant breathe", "cannot breathe", "trouble breathing",
            "difficulty breathing", "struggling to breathe", "choking", "blue gums", "pale gums",
            "seizure", "convulsion", "having fits", "unconscious", "not responding", "unresponsive", "collapsed",
            "can't stand", "cant stand", "cannot stand", "poison", "toxic", "antifreeze", "ate chocolate",
            "eaten chocolate", "eating chocolate", "xylitol", "hit by", "run over", "snake", "electric shock",
            "electrocuted", "drowned", "heatstroke", "heat stroke", "heavy bleeding", "bleeding a lot",
            "won't stop bleeding", "wont stop bleeding", "vomiting blood", "blood in vomit", "swollen belly",
            "bloated belly", "can't pee", "cant pee", "cannot pee", "unable to pee", "can't urinate", "cannot urinate");

    private EmergencyChecker() {
    }

    static boolean looksUrgent(String question) {
        String text = question.toLowerCase(Locale.ROOT).replace('\u2019', '\'');
        return SIGNS.stream().anyMatch(text::contains);
    }
}
