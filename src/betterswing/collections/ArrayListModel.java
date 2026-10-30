package betterswing.collections;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.swing.ListModel;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;



public class ArrayListModel<E> extends AbstractList<E> implements ListModel<E> {
    
    private final List<E> list;
    private final EventListenerList listeners = new EventListenerList();
    
    
    
    //same as ArrayList
    public ArrayListModel() {
        list = new ArrayList<>();
    }
    
    public ArrayListModel(final Collection<? extends E> c)
            throws NullPointerException {
        list = new ArrayList<>(c);
    }
    
    public ArrayListModel(final int initialCapacity)
            throws IllegalArgumentException {
        list = new ArrayList<>(initialCapacity);
    }
    
    
    
    //AbstractList<E>
    //https://docs.oracle.com/javase/8/docs/api/java/util/AbstractList.html
    //necessary for a modifiable AbstractList<E>
    @Override
    public E get(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }
    
    @Override
    public E set(final int index, final E element) 
            throws IndexOutOfBoundsException {
        final E old = list.set(index, element);
        fireContentsChanged(index, index);
        return old;
    }
    
    @Override
    public void add(final int index, final E element)
            throws IndexOutOfBoundsException {
        list.add(index, element);
        ++modCount;
        fireIntervalAdded(index, index);
    }
    
    @Override
    public E remove(final int index) throws IndexOutOfBoundsException {
        final E old = list.remove(index);
        ++modCount;
        fireIntervalRemoved(index, index);
        return old;
    }
    
    @Override
    public int size() {
        return list.size();
    }
    
    //bulk operations for performance
    @Override
    public void clear() {
        final int size = size();
        if(size > 0) {
            list.clear();
            ++modCount;
            fireIntervalRemoved(0, size-1);
        }
    }
    
    
    
    //ListModel<E>
    @Override
    public int getSize() {
        return size();
    }
    
    @Override
    public E getElementAt(final int index) throws IndexOutOfBoundsException {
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
    
    //similar to AbstractListModel
    protected void fireIntervalAdded(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(
                this, ListDataEvent.INTERVAL_ADDED, index0, index1);
        for(final ListDataListener listener :
                listeners.getListeners(ListDataListener.class)) {
            listener.intervalAdded(event);
        }
    }
    
    protected void fireContentsChanged(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(
                this, ListDataEvent.CONTENTS_CHANGED, index0, index1);
        for(final ListDataListener listener :
                listeners.getListeners(ListDataListener.class)) {
            listener.contentsChanged(event);
        }
    }
    
    protected void fireIntervalRemoved(final int index0, final int index1) {
        final ListDataEvent event = new ListDataEvent(
                this, ListDataEvent.INTERVAL_REMOVED, index0, index1);
        for(final ListDataListener listener :
                listeners.getListeners(ListDataListener.class)) {
            listener.intervalRemoved(event);
        }
    }
}
