package betterswing.lists;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.swing.ListModel;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;



public class ListModelList<E> extends AbstractList<E> implements ListModel<E> {
    
    private final List<E> list;
    private final EventListenerList listeners = new EventListenerList();
    
    
    
    public ListModelList() {
        this(Collections.<E>emptyList());
    }
    
    public ListModelList(final Collection<? extends E> c) throws NullPointerException {
        this.list = new ArrayList<>(c);
    }
    
    
    
    //AbstractList<E>
    //https://docs.oracle.com/javase/8/docs/api/java/util/AbstractList.html
    //necessary
    @Override
    public E get(final int index) {
        return list.get(index);
    }
    
    @Override
    public E set(final int index, final E element) {
        final E old = list.set(index, element);
        fireContentsChanged(index, index);
        return old;
    }
    
    @Override
    public void add(final int index, final E element) {
        list.add(index, element);
        fireIntervalAdded(index, index);
    }
    
    @Override
    public E remove(final int index) {
        final E old = list.remove(index);
        fireIntervalRemoved(index, index);
        return old;
    }
    
    @Override
    public int size() {
        return list.size();
    }
    
    //performance
    @Override
    public boolean addAll(final int index, final Collection<? extends E> c) {
        final boolean changed = list.addAll(index, c);
        if(changed) {
            fireIntervalAdded(index, index+c.size());
        }
        return changed;
    }
    
    @Override
    public void clear() {
        final int size = size();
        if(size > 0) {
            list.clear();
            fireIntervalRemoved(0, size-1);
        }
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
    public void addListDataListener(final ListDataListener listener) {
        listeners.add(ListDataListener.class, listener);
    }
    
    @Override
    public void removeListDataListener(final ListDataListener listener) {
        listeners.remove(ListDataListener.class, listener);
    }
    
    
    protected void fireIntervalAdded(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(this, ListDataEvent.INTERVAL_ADDED, index0, index1);
        for(final ListDataListener listener : listeners.getListeners(ListDataListener.class)) {
            listener.intervalAdded(event);
        }
    }
    
    protected void fireContentsChanged(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(this, ListDataEvent.CONTENTS_CHANGED, index0, index1);
        for(final ListDataListener listener : listeners.getListeners(ListDataListener.class)) {
            listener.contentsChanged(event);
        }
    }
    
    protected void fireIntervalRemoved(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(this, ListDataEvent.INTERVAL_REMOVED, index0, index1);
        for(final ListDataListener listener : listeners.getListeners(ListDataListener.class)) {
            listener.intervalRemoved(event);
        }
    }
}
