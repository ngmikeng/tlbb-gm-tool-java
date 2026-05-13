package com.tlbbgmtool.common;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Bridges MySQL string encoding.
 *
 * The game DB stores Chinese text in columns declared as latin1/ISO-8859-1,
 * but the actual bytes are GB18030-encoded.  Every string read from or written
 * to the DB must pass through this service.
 */
public class DbStringService {

    private static final Charset GB18030 = Charset.forName("GB18030");
    private static final Charset ISO = StandardCharsets.ISO_8859_1;

    private DbStringService() {}

    /**
     * Converts a raw DB string (ISO-8859-1 bytes re-interpreted as GB18030)
     * to a proper Java String for display.
     */
    public static String toDisplayString(String dbValue) {
        if (dbValue == null) return "";
        byte[] raw = dbValue.getBytes(ISO);
        return new String(raw, GB18030);
    }

    /**
     * Converts a display string back to the ISO-8859-1 representation of its
     * GB18030 bytes, ready for storage in MySQL.
     */
    public static String toDbString(String displayValue) {
        if (displayValue == null) return "";
        byte[] gb = displayValue.getBytes(GB18030);
        return new String(gb, ISO);
    }
}
