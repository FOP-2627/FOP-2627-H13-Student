package h13.controller.dialog;

import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;
import h13.controller.TextInputController;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.List;
import java.util.function.Consumer;

@DoNotTouch
public abstract class DialogController extends TextInputController {

    protected Consumer<DialogController> positiveCallback;
    protected Consumer<DialogController> negativeCallback;

    protected DialogController() {
        super();
    }

    public void setPositiveCallback(Consumer<DialogController> callback) {
        this.positiveCallback = callback;
    }

    public void setNegativeCallback(Consumer<DialogController> callback) {
        this.negativeCallback = callback;
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            case KeyEvent k when k.code() == KeyCode.TAB -> {
                List<String> suggestions = state.getFileBackend().getSuggestions(textInputState.text());
                if (!suggestions.isEmpty()) {
                    textInputState.setText(suggestions.getFirst());
                    textInputState.moveCursorToEnd();
                }
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.ENTER -> {
                positiveCallback.accept(this);
                yield true;
            }
            case KeyEvent k when k.isCtrlC() -> {
                negativeCallback.accept(this);
                yield true;
            }
            default -> super.handle(event, runner);
        };
    }
}
