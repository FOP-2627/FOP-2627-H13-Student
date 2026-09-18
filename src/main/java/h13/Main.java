package h13;

import dev.tamboui.tui.TuiConfig;
import dev.tamboui.tui.TuiRunner;
import h13.controller.ApplicationState;
import h13.files.VirtualFile;
import h13.files.backend.VirtualFileBackend;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.io.InputStream;

/**
 * Main entry point in executing the program.
 */
@DoNotTouch
public class Main {

    /**
     * Main entry point in executing the program.
     *
     * @param args program arguments, currently ignored
     */
    public static void main(String[] args) throws Exception {
        for (String fileName : Settings.RESOURCE_FILES) {
            try (InputStream inputStream = Main.class.getResourceAsStream(fileName)) {
                if (inputStream == null) continue;
                VirtualFileBackend.addFile(fileName, new VirtualFile(inputStream.readAllBytes()));
            }
        }
        ApplicationState applicationState = ApplicationState.getInstance();

        try (TuiRunner tui = TuiRunner.create(TuiConfig.builder().mouseCapture(true).build())) {
            tui.run(
                (event, runner) -> applicationState.getActiveController().handle(event, runner),
                frame -> applicationState.getActiveController().getRenderer().render(frame)
            );
        }
    }
}
