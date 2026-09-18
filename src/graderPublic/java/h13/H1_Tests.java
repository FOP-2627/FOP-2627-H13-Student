package h13;

import h13.files.FileUtils;
import h13.files.VirtualFile;
import h13.files.backend.FileBackend;
import h13.files.backend.VirtualFileBackend;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.mockito.exceptions.base.MockitoAssertionError;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.stream.Stream;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.*;

@TestForSubmission
public class H1_Tests {

    private static final String[] FILES = new String[] {
        "/text/chars.txt",
        "/text/lorem_ipsum.txt",
        "/text/pangram.txt",
        "/text/README.md"
    };

    public static class FileProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(FILES).map(Arguments::of);
        }
    }

    // H13.1.1

    @Test
    public void testReadFile_opensInputStream() throws FileNotFoundException {
        FileBackend fileBackend = Mockito.mock();
        Mockito.when(fileBackend.openInputStream(Mockito.anyString()))
            .thenReturn(InputStream.nullInputStream());

        call(() -> FileUtils.readFile(fileBackend, ""), emptyContext(), r ->
            "An unexpected exception occurred while invoking readFile(FileBackend, String)");
        try {
            Mockito.verify(fileBackend).openInputStream(Mockito.anyString());
        } catch (MockitoAssertionError e) {
            fail(e, emptyContext(), r -> "readFile(FileBackend, String) did not call FileBackend.openInputStream(String)");
        }
    }

    @ParameterizedTest
    @ArgumentsSource(FileProvider.class)
    public void testReadFile_readsAllBytes(String path) throws IOException {
        String expected;
        try (InputStream is = getClass().getResourceAsStream(path)) {
            expected = new String(is.readAllBytes());
        }
        VirtualFileBackend fileBackend = new VirtualFileBackend();
        VirtualFileBackend.addFile(path, new VirtualFile(expected.getBytes()));

        Context context = contextBuilder()
            .add("path", path)
            .build();
        String actual = callObject(() -> FileUtils.readFile(fileBackend, path), context, r ->
            "An unexpected exception occurred while invoking readFile(FileBackend, String)");
        assertEquals(expected, actual, context, r -> "The returned string does not equal the expected one");
    }

    @Test
    public void testReadFile_exception() throws FileNotFoundException {
        FileBackend fileBackend = Mockito.mock();
        Mockito.when(fileBackend.openInputStream(Mockito.anyString()))
            .thenThrow(FileNotFoundException.class);

        String actual = callObject(() -> FileUtils.readFile(fileBackend, ""), emptyContext(), r ->
            "An unexpected exception occurred while invoking readFile(FileBackend, String)");
        assertNull(actual, emptyContext(), r -> "readFile(FileBackend, String) did not return null when an exception was thrown");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testReadFile_closesStream(boolean throwException) throws IOException {
        FileBackend fileBackend = Mockito.mock();
        InputStream inputStream = Mockito.spy(InputStream.nullInputStream());
        Mockito.when(fileBackend.openInputStream(Mockito.anyString()))
            .thenReturn(inputStream);
        if (throwException) {
            Mockito.when(inputStream.read())
                .thenThrow(IOException.class);
        }

        Context context = contextBuilder()
            .add("exception was thrown", throwException)
            .build();
        call(() -> FileUtils.readFile(fileBackend, ""), context, r ->
            "An unexpected exception occurred while invoking readFile(FileBackend, String)");
        try {
            Mockito.verify(inputStream, Mockito.atLeastOnce()).close();
        } catch (MockitoAssertionError e) {
            fail(e, context, r -> "The input stream was not closed");
        }
    }

    // H13.1.2

    @Test
    public void testWriteFile_opensOutputStream() throws FileNotFoundException {
        FileBackend fileBackend = Mockito.mock();
        Mockito.when(fileBackend.openOutputStream(Mockito.anyString()))
            .thenReturn(OutputStream.nullOutputStream());

        call(() -> FileUtils.writeFile(fileBackend, "", ""), emptyContext(), r ->
            "An unexpected exception occurred while invoking writeFile(FileBackend, String, String)");
        try {
            Mockito.verify(fileBackend).openOutputStream(Mockito.anyString());
        } catch (MockitoAssertionError e) {
            fail(e, emptyContext(), r -> "writeFile(FileBackend, String, String) did not call FileBackend.openOutputStream(String)");
        }
    }

    @ParameterizedTest
    @ArgumentsSource(FileProvider.class)
    public void testWriteFile_writesAllBytes(String path) throws IOException {
        String expected;
        try (InputStream is = getClass().getResourceAsStream(path)) {
            expected = new String(is.readAllBytes());
        }
        VirtualFileBackend fileBackend = new VirtualFileBackend();
        VirtualFileBackend.addFile(path, new VirtualFile(new byte[0]));

        Context context = contextBuilder()
            .add("path", path)
            .add("content", "contents of " + path)
            .build();
        boolean actual = callObject(() -> FileUtils.writeFile(fileBackend, path, expected), context, r ->
            "An unexpected exception occurred while invoking writeFile(FileBackend, String, String)");
        assertTrue(actual, context, r ->
            "writeFile(FileBackend, String, String) did not return true after successfully writing the file");

        byte[] expectedBytes = expected.getBytes();
        byte[] writtenBytes = VirtualFileBackend.getFile(path).getContent();
        assertEquals(expectedBytes.length, writtenBytes.length, context, r ->
            "The written file does not contain the expected number of bytes");
        for (int i = 0; i < writtenBytes.length; i++) {
            final int finalI = i;
            assertEquals(expectedBytes[i], writtenBytes[i], context, r ->
                "The written file does not contain the expected content at index " + finalI);
        }
    }

    @Test
    public void testWriteFile_exception() throws FileNotFoundException {
        FileBackend fileBackend = Mockito.mock();
        Mockito.when(fileBackend.openOutputStream(Mockito.anyString()))
            .thenThrow(FileNotFoundException.class);

        boolean actual = callObject(() -> FileUtils.writeFile(fileBackend, "", ""), emptyContext(), r ->
            "An unexpected exception occurred while invoking writeFile(FileBackend, String, String)");
        assertFalse(actual, emptyContext(), r ->
            "writeFile(FileBackend, String, String) did not return false when an exception was thrown");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteFile_closesStream(boolean throwException) throws IOException {
        FileBackend fileBackend = Mockito.mock();
        OutputStream outputStream = Mockito.spy(OutputStream.nullOutputStream());
        Mockito.when(fileBackend.openOutputStream(Mockito.anyString()))
            .thenReturn(outputStream);
        if (throwException) {
            Mockito.doThrow(IOException.class)
                .when(outputStream)
                .write(Mockito.any());
        }

        Context context = contextBuilder()
            .add("exception was thrown", throwException)
            .build();
        call(() -> FileUtils.writeFile(fileBackend, "", ""), context, r ->
            "An unexpected exception occurred while invoking writeFile(FileBackend, String, String)");
        try {
            Mockito.verify(outputStream, Mockito.atLeastOnce()).close();
        } catch (MockitoAssertionError e) {
            fail(e, context, r -> "The output stream was not closed");
        }
    }
}
