package h13.controller.dialog;

import dev.tamboui.tui.Renderer;
import h13.views.Button;
import h13.views.dialog.TextInputDialog;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.List;

@DoNotTouch
public class EditCellDialogController extends DialogController {

    private final Renderer view;

    public EditCellDialogController() {
        super();
        addButton(new Button("Set", (event, runner) -> positiveCallback.accept(this)));
        addButton(new Button("Cancel", (event, runner) -> negativeCallback.accept(this)));
        this.view = new TextInputDialog("Set cell content",
            textInputState,
            buttons,
            prefix -> List.of());
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
