package betterswing.collections.sets;

import betterswing.collections.lists.ArrayListModel;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import javax.swing.ListModel;
import javax.swing.event.ListDataListener;



public class SortedListSet<E> implements Set<E>, ListModel<E> {

    private final ArrayListModel<E> list = new ArrayListModel<>();
    private final Comparator<? super E> comparator;
    
    
    
    public SortedListSet() {
        this(Collections.<E>emptySet(), null);
    }
    
    public SortedListSet(final Comparator<? super E> comparator) {
        this(Collections.<E>emptySet(), comparator);
    }
    
    public SortedListSet(final Collection<? extends E> c) {
        this(c, null);
    }
    
    public SortedListSet(final Collection<? extends E> c, final Comparator<? super E> comparator) throws NullPointerException {
        this.comparator = comparator!=null ? comparator : (Comparator)Comparator.naturalOrder();
        addAll(Objects.requireNonNull(c));
    }
    
    
    
    //List<E> enabling only removal
    public E getAt(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }
    
    public E removeAt(final int index) throws IndexOutOfBoundsException {
        return list.remove(index);
    }
    
    public int search(final Object o) throws ClassCastException {
        return Collections.binarySearch(list, (E)o, comparator);
    }
    
    public int indexOf(final Object o) {
        try {
            return Math.max(search(o), -1);
        } catch(final ClassCastException ex) {
            return -1;
        }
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
        return search(o) >= 0;
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        //return c.stream().allMatch(this::contains);
        for(final Object e : c) {
            if(!contains(e)) {
                return false;
            }
        }
        return true;
    }
    
    
    @Override
    public boolean add(final E e) {
        final int index = search(e);
        if(index >= 0) {
            return false;
        }
        if(list.isEmpty()) {
            //binarySearch compares nothing on an empty list,
            //check type and null like TreeMap.put does
            comparator.compare(e, e);
        }
        list.add(-index-1, e);
        return true;
    }
    
    @Override
    public boolean addAll(final Collection<? extends E> c) {
        boolean r = false;
        for(final E e : c) {
            r |= add(e);
        }
        return r;
    }
    
    
    @Override
    public boolean remove(final Object o) {
        final int index = search(o);
        if(index >= 0) {
            list.remove(index);
            return true;
        } else {
            return false;
        }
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
        return list.toArray(a);
    }
    
    
    @Override
    public boolean equals(final Object obj) {
        if(obj == this) {
            return true;
        }
        if(!(obj instanceof Set)) {
            return false;
        }
        
        final Set<?> s = (Set<?>)obj;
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
    public int hashCode() { //same as HashSet<E>.hashCode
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
    
    
    
    //SortedSet<E>
    public Comparator<? super E> comparator() {
        return comparator;
    }
    
    public E first() throws NoSuchElementException {
        try {
            return list.get(0);
        } catch(final IndexOutOfBoundsException ex) {
            throw new NoSuchElementException(ex.getMessage());
        }
    }
    
    public E last() throws NoSuchElementException {
        try {
            return list.get(list.size()-1);
        } catch(final IndexOutOfBoundsException ex) {
            throw new NoSuchElementException(ex.getMessage());
        }
    }
    
    
    
    //NavigableSet<E>
    public E lower(final E e) {
        final int index = search(e);
        try {
            return list.get(index>=0 ? index-1 : -index-2);
        } catch(final IndexOutOfBoundsException  ex) {
            return null;
        }
    }
    
    public E floor(final E e) {
        final int index = search(e);
        try {
            return list.get(index>=0 ? index : -index-2);
        } catch(final IndexOutOfBoundsException  ex) {
            return null;
        }
    }
    
    public E ceiling(final E e) {
        final int index = search(e);
        try {
            return list.get(index>=0 ? index : -index-1);
        } catch(final IndexOutOfBoundsException  ex) {
            return null;
        }
    }
    
    public E higher(final E e) {
        final int index = search(e);
        try {
            return list.get(index>=0 ? index+1 : -index-1);
        } catch(final IndexOutOfBoundsException  ex) {
            return null;
        }
    }
    
    public E pollFirst() {
        return !list.isEmpty() ? list.remove(0) : null;
    }
    
    public E pollLast() {
        return !list.isEmpty() ? list.remove(list.size()-1) : null;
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
