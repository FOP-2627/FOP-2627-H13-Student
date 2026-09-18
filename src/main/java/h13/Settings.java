package h13;

import h13.files.Delimiter;

public final class Settings {

    public static final Delimiter DEFAULT_DELIMITER = Delimiter.COMMA;

    public static final String[] RESOURCE_FILES = new String[] {
        "/text/chars.txt",
        "/text/lorem_ipsum.txt",
        "/text/pangram.txt",
        "/text/README.md",
        "/table/delimiters_galore.csv",
        "/table/not_a_csv.ssv",
        "/table/not_a_csv_header_only.ssv",
        "/table/quotation_marks.psv",
        "/table/regular.csv",
    };

    // Do not instantiate
    private Settings() {}
}
