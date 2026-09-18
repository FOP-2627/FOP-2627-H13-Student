package h13.views;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.widget.Widget;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.paragraph.Paragraph;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.function.BiConsumer;

@DoNotTouch
public class Button implements Widget {

    private final Widget delegate;
    private final String text;
    private final BiConsumer<Event, TuiRunner> onClick;

    private Rect area;

    public Button(String buttonText, BiConsumer<Event, TuiRunner> onClick) {
        this.delegate = Paragraph.builder()
            .text(buttonText)
            .centered()
            .block(Block.builder()
                .borders(Borders.ALL)
                .borderColor(Color.GRAY)
                .build())
            .build();
        this.text = buttonText;
        this.onClick = onClick;
    }

    public String text() {
        return text;
    }

    public Rect getArea() {
        return area;
    }

    public void click(Event event, TuiRunner tuiRunner) {
        onClick.accept(event, tuiRunner);
    }

    public Constraint length() {
        return Constraint.length(text.length() + 4);
    }

    @Override
    public void render(Rect area, Buffer buffer) {
        this.area = area;
        delegate.render(area, buffer);
    }

    @Override
    public String toString() {
        return "Button{text='%s'}".formatted(text);
    }
}
