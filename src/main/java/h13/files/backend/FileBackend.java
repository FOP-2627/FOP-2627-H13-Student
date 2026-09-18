package h13.files.backend;

import h13.SuggestionProvider;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * A backend for handling file operations using {@link InputStream InputStreams} and {@link OutputStream OutputStreams}.
 */
@DoNotTouch
public interface FileBackend extends SuggestionProvider {

    /**
     * Opens an {@link InputStream} for the given file.
     *
     * @param fileName the name of the file to open
     * @return the input stream for the file
     * @throws FileNotFoundException if the file is not found
     */
    InputStream openInputStream(String fileName) throws FileNotFoundException;

    /**
     * Opens an {@link OutputStream} for the given file.
     *
     * @param fileName the name of the file to open
     * @return the output stream for the file
     * @throws FileNotFoundException if the file is not found
     */
    OutputStream openOutputStream(String fileName) throws FileNotFoundException;
}
