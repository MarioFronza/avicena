package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

public class RecordTable<T> extends JTable {

    public record Column<T>(String name, Function<T, Object> value) {}

    private final Model<T> model;

    public RecordTable(List<Column<T>> columns) {
        this(new Model<>(columns));
    }

    private RecordTable(Model<T> model) {
        super(model);
        this.model = model;
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        setRowHeight(28);
        setAutoCreateRowSorter(true);
        getTableHeader().setReorderingAllowed(false);
    }

    public void show(List<T> rows) {
        model.rows = List.copyOf(rows);
        model.fireTableDataChanged();
        if (!rows.isEmpty()) setRowSelectionInterval(0, 0);
    }

    public List<T> rows() {
        return model.rows;
    }

    public Optional<T> selected() {
        int row = getSelectedRow();
        return row < 0 ? Optional.empty() : Optional.of(model.rows.get(convertRowIndexToModel(row)));
    }

    public void onOpen(Runnable action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && getSelectedRow() >= 0) action.run();
            }
        });
    }

    private static final class Model<T> extends AbstractTableModel {

        private final List<Column<T>> columns;
        private List<T> rows = List.of();

        private Model(List<Column<T>> columns) {
            this.columns = columns;
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size();
        }

        @Override
        public String getColumnName(int column) {
            return columns.get(column).name();
        }

        @Override
        public Object getValueAt(int row, int column) {
            return columns.get(column).value().apply(rows.get(row));
        }
    }
}
