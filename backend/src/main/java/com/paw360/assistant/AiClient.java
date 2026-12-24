package com.paw360.assistant;

import java.util.List;

/** Any AI that can answer. The rest of the app does not know that it is Gemini, so changing it is easy. */
public interface AiClient {

    record Turn(boolean fromUser, String text) {
    }

    record Answer(String text, boolean urgent) {
    }

    /** Thrown when there is no answer: no key, no internet, or the free limit is used up. */
    class NoAnswerException extends RuntimeException {

        public NoAnswerException(String message) {
            super(message);
        }
    }

    /** The photo is a JPEG that belongs to the last question, or null. */
    Answer answer(String instructions, List<Turn> conversation, byte[] photo);
}
