package h13.files;

import h13.Settings;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

/**
 * Supported delimiters
 */
@DoNotTouch
public enum Delimiter {
    COMMA(',', ".csv"),
    PIPE('|', ".psv"),
    SEMICOLON(';', ".ssv"),
    TAB('\t', ".tsv");

    private final char delimiter;
    private final String extension;

    Delimiter(char delimiter, String extension) {
        this.delimiter = delimiter;
        this.extension = extension;
    }

    /**
     * Returns the char used for delimiting entries.
     *
     * @return the char used for delimiting entries
     */
    public char getDelimiterChar() {
        return delimiter;
    }

    /**
     * Returns the usual extension for this delimiter.
     *
     * @return the usual extension for this delimiter
     */
    public String getExtension() {
        return extension;
    }

    /**
     * Returns the default delimiter.
     *
     * @return the default delimiter
     */
    public static Delimiter getDefault() {
        return Settings.DEFAULT_DELIMITER;
    }

    /**
     * Attempts to find a matching delimiter for the given file name.
     * Uses the default delimiter as fallback.
     *
     * @param fileName the file name
     * @return a matching delimiter if found, else the default delimiter
     */
    public static Delimiter getDelimiterForFileName(String fileName) {
        for (Delimiter d : Delimiter.values()) {
            if (fileName.toLowerCase().endsWith(d.getExtension())) {
                return d;
            }
        }
        return getDefault();
    }
}
