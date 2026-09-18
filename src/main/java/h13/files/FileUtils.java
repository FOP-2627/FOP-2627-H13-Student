package h13.files;

import h13.TableData;
import h13.files.backend.FileBackend;
import org.tudalgo.algoutils.student.annotation.StudentImplementationRequired;

public final class FileUtils {

    // Do not instantiate
    private FileUtils() {}

    /**
     * Reads the entire content of a file.
     *
     * @param fileBackend the file backend to use
     * @param path        the path to the file
     * @return the content of the file or null if an error occurred
     */
    @StudentImplementationRequired("H13.1.1")
    public static String readFile(FileBackend fileBackend, String path) {
        // TODO: H13.1.1
        return org.tudalgo.algoutils.student.Student.crash("H13.1.1 - Remove if implemented");
    }

    /**
     * Writes the given content to a file.
     *
     * @param fileBackend the file backend to use
     * @param path        the path to the file
     * @param content     the content to write
     * @return true if the operation was successful, false otherwise
     */
    @StudentImplementationRequired("H13.1.2")
    public static boolean writeFile(FileBackend fileBackend, String path, String content) {
        // TODO: H13.1.2
        return org.tudalgo.algoutils.student.Student.crash("H13.1.2 - Remove if implemented");
    }

    /**
     * Detects the delimiter used in the given line.
     *
     * @param line the line to analyze
     * @return the detected delimiter
     */
    @StudentImplementationRequired("H13.2.1")
    public static Delimiter detectDelimiter(String line) {
        // TODO: H13.2.1
        return org.tudalgo.algoutils.student.Student.crash("H13.2.1 - Remove if implemented");
    }

    /**
     * Decodes a line by splitting it using the given delimiter.
     *
     * @param line      the line to decode
     * @param delimiter the delimiter to use
     * @return the decoded string array
     */
    @StudentImplementationRequired("H13.2.2")
    public static String[] decodeLine(String line, Delimiter delimiter) {
        // TODO: H13.2.2
        return org.tudalgo.algoutils.student.Student.crash("H13.2.2 - Remove if implemented");
    }

    /**
     * Reads a table from a DSV file.
     *
     * @param fileBackend the file backend to use
     * @param path        the path to the file
     * @return the table data or null if an error occurred
     */
    @StudentImplementationRequired("H13.2.3")
    public static TableData readTable(FileBackend fileBackend, String path) {
        // TODO: H13.2.3
        return org.tudalgo.algoutils.student.Student.crash("H13.2.3 - Remove if implemented");
    }

    /**
     * Writes the given table to a DSV file.
     *
     * @param fileBackend the file backend to use
     * @param path        the path to the file
     * @param delimiter   the delimiter to use
     * @param tableData   the table data to write
     * @return true if the operation was successful, false otherwise
     */
    @StudentImplementationRequired("H13.2.4")
    public static boolean writeTable(FileBackend fileBackend, String path, Delimiter delimiter, TableData tableData) {
        // TODO: H13.2.4
        return org.tudalgo.algoutils.student.Student.crash("H13.2.4 - Remove if implemented");
    }
}
