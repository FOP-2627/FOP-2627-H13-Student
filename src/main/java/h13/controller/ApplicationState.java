package h13.controller;

import h13.controller.dialog.Dialog;
import h13.controller.dialog.DialogController;
import h13.controller.window.Window;
import h13.files.backend.FileBackend;
import h13.files.backend.VirtualFileBackend;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.Stack;
import java.util.function.Consumer;

@DoNotTouch
public final class ApplicationState {

    private static ApplicationState instance;

    private FileBackend fileBackend;
    private final Stack<Window> windowStack = new Stack<>();
    private Dialog activeDialog = null;

    private ApplicationState() {}

    public static ApplicationState getInstance() {
        if (instance == null) {
            instance = new ApplicationState();
            instance.setActiveWindow(Window.MENU);
            instance.setFileBackend(new VirtualFileBackend());
        }
        return instance;
    }

    public FileBackend getFileBackend() {
        return fileBackend;
    }

    public void setFileBackend(FileBackend fileBackend) {
        this.fileBackend = fileBackend;
    }

    public Window getActiveWindow() {
        return windowStack.peek();
    }

    public void setActiveWindow(Window activeWindow) {
        windowStack.push(activeWindow);
    }

    public void returnToPreviousWindow() {
        if (windowStack.size() > 1) {
            windowStack.pop();
        }
    }

    public Controller getActiveController() {
        return (activeDialog != null ? activeDialog.getController() : getActiveWindow().getController());
    }

    public void showDialog(Dialog dialog, Consumer<DialogController> callback, boolean reset) {
        showDialog(dialog, callback, controller -> controller.getTextInputState().clear(), reset);
    }

    public void showDialog(Dialog dialog, Consumer<DialogController> positiveCallback, Consumer<DialogController> negativeCallback, boolean reset) {
        activeDialog = dialog;
        DialogController dialogController = dialog.getController();
        dialogController.setPositiveCallback(controller -> {
            positiveCallback.accept(controller);
            if (reset) {
                resetDialog();
            }
        });
        dialogController.setNegativeCallback(controller -> {
            negativeCallback.accept(controller);
            if (reset) {
                resetDialog();
            }
        });
    }

    public void resetDialog() {
        activeDialog = null;
    }
}
