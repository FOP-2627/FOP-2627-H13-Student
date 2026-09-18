package h13.controller;

import dev.tamboui.tui.EventHandler;
import dev.tamboui.tui.Renderer;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@DoNotTouch
public abstract class Controller implements EventHandler {

    protected final ApplicationState state;
    protected final List<Button> buttons;

    protected Controller() {
        this(new ArrayList<>());
    }

    protected Controller(List<Button> buttons) {
        this.state = ApplicationState.getInstance();
        this.buttons = new ArrayList<>(buttons);
    }

    protected void addButton(Button button) {
        buttons.add(button);
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('C') -> {
                state.returnToPreviousWindow();
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.isCharIgnoreCase('Q') -> {
                runner.quit();
                yield true;
            }
            case MouseEvent m when m.isClick() -> {
                Optional<Button> clickedButton = buttons.stream()
                    .filter(b -> b.getArea().contains(m.x(), m.y()))
                    .findFirst();
                clickedButton.ifPresent(b -> b.click(event, runner));
                yield clickedButton.isPresent();
            }
            default -> false;
        };
    }

    public abstract Renderer getRenderer();
}
