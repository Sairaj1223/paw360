package com.paw360.common;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Finds the real type of a file from its first bytes. A file name proves nothing:
 * anyone can rename "virus.exe" to "report.pdf".
 */
public final class FileTypeChecker {

    private static final byte[] PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private FileTypeChecker() {
    }

    public static Optional<String> findType(byte[] content) {
        if (startsWith(content, PDF)) return Optional.of("application/pdf");
        if (startsWith(content, JPEG)) return Optional.of("image/jpeg");
        if (startsWith(content, PNG)) return Optional.of("image/png");
        return Optional.empty();
    }

    private static boolean startsWith(byte[] content, byte[] start) {
        return content.length >= start.length
                && Arrays.equals(content, 0, start.length, start, 0, start.length);
    }
}
