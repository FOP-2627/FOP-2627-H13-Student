package h13.files.backend;

import h13.files.VirtualFile;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An implementation of {@link FileBackend} operating on virtual files.
 */
@DoNotTouch
public class VirtualFileBackend implements FileBackend {

    private static final Map<String, VirtualFile> FILES = new HashMap<>();

    public static void addFile(String fileName, VirtualFile virtualFile) {
        FILES.put(fileName, virtualFile);
    }

    public static VirtualFile getFile(String fileName) {
        return FILES.get(fileName);
    }

    @Override
    public InputStream openInputStream(String fileName) throws FileNotFoundException {
        VirtualFile file = getFile(fileName);
        if (file == null) {
            throw new FileNotFoundException("Virtual file '%s' not found. You may need to add or create it first.".formatted(fileName));
        } else {
            return file.getInputStream();
        }
    }

    @Override
    public OutputStream openOutputStream(String fileName) {
        return FILES.computeIfAbsent(fileName, s -> new VirtualFile()).getOutputStream();
    }

    @Override
    public List<String> getSuggestions(String prefix) {
        return FILES.keySet()
            .stream()
            .filter(key -> key.startsWith(prefix))
            .sorted()
            .toList();
    }
}
