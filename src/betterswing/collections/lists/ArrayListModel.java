package betterswing.collections.lists;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.RandomAccess;
import javax.swing.ListModel;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;



public class ArrayListModel<E>
        extends AbstractList<E> implements ListModel<E>, RandomAccess {
    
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
    public int size() {
        return list.size();
    }
    
    @Override
    public E get(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }
    
    @Override
    public void add(final int index, final E element)
            throws IndexOutOfBoundsException {
        list.add(index, element);
        ++modCount;
        fireIntervalAdded(index, index);
    }
    
    @Override
    public E set(final int index, final E element) 
            throws IndexOutOfBoundsException {
        final E old = list.set(index, element);
        fireContentsChanged(index, index);
        return old;
    }
    
    @Override
    public E remove(final int index) throws IndexOutOfBoundsException {
        final E old = list.remove(index);
        ++modCount;
        fireIntervalRemoved(index, index);
        return old;
    }
    
    
    //bulk operations for performance
    @Override
    public boolean addAll(final Collection<? extends E> c) {
        return addAll(size(), c);
    }
    
    @Override
    public boolean addAll(final int index, final Collection<? extends E> c) {
        final int oldSize = list.size();
        list.addAll(index, c);
        final int added = list.size() - oldSize;
        if(added > 0) {
            ++modCount;
            fireIntervalAdded(index, index+added-1);
            return true;
        } else {
            return false;
        }
    }
    
    @Override
    protected void removeRange(final int fromIndex, final int toIndex) {
        if(fromIndex < toIndex) {
            list.subList(fromIndex, toIndex).clear();
            ++modCount;
            fireIntervalRemoved(fromIndex, toIndex-1);
        }
    }
    
    @Override
    public void clear() {
        final int size = size();
        if(size > 0) {
            list.clear();
            ++modCount;
            fireIntervalRemoved(0, size-1);
        }
    }
    
    
    //direct delegates for performance
    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }
    
    @Override
    public int indexOf(final Object o) {
        return list.indexOf(o);
    }
    
    @Override
    public int lastIndexOf(final Object o) {
        return list.lastIndexOf(o);
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        return list.containsAll(c);
    }
    
    @Override
    public Object[] toArray() {
        return list.toArray();
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        return list.toArray(a);
    }
    
    @Override
    public boolean contains(final Object o) {
        return list.contains(o);
    }
    
    
    @Override
    public int hashCode() {
        return list.hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return list.equals(obj);
    }
    
    @Override
    public String toString() {
        return list.toString();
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
