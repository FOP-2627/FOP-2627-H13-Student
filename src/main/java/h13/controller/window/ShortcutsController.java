package h13.controller.window;

import dev.tamboui.tui.Renderer;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyEvent;
import h13.controller.Controller;
import h13.views.Button;
import h13.views.window.ShortcutsView;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

@DoNotTouch
public class ShortcutsController extends Controller {

    private int offset;
    private final ShortcutsView view;

    public ShortcutsController() {
        super();
        addButton(new Button("← Back", (event, runner) -> state.returnToPreviousWindow()));
        this.offset = 0;
        this.view = new ShortcutsView(() -> offset, buttons);
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        if (event instanceof KeyEvent k && k.isUp()) {
            offset = Math.max(0, offset - 1);
            return true;
        } else if (event instanceof KeyEvent k && k.isDown()) {
            offset++;
            return true;
        } else {
            return super.handle(event, runner);
        }
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
