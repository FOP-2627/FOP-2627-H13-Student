package h13;

import h13.files.Delimiter;
import org.sourcegrade.jagr.api.rubric.Criterion;
import org.sourcegrade.jagr.api.rubric.JUnitTestRef;
import org.sourcegrade.jagr.api.rubric.Rubric;
import org.sourcegrade.jagr.api.rubric.RubricProvider;

import static org.tudalgo.algoutils.tutor.general.jagr.RubricUtils.criterion;
import static org.tudalgo.algoutils.tutor.general.jagr.RubricUtils.graderPrivateOnly;

public class H13_RubricProviderPublic implements RubricProvider {

    private static final Criterion H13_1_1 = Criterion.builder()
        .shortDescription("H13.1.1 | Textdateien einlesen")
        .addChildCriteria(
            criterion("[[[readFile(FileBackend, String)]]] öffnet den InputStream korrekt.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testReadFile_opensInputStream"))),
            criterion("[[[readFile(FileBackend, String)]]] liest alle Bytes des InputStreams und gibt diese als einzelnen String zurück.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testReadFile_readsAllBytes", String.class))),
            criterion("[[[readFile(FileBackend, String)]]] gibt [[[null]]] zurück, falls eine IOException auftritt.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testReadFile_exception"))),
            criterion("[[[readFile(FileBackend, String)]]] schließt den InputStream wieder, egal ob eine Exception aufgetreten ist oder nicht.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testReadFile_closesStream", boolean.class)))
        )
        .build();

    private static final Criterion H13_1_2 = Criterion.builder()
        .shortDescription("H13.1.2 | Textdateien schreiben")
        .addChildCriteria(
            criterion("[[[writeFile(FileBackend, String, String)]]] öffnet den OutputStream korrekt.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testWriteFile_opensOutputStream"))),
            criterion("[[[writeFile(FileBackend, String, String)]]] schreibt den übergebenen String in den OutputStream und gibt bei Erfolg [[[true]]] zurück.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testWriteFile_writesAllBytes", String.class))),
            criterion("[[[writeFile(FileBackend, String, String)]]] gibt [[[false]]] zurück, falls eine IOException auftritt.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testWriteFile_exception"))),
            criterion("[[[writeFile(FileBackend, String, String)]]] schließt den OutputStream wieder, egal ob eine Exception aufgetreten ist oder nicht.",
                JUnitTestRef.ofMethod(() -> H1_Tests.class.getDeclaredMethod("testWriteFile_closesStream", boolean.class)))
        )
        .build();

    private static final Criterion H13_1 = Criterion.builder()
        .shortDescription("H13.1 | Textdateien")
        .addChildCriteria(H13_1_1, H13_1_2)
        .build();

    private static final Criterion H13_2_1 = Criterion.builder()
        .shortDescription("H13.2.1 | Trennzeichen erkennen")
        .addChildCriteria(
            criterion("[[[detectDelimiter(String)]]] gibt das korrekte Trennzeichen für einfache Fälle zurück.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DetectDelimiterTests.class.getDeclaredMethod("testSimple", String.class, Delimiter.class))),
            criterion("[[[detectDelimiter(String)]]] gibt das korrekte Trennzeichen zurück, falls mehrere Trennzeichen in der Zeichenkette vorkommen.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DetectDelimiterTests.class.getDeclaredMethod("testFirstMatch", String.class, Delimiter.class))),
            criterion("[[[detectDelimiter(String)]]] gibt das korrekte Trennzeichen zurück, auch wenn Trennzeichen Teil eines Eintrags sind.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DetectDelimiterTests.class.getDeclaredMethod("testInEntry", String.class, Delimiter.class))),
            criterion("[[[detectDelimiter(String)]]] gibt das default-Trennzeichen zurück, wenn kein gültiges Trennzeichen gefunden wurde.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DetectDelimiterTests.class.getDeclaredMethod("testDefault", String.class, Delimiter.class)))
        )
        .build();

    private static final Criterion H13_2_2 = Criterion.builder()
        .shortDescription("H13.2.2 | Zeilen parsen")
        .addChildCriteria(
            criterion("[[[decodeLine(String, Delimiter)]]] gibt für einfache Fälle ein Array mit den korrekten Werten zurück.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DecodeLineTests.class.getDeclaredMethod("testSimple", String.class, Delimiter.class, String[].class))),
            criterion("[[[decodeLine(String, Delimiter)]]] gibt ein Array mit den korrekten Werten zurück, falls ein Eintrag Anführungszeichen enthält.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DecodeLineTests.class.getDeclaredMethod("testWithQuotationMarks", String.class, Delimiter.class, String[].class))),
            criterion("[[[decodeLine(String, Delimiter)]]] gibt ein Array mit den korrekten Werten zurück, falls ein Eintrag Trennzeichen enthält.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DecodeLineTests.class.getDeclaredMethod("testWithDelimiters", String.class, Delimiter.class, String[].class))),
            criterion("[[[decodeLine(String, Delimiter)]]] gibt ein Array mit den korrekten Werten zurück, falls ein Eintrag sowohl Anführungszeichen als auch Trennzeichen enthält.",
                JUnitTestRef.ofMethod(() -> H2_Tests.DecodeLineTests.class.getDeclaredMethod("testWithBoth", String.class, Delimiter.class, String[].class)))
        )
        .build();

    private static final Criterion H13_2_3 = Criterion.builder()
        .shortDescription("H13.2.3 | DSV-Dateien einlesen")
        .addChildCriteria(
            privateGraderOnly("[[[readTable(FileBackend, String)]]] öffnet den InputStream korrekt."),
            privateGraderOnly("[[[readTable(FileBackend, String)]]] gibt [[[null]]] zurück, falls die Datei leer ist oder eine IOException auftritt."),
            privateGraderOnly("[[[readTable(FileBackend, String)]]] überspringt leere Zeilen und solche die nur aus Whitespace (z.B. Leerzeichen) bestehen."),
            privateGraderOnly("[[[readTable(FileBackend, String)]]] liest alle Bytes des InputStreams und gibt ein TableData-Objekt zurück."),
            privateGraderOnly("Das von [[[readTable(FileBackend, String)]]] zurückgegebene TableData-Objekt hat die korrekte Anzahl an Zeilen und Spalten."),
            privateGraderOnly("Der Header des von [[[readTable(FileBackend, String)]]] zurückgegebenen TableData-Objekts ist korrekt."),
            privateGraderOnly("Die restlichen Daten des von [[[readTable(FileBackend, String)]]] zurückgegebenen TableData-Objekts sind korrekt."),
            privateGraderOnly("[[[readTable(FileBackend, String)]]] schließt den InputStream wieder, egal ob eine Exception aufgetreten ist oder nicht.")
        )
        .build();

    private static final Criterion H13_2_4 = Criterion.builder()
        .shortDescription("H13.2.4 | DSV-Dateien schreiben")
        .addChildCriteria(
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] öffnet den OutputStream korrekt."),
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] schreibt die korrekte Anzahl an Zeilen in die Datei."),
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] schreibt zuerst den Header und dann alle Zeilen in der richtigen Reihenfolge in den OutputStream."),
            privateGraderOnly("Die Spalten der von [[[writeTable(FileBackend, String, Delimiter, TableData)]]] geschriebenen Zeilen benutzen das korrekte Trennzeichen und " +
                "haben den selben Inhalt wie die jeweilige Zelle im TableData-Objekt (auch leere Strings)."),
            privateGraderOnly("Die von [[[writeTable(FileBackend, String, Delimiter, TableData)]]] geschriebenen Zellen sind mit Anführungszeichen umrahmt, wenn das Trennzeichen Teil der Zelle ist."),
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] kodiert Anführungszeichen, die Teil einer Zelle sind, korrekt."),
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] gibt [[[false]]] zurück, falls eine IOException auftritt, ansonsten [[[true]]]."),
            privateGraderOnly("[[[writeTable(FileBackend, String, Delimiter, TableData)]]] schließt den OutputStream wieder, egal ob eine Exception aufgetreten ist oder nicht.")
        )
        .build();

    private static final Criterion H13_2 = Criterion.builder()
        .shortDescription("H13.2 | DSV-Dateien")
        .addChildCriteria(H13_2_1, H13_2_2, H13_2_3, H13_2_4)
        .build();

    @Override
    public Rubric getRubric() {
        return Rubric.builder()
            .title("H13 | FOPEdit")
            .addChildCriteria(H13_1, H13_2)
            .build();
    }

    private static Criterion privateGraderOnly(String description) {
        return Criterion.builder()
            .shortDescription(description)
            .minPoints(0)
            .maxPoints(1)
            .grader(graderPrivateOnly())
            .build();
    }
}
