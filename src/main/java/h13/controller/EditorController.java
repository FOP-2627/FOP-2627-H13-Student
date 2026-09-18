package h13.controller;

import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;
import h13.controller.dialog.Dialog;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public abstract class EditorController extends Controller {

    protected static final String DEFAULT_TITLE = "<untitled>";

    protected String title;
    protected boolean modified;

    public EditorController() {
        super();
        this.title = DEFAULT_TITLE;
        this.modified = false;

        addButton(new Button("← Back", (event, runner) -> state.returnToPreviousWindow()));
        addButton(new Button("New", (event, runner) -> newBuffer()));
        addButton(new Button("Open", (event, runner) -> openDialog()));
        addButton(new Button("Save", (event, runner) -> saveDialog()));
    }

    protected abstract void clear();

    protected abstract void openFile(String fileName);

    protected abstract void saveFile(String fileName);

    protected void updateDialogPath(Dialog dialog) {
        TextInputState textInputState = dialog.getController().getTextInputState();
        if (!title.equals(DEFAULT_TITLE)) {
            textInputState.setText(title);
        } else {
            textInputState.clear();
        }
    }

    protected void newBuffer() {
        if (modified) {
            updateDialogPath(Dialog.SAVE_CHANGES);
            state.showDialog(Dialog.SAVE_CHANGES,
                controller -> saveFile(controller.getTextInputState().text()),
                controller -> {
                    clear();
                },
                true);
        } else {
            clear();
        }
    }

    protected void openDialog() {
        if (modified) {
            updateDialogPath(Dialog.SAVE_CHANGES);
            state.showDialog(Dialog.SAVE_CHANGES,
                controller -> {
                    saveFile(controller.getTextInputState().text());
                    state.resetDialog();
                },
                controller -> {
                    updateDialogPath(Dialog.OPEN_FILE);
                    state.showDialog(Dialog.OPEN_FILE, c -> openFile(c.getTextInputState().text()), true);
                },
                false
            );
        } else {
            updateDialogPath(Dialog.OPEN_FILE);
            state.showDialog(Dialog.OPEN_FILE, controller -> openFile(controller.getTextInputState().text()), true);
        }
    }

    protected void saveDialog() {
        updateDialogPath(Dialog.SAVE_FILE);
        state.showDialog(Dialog.SAVE_FILE, controller -> saveFile(controller.getTextInputState().text()), true);
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('Q') -> {
                if (modified) {
                    updateDialogPath(Dialog.SAVE_CHANGES);
                    state.showDialog(Dialog.SAVE_CHANGES,
                        controller -> {
                            saveFile(controller.getTextInputState().text());
                            super.handle(event, runner);
                        },
                        controller -> super.handle(event, runner),
                        true
                    );
                    yield true;
                } else {
                    yield super.handle(event, runner);
                }
            }
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('N') -> {
                newBuffer();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('O') -> {
                openDialog();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('S') -> {
                saveDialog();
                yield true;
            }

            default -> super.handle(event, runner);
        };
    }
}
