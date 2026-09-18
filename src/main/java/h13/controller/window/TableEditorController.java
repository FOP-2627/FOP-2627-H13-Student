package h13.controller.window;

import dev.tamboui.tui.Renderer;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.Event;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;
import h13.TableData;
import h13.controller.EditorController;
import h13.controller.dialog.Dialog;
import h13.files.Delimiter;
import h13.files.FileUtils;
import h13.views.Button;
import h13.views.window.TableEditorView;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.awt.*;

@DoNotTouch
public class TableEditorController extends EditorController {

    private TableData tableData;
    private final TableEditorView view;

    public TableEditorController() {
        super();
        this.tableData = new TableData();

        int toolbarButtonCount = buttons.size();
        addButton(new Button("Insert row above", (event, runner) -> tableData.addRow(TableData.Insert.BEFORE)));
        addButton(new Button("Insert row below", (event, runner) -> tableData.addRow(TableData.Insert.AFTER)));
        addButton(new Button("Insert column before", (event, runner) -> tableData.addColumn(TableData.Insert.BEFORE)));
        addButton(new Button("Insert column after", (event, runner) -> tableData.addColumn(TableData.Insert.AFTER)));
        addButton(new Button("Delete row", (event, runner) -> tableData.removeRow()));
        addButton(new Button("Delete column", (event, runner) -> tableData.removeColumn()));

        this.view = new TableEditorView(() -> " %s%s ".formatted(title, modified ? " (modified)" : ""),
            () -> tableData,
            buttons.subList(0, toolbarButtonCount),
            buttons.subList(toolbarButtonCount, buttons.size()));
    }

    @Override
    protected void clear() {
        title = DEFAULT_TITLE;
        modified = false;
        tableData = new TableData();
    }

    @Override
    protected void openFile(String fileName) {
        TableData newData = FileUtils.readTable(state.getFileBackend(), fileName);
        if (newData != null) {
            title = fileName;
            modified = false;
            tableData = newData;
        }
    }

    @Override
    protected void saveFile(String fileName) {
        boolean success = FileUtils.writeTable(state.getFileBackend(), fileName, Delimiter.getDelimiterForFileName(fileName), tableData);
        if (success) {
            title = fileName;
            modified = false;
        }
    }

    private void editSelected() {
        TextInputState textInputState = Dialog.EDIT_CELL.getController().getTextInputState();
        textInputState.setText(tableData.getSelectedCellValue());
        textInputState.moveCursorToEnd();
        state.showDialog(Dialog.EDIT_CELL,
            controller -> {
                tableData.setSelectedCellValue(controller.getTextInputState().text());
                modified = true;
                controller.getTextInputState().clear();
            },
            true);
    }

    @Override
    public boolean handle(Event event, TuiRunner runner) {
        return switch (event) {
            // modify cell
            case KeyEvent k when k.code() == KeyCode.ENTER || k.isCharIgnoreCase('E') -> {
                editSelected();
                yield true;
            }

            // modify table
            case KeyEvent k when k.isChar('r') -> {
                tableData.addRow(TableData.Insert.AFTER);
                yield true;
            }
            case KeyEvent k when k.isChar('R') -> {
                tableData.addRow(TableData.Insert.BEFORE);
                yield true;
            }
            case KeyEvent k when k.isChar('c') -> {
                tableData.addColumn(TableData.Insert.AFTER);
                yield true;
            }
            case KeyEvent k when k.isChar('C') -> {
                tableData.addColumn(TableData.Insert.BEFORE);
                yield true;
            }
            case KeyEvent k when k.isChar('d') -> {
                tableData.removeRow();
                yield true;
            }
            case KeyEvent k when k.isChar('D') -> {
                tableData.removeColumn();
                yield true;
            }

            // navigation
            case KeyEvent k when k.isUp() -> {
                tableData.moveCursor(0, -1);
                yield true;
            }
            case KeyEvent k when k.isRight() -> {
                tableData.moveCursor(1, 0);
                yield true;
            }
            case KeyEvent k when k.isDown() -> {
                tableData.moveCursor(0, 1);
                yield true;
            }
            case KeyEvent k when k.isLeft() -> {
                tableData.moveCursor(-1, 0);
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.code() == KeyCode.HOME -> {
                Point cursorPos = tableData.getCursorPosition();
                tableData.moveCursor(-cursorPos.x, -cursorPos.y);
                yield true;
            }
            case KeyEvent k when k.hasCtrl() && k.code() == KeyCode.END -> {
                Point cursorPos = tableData.getCursorPosition();
                tableData.moveCursor(tableData.getColumnCount() - cursorPos.x - 1, tableData.getRowCount() - cursorPos.y);
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.HOME -> {
                Point cursorPos = tableData.getCursorPosition();
                tableData.moveCursor(-cursorPos.x, 0);
                yield true;
            }
            case KeyEvent k when k.code() == KeyCode.END -> {
                Point cursorPos = tableData.getCursorPosition();
                tableData.moveCursor(tableData.getColumnCount() - cursorPos.x - 1, 0);
                yield true;
            }

            default -> super.handle(event, runner);
        };
    }

    @Override
    public Renderer getRenderer() {
        return view;
    }
}
