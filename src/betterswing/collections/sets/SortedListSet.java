package betterswing.collections.sets;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;



public class SortedListSet<E> extends ListSet<E> {
    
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
    
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SortedListSet(final Collection<? extends E> c, final Comparator<? super E> comparator) throws NullPointerException {
        this.comparator = comparator!=null ? comparator : (Comparator)Comparator.naturalOrder();
        
        final Set<E> sorted = new TreeSet<>(this.comparator);
        sorted.addAll(Objects.requireNonNull(c));
        list.addAll(sorted);
    }
    
    
    
    //List<E> enabling only retrieval & removal
    //like Collections.binarySearch: index if found, else -(insertion point)-1
    @SuppressWarnings("unchecked")
    public int search(final Object o) throws ClassCastException {
        return Collections.binarySearch(list, (E)o, comparator);
    }
    
    private E getAtOrNull(final int index) {
        try {
            return list.get(index);
        } catch(final IndexOutOfBoundsException ex) {
            return null;
        }
    }
    
    @Override
    public int indexOf(final Object o) {
        try {
            return Math.max(search(o), -1);
        } catch(final ClassCastException ex) {
            return -1;
        }
    }
    
    
    
    //Set<E>
    @Override
    public boolean contains(final Object o) {
        return indexOf(o) >= 0;
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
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
        } else {
            if(list.isEmpty()) {
                //binarySearch compares nothing on an empty list,
                //check type and null like TreeMap.put does
                comparator.compare(e, e);
            }
            list.add(-index-1, e);
            return true;
        }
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
        final int index = indexOf(o);
        if(index >= 0) {
            list.remove(index);
            return true;
        } else {
            return false;
        }
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        boolean r = false;
        //copy, c may be this set itself
        for(final Object e : c.toArray()) {
            r |= remove(e);
        }
        return r;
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
        return getAtOrNull(index>=0 ? index-1 : -index-2);
    }
    
    public E floor(final E e) {
        final int index = search(e);
        return getAtOrNull(index>=0 ? index : -index-2);
    }
    
    public E ceiling(final E e) {
        final int index = search(e);
        return getAtOrNull(index>=0 ? index : -index-1);
    }
    
    public E higher(final E e) {
        final int index = search(e);
        return getAtOrNull(index>=0 ? index+1 : -index-1);
    }
    
    public E pollFirst() {
        return !list.isEmpty() ? list.remove(0) : null;
    }
    
    public E pollLast() {
        return !list.isEmpty() ? list.remove(list.size()-1) : null;
    }
}
