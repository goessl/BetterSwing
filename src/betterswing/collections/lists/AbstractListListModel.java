package betterswing.collections.lists;

import java.util.AbstractList;
import java.util.EventListener;
import javax.swing.ListModel;
import javax.swing.event.EventListenerList;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;



public abstract class AbstractListListModel<E>
        extends AbstractList<E> implements ListModel<E> {
    
    protected final EventListenerList listenerList = new EventListenerList();
    
    
    
    @Override
    public E getElementAt(final int index) throws IndexOutOfBoundsException {
        return get(index);
    }
    
    @Override
    public int getSize() {
        return size();
    }
    
    
    @Override
    public void addListDataListener(final ListDataListener l) {
        listenerList.add(ListDataListener.class, l);
    }
    
    @Override
    public void removeListDataListener(final ListDataListener l) {
        listenerList.remove(ListDataListener.class, l);
    }
    
    
    public <T extends EventListener> T[] getListeners(
            final Class<T> listenerType) {
        return listenerList.getListeners(listenerType);
    }
    
    public ListDataListener[] getListDataListeners() {
        return listenerList.getListeners(ListDataListener.class);
    }
    
    
    protected void fireElementChanged(final Object source, final int index) {
        fireContentsChanged(source, index, index);
    }
    
    protected void fireContentsChanged(
            final Object source, final int index0, final int index1) {
        final ListDataEvent e = new ListDataEvent(
                source, ListDataEvent.CONTENTS_CHANGED, index0, index1
        );
        for(final ListDataListener listener : getListDataListeners()) {
            listener.contentsChanged(e);
        }
    }
    
    protected void fireElementAdded(final Object source, final int index) {
        fireIntervalAdded(source, index, index);
    }
    
    protected void fireIntervalAdded(
            final Object source, final int index0, final int index1) {
        final ListDataEvent e = new ListDataEvent(
                source, ListDataEvent.INTERVAL_ADDED, index0, index1
        );
        for(final ListDataListener listener : getListDataListeners()) {
            listener.intervalAdded(e);
        }
    }
    
    protected void fireElementRemoved(final Object source, final int index) {
        fireIntervalRemoved(source, index, index);
    }
    
    protected void fireIntervalRemoved(
            final Object source, final int index0, final int index1) {
        final ListDataEvent e = new ListDataEvent(
                source, ListDataEvent.INTERVAL_REMOVED, index0, index1
        );
        for(final ListDataListener listener : getListDataListeners()) {
            listener.intervalRemoved(e);
        }
    }
}
