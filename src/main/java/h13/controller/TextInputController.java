package h13.controller;

import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public abstract class TextInputController extends Controller {

    protected final TextInputState textInputState;

    public TextInputController() {
        super();
        this.textInputState = new TextInputState();
    }

    public TextInputState getTextInputState() {
        return textInputState;
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            // Content modification
            case KeyEvent k when k.modifiers().isEmpty() && k.code() == KeyCode.CHAR -> {
                textInputState.insert(k.string());
                yield true;
            }
            case KeyEvent k when k.isDeleteBackward() -> {
                textInputState.deleteBackward();
                yield true;
            }
            case KeyEvent k when k.isDeleteForward() -> {
                textInputState.deleteForward();
                yield true;
            }

            // Navigation
            case KeyEvent k when k.isRight() -> {
                textInputState.moveCursorRight();
                yield true;
            }
            case KeyEvent k when k.isLeft() -> {
                textInputState.moveCursorLeft();
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.HOME -> {
                textInputState.moveCursorToStart();
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.END -> {
                textInputState.moveCursorToEnd();
                yield true;
            }

            default -> super.handle(event, runner);
        };
    }
}
