package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public final class RecordTable<T> {

    public record Column<T>(String name, Function<T, Object> value) {}

    private final List<Column<T>> columns;
    private final DefaultTableModel model;
    private final JTable table;
    private final JScrollPane scroll;
    private List<T> rows = List.of();

    public RecordTable(List<Column<T>> columns) {
        this.columns = columns;
        this.model = new DefaultTableModel(columns.stream().map(Column::name).toArray(), 0);
        this.table = new JTable(model);
        this.scroll = new JScrollPane(table);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public JComponent component() {
        return scroll;
    }

    public RecordTable<T> render(int column, TableCellRenderer renderer) {
        table.getColumnModel().getColumn(column).setCellRenderer(renderer);
        return this;
    }

    public RecordTable<T> maxWidth(int column, int width) {
        table.getColumnModel().getColumn(column).setMaxWidth(width);
        return this;
    }

    public void show(List<T> rows) {
        this.rows = List.copyOf(rows);
        model.setRowCount(0);
        rows.forEach(row -> model.addRow(cells(row)));
        if (!rows.isEmpty()) table.setRowSelectionInterval(0, 0);
    }

    public List<T> rows() {
        return rows;
    }

    public Optional<T> selected() {
        return Optional.of(table.getSelectedRow())
                .filter(row -> row >= 0)
                .map(row -> rows.get(table.convertRowIndexToModel(row)));
    }

    public void onOpen(Runnable action) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) action.run();
            }
        });
    }

    private Object[] cells(T row) {
        return columns.stream().map(column -> column.value().apply(row)).toArray();
    }
}
