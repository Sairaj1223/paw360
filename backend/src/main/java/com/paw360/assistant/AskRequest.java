package com.paw360.assistant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The photo is optional: a small JPEG, written as Base64 text. */
public record AskRequest(
        @NotBlank @Size(max = 1000) String question,
        @Size(max = MAX_PHOTO_TEXT) String photo) {

    /** A 2 MB photo becomes about 2.8 million letters when it is written as Base64 text. */
    static final int MAX_PHOTO_TEXT = 2_800_000;
}
