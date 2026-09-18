package h13.controller.dialog;

import dev.tamboui.tui.Renderer;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyEvent;
import h13.views.Button;
import h13.views.dialog.TextInputDialog;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public class SaveChangesDialogController extends DialogController {

    private final TextInputDialog view;

    public SaveChangesDialogController() {
        super();
        addButton(new Button("Save", (event, runner) -> positiveCallback.accept(this)));
        addButton(new Button("Discard", (event, runner) -> negativeCallback.accept(this)));
        addButton(new Button("Cancel", (event, runner) -> state.resetDialog()));
        this.view = new TextInputDialog("Save Changes",
            "You have unsaved changes. Do you want to save them?",
            textInputState,
            buttons,
            state.getFileBackend());
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            case KeyEvent k when k.isCtrlC() -> {
                state.resetDialog();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('D') -> {
                negativeCallback.accept(this);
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
