package h13.views.dialog;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Flex;
import dev.tamboui.layout.Layout;
import dev.tamboui.layout.Padding;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.Frame;
import dev.tamboui.text.Text;
import dev.tamboui.tui.Renderer;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.input.TextInput;
import dev.tamboui.widgets.input.TextInputState;
import dev.tamboui.widgets.paragraph.Paragraph;
import h13.SuggestionProvider;
import h13.controller.ApplicationState;
import h13.files.backend.FileBackend;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;

@DoNotTouch
public class TextInputDialog implements Renderer {

    private final String title;
    private final String text;
    private final TextInputState textInputState;
    private final List<Button> toolbarButtons;
    private final SuggestionProvider suggestionProvider;

    public TextInputDialog(String title, TextInputState textInputState, List<Button> toolbarButtons, SuggestionProvider suggestionProvider) {
        this(title, null, textInputState, toolbarButtons, suggestionProvider);
    }

    public TextInputDialog(String title, String text, TextInputState textInputState, List<Button> toolbarButtons, SuggestionProvider suggestionProvider) {
        this.title = title;
        this.text = text;
        this.textInputState = textInputState;
        this.toolbarButtons = toolbarButtons;
        this.suggestionProvider = suggestionProvider;
    }

    @Override
    public void render(Frame frame) {
        Block title = Block.builder()
            .title(" %s ".formatted(this.title))
            .borders(EnumSet.of(Borders.TOP, Borders.LEFT, Borders.RIGHT))
            .build();

        TextInput textInput = TextInput.builder()
            .block(Block.builder()
                .borders(EnumSet.of(Borders.LEFT, Borders.RIGHT))
                .padding(Padding.horizontal(1))
                .style(Style.create().notUnderlined())
                .build())
            .style(Style.create().underlined())
            .build();

        List<String> suggestionsList = suggestionProvider.getSuggestions(textInputState.text());
        Paragraph suggestions = Paragraph.builder()
            .text(suggestionsList.isEmpty() ?
                Text.styled("No suggestions", Style.create().dim()) :
                Text.from("Suggestions:\n" + String.join("\n", suggestionsList)))
            .block(Block.builder()
                .borders(EnumSet.of(Borders.LEFT, Borders.BOTTOM, Borders.RIGHT))
                .padding(new Padding(1, 1, 0, 1))
                .build())
            .build();

        List<Rect> mainRects;
        int titleIndex;
        int textInputIndex;
        int suggestionsIndex;
        if (this.text != null) {
            Paragraph text = Paragraph.builder()
                .text(this.text)
                .block(Block.builder()
                    .borders(EnumSet.of(Borders.LEFT, Borders.RIGHT))
                    .padding(Padding.horizontal(1))
                    .build())
                .build();

            DialogLayout layout = DialogLayout.newInstance(
                Constraint.length(2),
                Constraint.length(2),
                Constraint.length(1),
                Constraint.max(7),
                Constraint.length(3)
            );
            mainRects = layout.split(frame.area());
            titleIndex = 0;
            textInputIndex = 2;
            suggestionsIndex = 3;

            text.render(mainRects.get(1), frame.buffer());
        } else {
            DialogLayout layout = DialogLayout.newInstance(
                Constraint.length(2),
                Constraint.length(1),
                Constraint.max(7),
                Constraint.length(3)
            );
            mainRects = layout.split(frame.area());
            titleIndex = 0;
            textInputIndex = 1;
            suggestionsIndex = 2;
        }

        Layout toolbarLayout = Layout.horizontal()
            .constraints(toolbarButtons.stream().map(Button::length).toArray(Constraint[]::new))
            .flex(Flex.SPACE_BETWEEN);
        List<Rect> toolbarRects = toolbarLayout.split(mainRects.getLast());

        title.render(mainRects.get(titleIndex), frame.buffer());
        textInput.renderWithCursor(mainRects.get(textInputIndex), frame.buffer(), textInputState, frame);
        suggestions.render(mainRects.get(suggestionsIndex), frame.buffer());

        Iterator<Rect> toolbarIterator = toolbarRects.iterator();
        for (Button button : toolbarButtons) {
            button.render(toolbarIterator.next(), frame.buffer());
        }
    }
}
