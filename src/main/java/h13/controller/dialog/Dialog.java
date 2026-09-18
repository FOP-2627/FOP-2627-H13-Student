package h13.controller.dialog;

import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public enum Dialog {
    OPEN_FILE(new OpenFileDialogController()),
    SAVE_FILE(new SaveFileDialogController()),
    SAVE_CHANGES(new SaveChangesDialogController()),

    EDIT_CELL(new EditCellDialogController());

    private final DialogController controller;

    Dialog(DialogController controller) {
        this.controller = controller;
    }

    public DialogController getController() {
        return controller;
    }
}
