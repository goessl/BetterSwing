package betterswing.lists;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.swing.ListModel;
import javax.swing.event.ListDataListener;



public class UnmodifiableListModelList<E> extends AbstractList<E> implements ListModel<E> {
    
    private final List<E> list;
    
    
    
    public UnmodifiableListModelList() {
        this(Collections.<E>emptyList());
    }
    
    public UnmodifiableListModelList(final Collection<? extends E> c) {
        this.list = Collections.unmodifiableList(new ArrayList<>(c));
    }
    
    
    
    @Override
    public E get(final int index) {
        return list.get(index);
    }
    
    @Override
    public int size() {
        return list.size();
    }
    
    
    
    //ListModel<E>
    @Override
    public int getSize() {
        return size();
    }
    
    @Override
    public E getElementAt(final int index) {
        return get(index);
    }
    
    @Override
    public void addListDataListener(final ListDataListener listener) { }
    
    @Override
    public void removeListDataListener(final ListDataListener listener) { }
}
