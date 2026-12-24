package betterswing.collections.tables;

import betterswing.collections.lists.ArrayListModel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;



public class ArrayTableModel<E> extends ArrayListModel<E> implements TableModel {
    
    private final List<Column<E, ?>> columns;
    
    
    
    public ArrayTableModel(final List<? extends Column<E, ?>> columns)
            throws NullPointerException {
        Objects.requireNonNull(columns).forEach(Objects::requireNonNull);
        this.columns = new ArrayList<>(columns);
    }
    
    public ArrayTableModel(
            final List<? extends Column<E, ?>> columns,
            final Collection<? extends E> c)
            throws NullPointerException {
        super(c);
        Objects.requireNonNull(columns).forEach(Objects::requireNonNull);
        this.columns = new ArrayList<>(columns);
    }
    
    public ArrayTableModel(
            final List<? extends Column<E, ?>> columns,
            final int initialCapacity)
            throws IllegalArgumentException, NullPointerException {
        super(initialCapacity);
        Objects.requireNonNull(columns).forEach(Objects::requireNonNull);
        this.columns = new ArrayList<>(columns);
    }
    
    
    
    @Override
    protected void fireIntervalAdded(
            final Object source, final int index0, final int index1) {
        super.fireIntervalAdded(source, index0, index1);
        fireTableChanged(index0, index1, TableModelEvent.INSERT);
    }
    
    @Override
    protected void fireContentsChanged(
            final Object source, final int index0, final int index1) {
        super.fireContentsChanged(source, index0, index1);
        fireTableChanged(index0, index1, TableModelEvent.UPDATE);
    }
    
    @Override
    protected void fireIntervalRemoved(
            final Object source, final int index0, final int index1) {
        super.fireIntervalRemoved(source, index0, index1);
        fireTableChanged(index0, index1, TableModelEvent.DELETE);
    }
    
    protected void fireTableChanged(
            final int firstRow, final int lastRow, final int type) {
        final TableModelEvent event = new TableModelEvent(
                this, firstRow, lastRow, TableModelEvent.ALL_COLUMNS, type);
        for(final TableModelListener listener :
                listenerList.getListeners(TableModelListener.class)) {
            listener.tableChanged(event);
        }
    }
    
    
    
    //TableModel
    @Override
    public int getRowCount() {
        return getSize();
    }
    
    @Override
    public int getColumnCount() {
        return columns.size();
    }
    
    @Override
    public String getColumnName(final int columnIndex)
            throws IndexOutOfBoundsException {
        return columns.get(columnIndex).getName();
    }
    
    @Override
    public Class<?> getColumnClass(final int columnIndex)
            throws IndexOutOfBoundsException {
        return columns.get(columnIndex).getType();
    }
    
    @Override
    public boolean isCellEditable(final int rowIndex, final int columnIndex)
            throws IndexOutOfBoundsException {
        return columns.get(columnIndex).isEditable()
                && getElementAt(rowIndex)!=null;
    }
    
    @Override
    public Object getValueAt(final int rowIndex, final int columnIndex)
            throws IndexOutOfBoundsException {
        return columns.get(columnIndex).apply(getElementAt(rowIndex));
    }
    
    @Override
    public void setValueAt(final Object aValue,
            final int rowIndex, final int columnIndex)
            throws IndexOutOfBoundsException, ClassCastException,
            UnsupportedOperationException, NullPointerException,
            RuntimeException {
        final E row = getElementAt(rowIndex);
        setValue(columns.get(columnIndex), row, aValue);
        set(rowIndex, row);
    }
    
    //own method to have a name (V) for the type of the values of the column
    private static <E, V> void setValue(final Column<E, V> column, final E row,
            final Object value) throws ClassCastException {
        column.accept(row, column.getType().cast(value));
    }
    
    @Override
    public void addTableModelListener(final TableModelListener listener) {
        listenerList.add(TableModelListener.class, listener);
    }
    
    @Override
    public void removeTableModelListener(final TableModelListener listener) {
        listenerList.remove(TableModelListener.class, listener);
    }
}
