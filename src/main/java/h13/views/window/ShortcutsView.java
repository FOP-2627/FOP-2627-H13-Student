package h13.views.window;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.layout.Rect;
import dev.tamboui.terminal.Frame;
import dev.tamboui.tui.Renderer;
import dev.tamboui.widgets.paragraph.Paragraph;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

@DoNotTouch
public class ShortcutsView implements Renderer {

    private final Supplier<Integer> offset;
    private final List<Button> toolbarButtons;

    public ShortcutsView(Supplier<Integer> offset, List<Button> toolbarButtons) {
        this.offset = offset;
        this.toolbarButtons = toolbarButtons;
    }

    @Override
    public void render(Frame frame) {
        String textContent = """
            Global
             - Ctrl + Q: Quit
             - Ctrl + C: Back to menu / Cancel

            Text / Table Editor
             - Ctrl + N: New buffer / entry
             - Ctrl + O: Open file
             - Ctrl + S: Save file

            Table Editor
             - Enter / E: Edit selected cell
             - R / Shift + R: Insert row below / above selected cell
             - C / Shift + C: Insert column after / before selected cell
             - D: Remove selected row
             - Shift + D: Remove selected column

            Dialogs
             - Enter: Confirm
             - Ctrl + D: Discard changes
            """.stripIndent();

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
        int lineCount = textContent.split("\n").length;
        Paragraph paragraph = Paragraph.builder()
            .text(textContent)
            .scroll(Math.min(lineCount - content.height(), offset.get()))
            .build();
        paragraph.render(content, frame.buffer());

        Iterator<Rect> toolbarIterator = toolbarLayoutRects.iterator();
        for (Button button : toolbarButtons) {
            button.render(toolbarIterator.next(), frame.buffer());
        }
    }
}
