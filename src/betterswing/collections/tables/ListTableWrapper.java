package betterswing.collections.tables;

import java.beans.IntrospectionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.ListModel;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;



public class ListTableWrapper<E> implements TableModel {
    
    private final ListModel<E> list;
    private final List<Column<E, ?>> columns;
    private final EventListenerList listeners = new EventListenerList();
    private final ListDataListener listListener = new ListDataListener() {
        @Override
        public void intervalAdded(final ListDataEvent evt) {
            fireTableChanged(evt.getIndex0(), evt.getIndex1(), TableModelEvent.INSERT);
        }
        
        @Override
        public void contentsChanged(final ListDataEvent evt) {
            //unspecified rows (e.g. DefaultComboBoxModel selection)
            //-1 would be TableModelEvent.HEADER_ROW (structure changed)
            if(evt.getIndex0() < 0) {
                fireTableChanged(new TableModelEvent(ListTableWrapper.this));
            } else {
                fireTableChanged(evt.getIndex0(), evt.getIndex1(), TableModelEvent.UPDATE);
            }
        }
        
        @Override
        public void intervalRemoved(final ListDataEvent evt) {
            fireTableChanged(evt.getIndex0(), evt.getIndex1(), TableModelEvent.DELETE);
        }
    };
    
    
    
    public ListTableWrapper(final Class<E> type, final ListModel<E> list) throws NullPointerException, IntrospectionException {
        this(type, false, list);
    }
    
    public ListTableWrapper(final Class<E> type, final boolean allowNullRows, final ListModel<E> list) throws NullPointerException, IntrospectionException {
        this(Column.ofBean(type, false, allowNullRows), list);
    }
    
    public ListTableWrapper(final List<? extends Column<E, ?>> columns, final ListModel<E> list) throws NullPointerException {
        this.list = Objects.requireNonNull(list);
        Objects.requireNonNull(columns).forEach(Objects::requireNonNull);
        this.columns = new ArrayList<>(columns);
    }
    
    
    
    protected void fireTableChanged(final int firstRow, final int lastRow, final int type) {
        fireTableChanged(new TableModelEvent(this, firstRow, lastRow, TableModelEvent.ALL_COLUMNS, type));
    }
    
    protected void fireTableChanged(final TableModelEvent event) {
        for(final TableModelListener listener : listeners.getListeners(TableModelListener.class)) {
            listener.tableChanged(event);
        }
    }
    
    
    
    //TableModel
    @Override
    public int getRowCount() {
        return list.getSize();
    }
    
    @Override
    public int getColumnCount() {
        return columns.size();
    }
    
    @Override
    public String getColumnName(final int columnIndex) throws IndexOutOfBoundsException {
        return columns.get(columnIndex).getName();
    }
    
    @Override
    public Class<?> getColumnClass(final int columnIndex) throws IndexOutOfBoundsException {
        return columns.get(columnIndex).getType();
    }
    
    @Override
    public boolean isCellEditable(final int rowIndex, final int columnIndex) {
        return false;
    }
    
    @Override
    public Object getValueAt(final int rowIndex, final int columnIndex) throws IndexOutOfBoundsException {
        return columns.get(columnIndex).apply(list.getElementAt(rowIndex));
    }
    
    @Override
    public void setValueAt(final Object aValue, final int rowIndex, final int columnIndex) throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Not editable");
    }
    
    @Override
    public void addTableModelListener(final TableModelListener listener) {
        final boolean wasEmpty = listeners.getListenerCount() == 0;
        listeners.add(TableModelListener.class, listener);
        //only listen to the list while someone listens to this table
        if(wasEmpty && listeners.getListenerCount()>0) {
            list.addListDataListener(listListener);
        }
    }
    
    @Override
    public void removeTableModelListener(final TableModelListener listener) {
        final boolean wasEmpty = listeners.getListenerCount() == 0;
        listeners.remove(TableModelListener.class, listener);
        if(!wasEmpty && listeners.getListenerCount() == 0) {
            list.removeListDataListener(listListener);
        }
    }
}
