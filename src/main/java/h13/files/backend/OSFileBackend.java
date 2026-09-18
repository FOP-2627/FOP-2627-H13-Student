package h13.files.backend;

import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

/**
 * An implementation of {@link FileBackend} operating on actual, physical files.
 */
@DoNotTouch
public class OSFileBackend implements FileBackend {

    @Override
    public InputStream openInputStream(String fileName) throws FileNotFoundException {
        return new FileInputStream(fileName);
    }

    @Override
    public OutputStream openOutputStream(String fileName) throws FileNotFoundException {
        return new FileOutputStream(fileName);
    }

    @Override
    public List<String> getSuggestions(String prefix) {
        String basePath = prefix.substring(0, Math.max(prefix.lastIndexOf(File.separator), 0));
        File baseDir = new File(basePath.isEmpty() ? "." : basePath);
        File[] files = baseDir.listFiles();
        return Arrays.stream(files == null ? new File[0] : files)
            .map(file -> "%s%s".formatted(file.getPath().replaceFirst("^\\.[/\\\\]", ""), file.isDirectory() ? File.separator : ""))
            .filter(name -> name.startsWith(prefix))
            .sorted()
            .toList();
    }
}
