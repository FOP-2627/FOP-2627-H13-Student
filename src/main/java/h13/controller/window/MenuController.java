package h13.controller.window;

import dev.tamboui.tui.Renderer;
import h13.controller.Controller;
import h13.views.Button;
import h13.views.window.MenuView;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public class MenuController extends Controller {

    private final MenuView view;

    public MenuController() {
        super();
        addButton(new Button("Text Editor", (event, runner) -> state.setActiveWindow(Window.TEXT_EDITOR)));
        addButton(new Button("Table Editor", (event, runner) -> state.setActiveWindow(Window.TABLE_EDITOR)));
        addButton(new Button("Shortcuts", (event, runner) -> state.setActiveWindow(Window.SHORTCUTS)));
        addButton(new Button("Quit", (event, runner) -> runner.quit()));
        this.view = new MenuView(buttons);
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
