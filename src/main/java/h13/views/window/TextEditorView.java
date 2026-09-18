package h13.views.window;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.layout.Rect;
import dev.tamboui.terminal.Frame;
import dev.tamboui.tui.Renderer;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.block.Title;
import dev.tamboui.widgets.input.TextArea;
import dev.tamboui.widgets.input.TextAreaState;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

@DoNotTouch
public class TextEditorView implements Renderer {

    private final Supplier<String> title;
    private final TextAreaState textAreaState;
    private final List<Button> toolbarButtons;

    public TextEditorView(Supplier<String> title, TextAreaState textAreaState, List<Button> toolbarButtons) {
        this.title = title;
        this.textAreaState = textAreaState;
        this.toolbarButtons = toolbarButtons;
    }

    @Override
    public void render(Frame frame) {
        TextArea textArea = TextArea.builder()
            .showLineNumbers(true)
            .block(Block.builder()
                .title(Title.from(title.get()).centered().ellipsisMiddle())
                .borders(Borders.ALL)
                .build())
            .build();

        Layout mainLayout = Layout.vertical()
            .constraints(
                Constraint.fill(),
                Constraint.length(3)
            );
        Layout toolbarLayout = Layout.horizontal()
            .constraints(toolbarButtons.stream()
                .map(button -> Constraint.length(button.text().length() + 4))
                .toArray(Constraint[]::new));
        List<Rect> mainLayoutRects = mainLayout.split(frame.area());
        List<Rect> toolbarLayoutRects = toolbarLayout.split(mainLayoutRects.get(1));

        Rect content = mainLayoutRects.get(0);
        textArea.renderWithCursor(content, frame.buffer(), textAreaState, frame);

        Iterator<Rect> toolbarIterator = toolbarLayoutRects.iterator();
        for (Button button : toolbarButtons) {
            button.render(toolbarIterator.next(), frame.buffer());
        }
    }
}
