package betterswing.tables;

import betterswing.lists.UnmodifiableListModelList;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;



public class UnmodifiableListTable<E> extends UnmodifiableListModelList<E> implements TableModel {
    
    private final List<UnmodifiableColumn<E, ?>> columns;
    
    
    
    public UnmodifiableListTable(final Class<E> type) throws IntrospectionException {
        this(type, Collections.<E>emptyList());
    }
    
    public UnmodifiableListTable(final Class<E> type, final Collection<? extends E> elements) throws IntrospectionException {
        super(elements);
        final BeanInfo info = Introspector.getBeanInfo(type, Object.class);
        final PropertyDescriptor[] descriptors = info.getPropertyDescriptors();
        
        final List<UnmodifiableColumn<E, ?>> columns = new ArrayList<>();
        for(final PropertyDescriptor descriptor : descriptors) {
            columns.add(new UnmodifiableColumn<>(descriptor));
        }
        this.columns = Collections.unmodifiableList(columns);
    }
    
    public UnmodifiableListTable(final List<UnmodifiableColumn<E, ?>> columns) {
        this(columns, Collections.<E>emptyList());
    }
    
    public UnmodifiableListTable(final List<UnmodifiableColumn<E, ?>> columns, final Collection<? extends E> elements) {
        super(elements);
        this.columns = Collections.unmodifiableList(new ArrayList<>(columns));
    }
    
    
    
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
        return false;
    }
    
    @Override
    public Object getValueAt(final int rowIndex, final int columnIndex) {
        final E row = get(rowIndex);
        final UnmodifiableColumn<E, ?> column = columns.get(columnIndex);
        return column.getGetter().apply(row);
    }
    
    @Override
    public void setValueAt(final Object aValue, final int rowIndex, final int columnIndex) {
        throw new UnsupportedOperationException();
    }
    
    
    @Override
    public void addTableModelListener(final TableModelListener listener) { }
    
    @Override
    public void removeTableModelListener(final TableModelListener listener) { }
}
