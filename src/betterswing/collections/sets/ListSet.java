package betterswing.collections.sets;

import betterswing.collections.lists.ArrayListModel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.ListModel;
import javax.swing.event.ListDataListener;



public class ListSet<E> implements Set<E>, ListModel<E> {

    private final ArrayListModel<E> list = new ArrayListModel<>();
    
    
    
    public ListSet() {
    }
    
    public ListSet(final Collection<? extends E> c) {
        final List<E> added = new ArrayList<>(c.size());
        for(final E e : c) {
            if(!added.contains(e)) {
                added.add(e);
            }
        }
        list.addAll(added);
    }
    
    
    
    //List<E> enabling only removal
    public E getAt(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }
    
    public E removeAt(final int index) throws IndexOutOfBoundsException {
        return list.remove(index);
    }
    
    public int indexOf(final Object o) {
        return list.indexOf(o);
    }
    
    
    
    //Set<E>
    @Override
    public int size() {
        return list.size();
    }
    
    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }
    
    @Override
    public boolean contains(final Object o) {
        return list.contains(o);
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        return list.containsAll(c);
    }
    
    
    @Override
    public boolean add(final E e) {
        if(!list.contains(e)) {
            list.add(e);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean addAll(final Collection<? extends E> c) {
        final List<E> added = new ArrayList<>(c.size());
        for(final E e : c) {
            if(!list.contains(e) && !added.contains(e)) {
                added.add(e);
            }
        }
        return list.addAll(added);
    }
    
    
    @Override
    public boolean remove(final Object o) {
        return list.remove(o);
    }
    
    @Override
    public void clear() {
        list.clear();
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        return list.removeAll(c);
    }
    
    @Override
    public boolean retainAll(final Collection<?> c) {
        return list.retainAll(c);
    }
    
    
    @Override
    public Iterator<E> iterator() {
        return list.iterator();
    }
    
    @Override
    public Object[] toArray() {
        return list.toArray();
    }
    
    @Override
    public <T> T[] toArray(final T[] a) {
        return list.<T>toArray(a);
    }
    
    
    @Override
    public boolean equals(final Object obj) {
        if(obj == this) {
            return true;
        }
        if(!(obj instanceof Set)) {
            return false;
        }
        final Collection<?> s = (Collection<?>)obj;
        if(s.size() != size()) {
            return false;
        }
        try {
            return containsAll(s);
        } catch(final ClassCastException | NullPointerException ex) {
            return false;
        }
    }
    
    @Override
    public int hashCode() {
        int h = 0;
        for(final E e : list) {
            h += Objects.hashCode(e);
        }
        return h;
    }
    
    @Override
    public String toString() {
        return list.toString();
    }
    
    
    
    //ListModel<E>
    @Override
    public int getSize() {
        return list.getSize();
    }
    
    @Override
    public E getElementAt(final int index) throws IndexOutOfBoundsException {
        return list.getElementAt(index);
    }
    
    @Override
    public void addListDataListener(final ListDataListener l) {
        list.addListDataListener(l);
    }
    
    @Override
    public void removeListDataListener(final ListDataListener l) {
        list.removeListDataListener(l);
    }
}
