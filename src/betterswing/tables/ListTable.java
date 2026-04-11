package betterswing.tables;

import betterswing.lists.ListModelList;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;



public class ListTable<E> extends ListModelList<E> implements ListDataListener, TableModel {
    
    private final List<Column<E, ?>> columns;
    private final EventListenerList listeners = new EventListenerList();
    
    
    
    public ListTable(final Class<E> type) throws IntrospectionException {
        this(type, Collections.<E>emptyList());
    }
    
    public ListTable(final Class<E> type, final Collection<? extends E> elements) throws IntrospectionException {
        super(elements);
        final BeanInfo info = Introspector.getBeanInfo(type, Object.class);
        final PropertyDescriptor[] descriptors = info.getPropertyDescriptors();
        
        final List<Column<E, ?>> columns = new ArrayList<>();
        for(final PropertyDescriptor descriptor : descriptors) {
            columns.add(new Column<>(descriptor));
        }
        this.columns = Collections.unmodifiableList(columns);
        
        addListDataListener(this);
    }
    
    public ListTable(final List<Column<E, ?>> columns) {
        this(columns, Collections.<E>emptyList());
    }
    
    public ListTable(final List<Column<E, ?>> columns, final Collection<? extends E> elements) {
        super(elements);
        this.columns = Collections.unmodifiableList(new ArrayList<>(columns));
        addListDataListener(this);
    }
    
    
    
    @Override
    public void intervalAdded(final ListDataEvent listEvent) {
        fireTableEvent(new TableModelEvent(
                ListTable.this,
                listEvent.getIndex0(),
                listEvent.getIndex1(),
                TableModelEvent.ALL_COLUMNS,
                TableModelEvent.INSERT));
    }
    
    @Override
    public void intervalRemoved(final ListDataEvent listEvent) {
        fireTableEvent(new TableModelEvent(
                ListTable.this,
                listEvent.getIndex0(),
                listEvent.getIndex1(),
                TableModelEvent.ALL_COLUMNS,
                TableModelEvent.DELETE));
    }
    
    @Override
    public void contentsChanged(final ListDataEvent listEvent) {
        fireTableEvent(new TableModelEvent(
                ListTable.this,
                listEvent.getIndex0(),
                listEvent.getIndex1(),
                TableModelEvent.ALL_COLUMNS,
                TableModelEvent.UPDATE));
    }
    
    protected void fireTableEvent(final TableModelEvent event) {
        for(final TableModelListener listener : listeners.getListeners(TableModelListener.class)) {
            listener.tableChanged(event);
        }
    }
    
    
    
    //TableModel
    @Override
    public int getRowCount() {
        return size();
    }
    
    @Override
    public int getColumnCount() {
        return columns.size();
    }
    
    @Override
    public String getColumnName(final int columnIndex) {
        return columns.get(columnIndex).getName();
    }
    
    @Override
    public Class<?> getColumnClass(final int columnIndex) {
        return columns.get(columnIndex).getType();
    }
    
    @Override
    public boolean isCellEditable(final int rowIndex, final int columnIndex) {
        return columns.get(columnIndex).isEditable();
    }
    
    @Override
    public Object getValueAt(final int rowIndex, final int columnIndex) {
        final E row = get(rowIndex);
        final Column<E, ?> column = columns.get(columnIndex);
        return column.getGetter().apply(row);
    }
    
    @Override
    public void setValueAt(final Object aValue, final int rowIndex, final int columnIndex) {
        final E row = get(rowIndex);
        final Column<E, ?> column = columns.get(columnIndex);
        setColumnValue(column, row, aValue);
        fireContentsChanged(rowIndex, rowIndex);
    }
    
    private <V> void setColumnValue(final Column<E, V> column, final E row, final Object aValue) {
        final BiConsumer<E, V> setter = column.getSetter();
        setter.accept(row, column.getType().cast(aValue));
    }
    
    
    @Override
    public void addTableModelListener(final TableModelListener listener) {
        listeners.add(TableModelListener.class, listener);
    }
    
    @Override
    public void removeTableModelListener(final TableModelListener listener) {
        listeners.remove(TableModelListener.class, listener);
    }
}
