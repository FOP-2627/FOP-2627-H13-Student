package h13.controller.window;

import dev.tamboui.tui.Renderer;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextAreaState;
import h13.controller.EditorController;
import h13.files.FileUtils;
import h13.views.window.TextEditorView;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public class TextEditorController extends EditorController {

    private final TextAreaState textAreaState;
    private final TextEditorView view;

    public TextEditorController() {
        super();

        this.textAreaState = new TextAreaState();
        this.view = new TextEditorView(() -> " %s%s ".formatted(title, modified ? " (modified)" : ""), textAreaState, buttons);
    }

    @Override
    protected void clear() {
        title = DEFAULT_TITLE;
        textAreaState.clear();
        modified = false;
    }

    @Override
    protected void openFile(String fileName) {
        String content = FileUtils.readFile(state.getFileBackend(), fileName);
        if (content != null) {
            title = fileName;
            modified = false;
            textAreaState.setText(content);
        }
    }

    @Override
    protected void saveFile(String fileName) {
        boolean success = FileUtils.writeFile(state.getFileBackend(), fileName, textAreaState.text());
        if (success) {
            title = fileName;
            modified = false;
        }
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            // Content modification
            case KeyEvent k when k.modifiers().isEmpty() && k.code() == KeyCode.CHAR -> {
                textAreaState.insert(k.string());
                modified = true;
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.ENTER -> {
                textAreaState.insert('\n');
                modified = true;
                yield true;
            }
            case KeyEvent k when k.isDeleteBackward() -> {
                textAreaState.deleteBackward();
                modified = true;
                yield true;
            }
            case KeyEvent k when k.isDeleteForward() -> {
                textAreaState.deleteForward();
                modified = true;
                yield true;
            }

            // Navigation
            case KeyEvent k when k.isUp() -> {
                textAreaState.moveCursorUp();
                yield true;
            }
            case KeyEvent k when k.isRight() -> {
                textAreaState.moveCursorRight();
                yield true;
            }
            case KeyEvent k when k.isDown() -> {
                textAreaState.moveCursorDown();
                yield true;
            }
            case KeyEvent k when k.isLeft() -> {
                textAreaState.moveCursorLeft();
                yield true;
            }
            case KeyEvent k when k.isHome() -> {
                textAreaState.moveCursorToLineStart();
                yield true;
            }
            case KeyEvent k when k.isEnd() -> {
                textAreaState.moveCursorToLineEnd();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.code() == KeyCode.HOME -> {
                textAreaState.moveCursorToStart();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.code() == KeyCode.END -> {
                textAreaState.moveCursorToEnd();
                yield true;
            }

            default -> super.handle(event, runner);
        };
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
