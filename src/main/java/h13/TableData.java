package h13;

import dev.tamboui.style.Style;
import dev.tamboui.widgets.table.Cell;
import dev.tamboui.widgets.table.Row;
import dev.tamboui.widgets.table.TableState;
import org.tudalgo.algoutils.student.annotation.DoNotTouch;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

@DoNotTouch
public class TableData {

    /**
     * Insertion mode for when adding rows or columns to a table.
     */
    public enum Insert {
        /** Insert at the beginning of the table. For rows this means directly below the header. */
        START,
        /** Insert before the current cursor position. */
        BEFORE,
        /** Insert after the current cursor position. */
        AFTER,
        /** Insert at the end of the table. */
        END
    }

    private final TableState tableState;
    private final Point cursor; // cursor.y == 0 is header
    private final List<String> header;
    private final List<List<String>> data;

    /**
     * Creates a new {@link TableData} instance with no data rows and one column.
     */
    public TableData() {
        this(0, 1);
    }

    /**
     * Creates a new {@link TableData} instance with the given proportions and optionally headers.
     * If {@code headers.length} is less than the amount of columns, a default name of {@code "col <column index + 1>"} is used.
     * If it is greater than the amount of columns, only the first {@code columns} entries are used.
     *
     * @param rows    the number of data rows in the table, excluding the header row
     * @param columns the number of columns in the table (minimum 1)
     * @param headers the headers for the columns
     */
    public TableData(int rows, int columns, String... headers) {
        this.tableState = new TableState();
        this.cursor = new Point(0, 0);
        this.header = new ArrayList<>(columns);
        for (int x = 0; x < Math.max(1, columns); x++) {
            header.add(x < headers.length ? headers[x] : "col " + (x + 1));
        }
        this.data = new ArrayList<>();
        for (int y = 0; y < rows; y++) {
            data.add(new ArrayList<>(columns));
            for (int x = 0; x < columns; x++) {
                data.get(y).add("");
            }
        }
    }

    /**
     * Returns the {@link TableState} object.
     *
     * @return the {@link TableState} object
     */
    public TableState getTableState() {
        return tableState;
    }

    /**
     * Returns the current cursor position.
     * A y-coordinate of 0 refers to the header row.
     * A y-coordinate > 0 refers to the corresponding data row.
     * Changes to the returned {@link Point} object will not affect the cursor position.
     *
     * @return the current cursor position
     */
    public Point getCursorPosition() {
        return new Point(cursor);
    }

    /**
     * Moves the cursor from its current position by the specified offsets.
     *
     * @param dx the amount to move the cursor horizontally
     * @param dy the amount to move the cursor vertically
     */
    public void moveCursor(int dx, int dy) {
        if (cursor.x + dx < 0 || cursor.x + dx >= getColumnCount() || cursor.y + dy < 0 || cursor.y + dy > getRowCount()) {
            return;
        }
        cursor.translate(dx, dy);
        tableState.select(cursor.y - 1);
    }

    /**
     * Sets the cursor to the given coordinates if they are valid.
     *
     * @param x the x coordinate (column)
     * @param y the y coordinate (row, a value of 0 selects the header row)
     */
    public void setCursorPosition(int x, int y) {
        moveCursor(-cursor.x + x, -cursor.y + y);
    }

    /**
     * Returns how many rows this table has, excluding the header row.
     *
     * @return the amount of rows in this table
     */
    public int getRowCount() {
        return data.size();
    }

    /**
     * Returns how many columns this table has.
     *
     * @return the amount of columns in this table
     */
    public int getColumnCount() {
        return header.size();
    }

    /**
     * Returns the value of the currently selected cell.
     *
     * @return the value of the currently selected cell
     */
    public String getSelectedCellValue() {
        if (cursor.y == 0) {
            return header.get(cursor.x);
        } else {
            return data.get(cursor.y - 1).get(cursor.x);
        }
    }

    /**
     * Sets the value of the currently selected cell.
     *
     * @param value the new value for the selected cell
     */
    public void setSelectedCellValue(String value) {
        if (cursor.y == 0) {
            header.set(cursor.x, value);
        } else {
            data.get(cursor.y - 1).set(cursor.x, value);
        }
    }

    /**
     * Returns an unmodifiable view of the header row.
     *
     * @return an unmodifiable view of the header row
     */
    public List<String> getHeader() {
        return Collections.unmodifiableList(header);
    }

    /**
     * Returns the header row with styling for rendering the table.
     *
     * @return the styled header row
     */
    public Row getPrintableHeader() {
        return Row.from(IntStream.range(0, getColumnCount())
            .mapToObj(x -> {
                Cell cell = Cell.from(header.get(x));
                if (cursor.y == 0 && x == cursor.x) {
                    if (cell.content().isEmpty()) {
                        cell = Cell.from(" ").style(Style.create().reversed());
                    } else {
                        cell = cell.style(Style.create().reversed());
                    }
                }
                return cell;
            })
            .toList());
    }

    /**
     * Returns an unmodifiable view of the data rows.
     *
     * @return an unmodifiable view of the data rows
     */
    public List<List<String>> getRows() {
        return data.stream()
            .map(Collections::unmodifiableList)
            .toList();
    }

    /**
     * Returns the data rows with styling for rendering the table.
     *
     * @return the styled data rows
     */
    public List<Row> getPrintableRows() {
        return IntStream.range(0, getRowCount())
            .mapToObj(y -> {
                List<Cell> row = IntStream.range(0, getColumnCount())
                    .mapToObj(x -> {
                        Cell cell = Cell.from(data.get(y).get(x));
                        if (y == cursor.y - 1 && x == cursor.x) {
                            if (cell.content().isEmpty()) {
                                cell = Cell.from(" ").style(Style.create().reversed());
                            } else {
                                cell = cell.style(Style.create().reversed());
                            }
                        }
                        return cell;
                    })
                    .toList();
                return Row.from(row);
            })
            .toList();
    }

    /**
     * Inserts a new row with the given data at the given position.
     * If {@code cells.length} is less than the number of columns, empty strings will be used for the remaining cells.
     * If it is greater than the number of columns, the extra values are discarded.
     *
     * @param insertPos the position where the new row should be inserted
     * @param cells the data for the new row
     */
    public void addRow(Insert insertPos, String... cells) {
        List<String> row = new ArrayList<>(getColumnCount());
        for (int i = 0; i < getColumnCount(); i++) {
            row.add(i < cells.length ? cells[i] : "");
        }
        switch (insertPos) {
            case START -> data.addFirst(row);
            case BEFORE -> data.add(Math.max(0, cursor.y - 1), row);
            case AFTER -> data.add(Math.min(getRowCount(), cursor.y), row);
            case END -> data.addLast(row);
        }
    }

    /**
     * Removes the currently selected row.
     */
    public void removeRow() {
        if (getRowCount() == 0 || cursor.y == 0)
            return;

        data.remove(cursor.y - 1);
        moveCursor(0, -1);
    }

    /**
     * Inserts a new column at the given position.
     *
     * @param insertPos the position where the new column should be inserted
     */
    public void addColumn(Insert insertPos) {
        int index = switch (insertPos) {
            case START -> 0;
            case BEFORE -> Math.max(0, cursor.x - 1);
            case AFTER -> Math.min(getColumnCount(), cursor.x + 1);
            case END -> getColumnCount();
        };
        header.add(index, "col " + (index + 1));
        for (List<String> row : data) {
            row.add(index, "");
        }
    }

    /**
     * Removes the currently selected column.
     */
    public void removeColumn() {
        if (getColumnCount() <= 1)
            return;

        header.remove(cursor.x);
        for (List<String> row : data) {
            row.remove(cursor.x);
        }
        moveCursor(-1, 0);
    }
}
