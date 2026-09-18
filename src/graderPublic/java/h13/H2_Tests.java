package h13;

import h13.files.Delimiter;
import h13.files.FileUtils;
import h13.files.VirtualFile;
import h13.files.backend.FileBackend;
import h13.files.backend.VirtualFileBackend;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.exceptions.base.MockitoAssertionError;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Assertions2;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import org.tudalgo.algoutils.tutor.general.assertions.expected.ExpectedObject;

import java.io.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.*;

@TestForSubmission
public class H2_Tests {

    private static final String[] FILES = new String[] {
        "/table/delimiters_galore.csv",
        "/table/not_a_csv.ssv",
        "/table/not_a_csv_header_only.ssv",
        "/table/quotation_marks.psv",
        "/table/regular.csv"
    };

    public static class FileProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(FILES).map(Arguments::of);
        }
    }

    @Nested
    @Tag("H13.2.1")
    public class DetectDelimiterTests {
        public enum TestCase {
            SIMPLE, FIRST_MATCH, IN_ENTRY, DEFAULT
        }
        public static final Map<TestCase, List<Arguments>> TEST_CASES = Map.of(
            TestCase.SIMPLE, List.of(
                Arguments.of("hello,world", Delimiter.COMMA),
                Arguments.of("hello|world", Delimiter.PIPE),
                Arguments.of("hello;world", Delimiter.SEMICOLON),
                Arguments.of("hello\tworld", Delimiter.TAB)
            ),
            TestCase.FIRST_MATCH, List.of(
                Arguments.of("entry1,entry2;stillEntry2|notEntry3", Delimiter.COMMA),
                Arguments.of("entry1|entry2;stillEntry2,notEntry3", Delimiter.PIPE),
                Arguments.of("entry1;entry2,stillEntry2\tnotEntry3", Delimiter.SEMICOLON),
                Arguments.of("entry1\tentry2;stillEntry2,notEntry3", Delimiter.TAB)
            ),
            TestCase.IN_ENTRY, List.of(
                Arguments.of("\"entry1;stillEntry1\",entry2,entry3", Delimiter.COMMA),
                Arguments.of("\"entry1\tstillEntry1\"|entry2|entry3", Delimiter.PIPE),
                Arguments.of("\"entry1,stillEntry1\";entry2;entry3", Delimiter.SEMICOLON),
                Arguments.of("\"entry1|stillEntry1\"\tentry2\tentry3", Delimiter.TAB)
            ),
            TestCase.DEFAULT, List.of(
                Arguments.of("", Delimiter.getDefault()),
                Arguments.of("\"entry1;stillEntry1\"", Delimiter.getDefault())
            )
        );

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:SIMPLE")
        public void testSimple(String sample, Delimiter expected) {
            testDetectDelimiter(sample, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:FIRST_MATCH")
        public void testFirstMatch(String sample, Delimiter expected) {
            testDetectDelimiter(sample, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:IN_ENTRY")
        public void testInEntry(String sample, Delimiter expected) {
            testDetectDelimiter(sample, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:DEFAULT")
        public void testDefault(String sample, Delimiter expected) {
            testDetectDelimiter(sample, expected);
        }

        private void testDetectDelimiter(String sample, Delimiter expected) {
            Context context = contextBuilder()
                .add("line", sample)
                .build();
            Delimiter actual = callObject(() -> FileUtils.detectDelimiter(sample), context, r ->
                "An unexpected exception occurred while invoking FileUtils.detectDelimiter(String)");
            assertEquals(expected, actual, context, r -> "FileUtils.detectDelimiter(String) did not return the correct delimiter");
        }

        public static class TestCaseProvider implements ArgumentsProvider {
            @Override
            public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
                TestCase testCase = context.getTags()
                    .stream()
                    .filter(tag -> tag.startsWith("TestCase:"))
                    .findFirst()
                    .map(tag -> TestCase.valueOf(tag.substring(9)))
                    .orElseThrow();
                return TEST_CASES.get(testCase).stream();
            }
        }
    }

    @Nested
    @Tag("H13.2.2")
    public class DecodeLineTests {
        public enum TestCase {
            SIMPLE, WITH_QUOTATION_MARKS, WITH_DELIMITERS, WITH_BOTH
        }
        public static final Map<TestCase, List<Arguments>> TEST_CASES = Map.of(
            TestCase.SIMPLE, List.of(
                Arguments.of("hello,world", Delimiter.COMMA, new String[] {"hello", "world"}),
                Arguments.of("hello|world", Delimiter.PIPE, new String[] {"hello", "world"}),
                Arguments.of("hello;world", Delimiter.SEMICOLON, new String[] {"hello", "world"}),
                Arguments.of("hello\tworld", Delimiter.TAB, new String[] {"hello", "world"})
            ),
            TestCase.WITH_QUOTATION_MARKS, List.of(
                Arguments.of("\"\"\"hello\"\"\",world", Delimiter.COMMA, new String[] {"\"hello\"", "world"}),
                Arguments.of("\"\"\"hello\"\"\"|world", Delimiter.PIPE, new String[] {"\"hello\"", "world"}),
                Arguments.of("\"\"\"hello\"\"\";world", Delimiter.SEMICOLON, new String[] {"\"hello\"", "world"}),
                Arguments.of("\"\"\"hello\"\"\"\tworld", Delimiter.TAB, new String[] {"\"hello\"", "world"})
            ),
            TestCase.WITH_DELIMITERS, List.of(
                Arguments.of("\"entry1,stillEntry1\",entry2,entry3", Delimiter.COMMA, new String[] {"entry1,stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"entry1|stillEntry1\"|entry2|entry3", Delimiter.PIPE, new String[] {"entry1|stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"entry1;stillEntry1\";entry2;entry3", Delimiter.SEMICOLON, new String[] {"entry1;stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"entry1\tstillEntry1\"\tentry2\tentry3", Delimiter.TAB, new String[] {"entry1\tstillEntry1", "entry2", "entry3"})
            ),
            TestCase.WITH_BOTH, List.of(
                Arguments.of("\"\"\"entry1\"\",stillEntry1\",entry2,entry3", Delimiter.COMMA, new String[] {"\"entry1\",stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"\"\"entry1\"\"|stillEntry1\"|entry2|entry3", Delimiter.PIPE, new String[] {"\"entry1\"|stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"\"\"entry1\"\";stillEntry1\";entry2;entry3", Delimiter.SEMICOLON, new String[] {"\"entry1\";stillEntry1", "entry2", "entry3"}),
                Arguments.of("\"\"\"entry1\"\"\tstillEntry1\"\tentry2\tentry3", Delimiter.TAB, new String[] {"\"entry1\"\tstillEntry1", "entry2", "entry3"})
            )
        );

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:SIMPLE")
        public void testSimple(String line, Delimiter delimiter, String[] expected) {
            testDecodeLine(line, delimiter, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:WITH_QUOTATION_MARKS")
        public void testWithQuotationMarks(String line, Delimiter delimiter, String[] expected) {
            testDecodeLine(line, delimiter, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:WITH_DELIMITERS")
        public void testWithDelimiters(String line, Delimiter delimiter, String[] expected) {
            testDecodeLine(line, delimiter, expected);
        }

        @ParameterizedTest
        @ArgumentsSource(TestCaseProvider.class)
        @Tag("TestCase:WITH_BOTH")
        public void testWithBoth(String line, Delimiter delimiter, String[] expected) {
            testDecodeLine(line, delimiter, expected);
        }

        private void testDecodeLine(String line, Delimiter delimiter, String[] expected) {
            Context context = contextBuilder()
                .add("line", line)
                .add("delimiter", delimiter)
                .build();
            String[] actual = callObject(() -> FileUtils.decodeLine(line, delimiter), context, r ->
                "An unexpected exception occurred while invoking FileUtils.decodeLine(String, Delimiter)");
            assertArrayEquals(expected, actual, context, r -> "FileUtils.decodeLine(String, Delimiter) did not return the correct entries");
        }

        public static class TestCaseProvider implements ArgumentsProvider {
            @Override
            public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
                TestCase testCase = context.getTags()
                    .stream()
                    .filter(tag -> tag.startsWith("TestCase:"))
                    .findFirst()
                    .map(tag -> TestCase.valueOf(tag.substring(9)))
                    .orElseThrow();
                return TEST_CASES.get(testCase).stream();
            }
        }
    }
}
