package h13.views.window;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Layout;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.Frame;
import dev.tamboui.tui.Renderer;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.block.Title;
import dev.tamboui.widgets.table.Table;
import h13.TableData;
import h13.views.Button;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

@DoNotTouch
public class TableEditorView implements Renderer {

    private final Supplier<String> title;
    private final Supplier<TableData> tableData;
    private final List<Button> toolbarButtons_file;
    private final List<Button> toolbarButtons_table;

    public TableEditorView(Supplier<String> title,
                           Supplier<TableData> tableData,
                           List<Button> toolbarButtons_file,
                           List<Button> toolbarButtons_table) {
        this.title = title;
        this.tableData = tableData;
        this.toolbarButtons_file = toolbarButtons_file;
        this.toolbarButtons_table = toolbarButtons_table;
    }

    @Override
    public void render(Frame frame) {
        TableData tableData = this.tableData.get();
        Table table = Table.builder()
            .block(Block.builder()
                .title(Title.from(title.get()).centered())
                .borders(Borders.ALL)
                .build())
            .widths(tableData.getPrintableHeader()
                .cells()
                .stream()
                .map(cell -> Constraint.min(cell.width() + 2))
                .toArray(Constraint[]::new))
            .header(tableData.getPrintableHeader().bottomMargin(1))
            .rows(tableData.getPrintableRows())
            .highlightSymbol("")
            .highlightStyle(Style.EMPTY)
            .highlightSpacing(Table.HighlightSpacing.NEVER)
            .build();

        Layout mainLayout = Layout.vertical()
            .constraints(
                Constraint.fill(),
                Constraint.length(3)
            );
        List<Constraint> toolbarConstraints = new ArrayList<>();
        toolbarButtons_file.forEach(button -> toolbarConstraints.add(Constraint.length(button.text().length() + 4)));
        toolbarConstraints.add(Constraint.fill());
        toolbarButtons_table.forEach(button -> toolbarConstraints.add(Constraint.length(button.text().length() + 4)));
        Layout toolbarLayout = Layout.horizontal().constraints(toolbarConstraints);
        List<Rect> mainLayoutRects = mainLayout.split(frame.area());
        List<Rect> toolbarLayoutRects = toolbarLayout.split(mainLayoutRects.get(1));

        Rect content = mainLayoutRects.get(0);
        table.render(content, frame.buffer(), tableData.getTableState());

        Iterator<Rect> toolbarIterator = toolbarLayoutRects.iterator();
        for (Button button : toolbarButtons_file) {
            button.render(toolbarIterator.next(), frame.buffer());
        }
        toolbarIterator.next(); // skip space between
        for (Button button : toolbarButtons_table) {
            button.render(toolbarIterator.next(), frame.buffer());
        }
    }
}
