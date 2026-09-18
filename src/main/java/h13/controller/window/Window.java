package h13.controller.window;

import h13.controller.Controller;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public enum Window {
    MENU(new MenuController()),
    TEXT_EDITOR(new TextEditorController()),
    TABLE_EDITOR(new TableEditorController()),
    SHORTCUTS(new ShortcutsController());

    private final Controller controller;

    Window(Controller controller) {
        this.controller = controller;
    }

    public Controller getController() {
        return controller;
    }
}
