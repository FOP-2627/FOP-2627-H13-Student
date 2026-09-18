package h13.views.window;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Rect;
import dev.tamboui.terminal.Frame;
import dev.tamboui.tui.Renderer;
import h13.views.Button;
import h13.views.dialog.DialogLayout;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.Iterator;
import java.util.List;

@DoNotTouch
public class MenuView implements Renderer {

    private final List<Button> buttons;

    public MenuView(List<Button> buttons) {
        this.buttons = buttons;
    }

    @Override
    public void render(Frame frame) {
        DialogLayout mainLayout = DialogLayout.newInstance(
            buttons.stream()
                .map(button -> Constraint.length(3))
                .toArray(Constraint[]::new)
        );
        List<Rect> mainLayoutRects = mainLayout.split(frame.area());

        Iterator<Rect> rectIterator = mainLayoutRects.iterator();
        for (Button button : buttons) {
            button.render(rectIterator.next(), frame.buffer());
        }
    }
}
