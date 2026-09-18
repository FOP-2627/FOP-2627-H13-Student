package h13.controller.dialog;

import dev.tamboui.tui.Renderer;
import h13.views.Button;
import h13.views.dialog.TextInputDialog;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public class OpenFileDialogController extends DialogController {

    private final TextInputDialog view;

    public OpenFileDialogController() {
        super();
        addButton(new Button("Open", (event, runner) -> positiveCallback.accept(this)));
        addButton(new Button("Cancel", (event, runner) -> negativeCallback.accept(this)));
        this.view = new TextInputDialog("Open File", textInputState, buttons, state.getFileBackend());
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
