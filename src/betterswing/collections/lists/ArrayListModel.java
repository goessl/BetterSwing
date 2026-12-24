package betterswing.collections.lists;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.UnaryOperator;



public class ArrayListModel<E>
        extends AbstractListListModel<E> implements RandomAccess {
    
    private final List<E> list;
    
    
    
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
        fireElementAdded(this, index);
    }
    
    @Override
    public E set(final int index, final E element)
            throws IndexOutOfBoundsException {
        final E old = list.set(index, element);
        fireElementChanged(this, index);
        return old;
    }
    
    @Override
    public E remove(final int index) throws IndexOutOfBoundsException {
        final E old = list.remove(index);
        ++modCount;
        fireElementRemoved(this, index);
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
            fireIntervalAdded(this, index, index+added-1);
            return true;
        } else {
            return false;
        }
    }
    
    @Override
    public void replaceAll(final UnaryOperator<E> operator)
            throws NullPointerException {
        Objects.requireNonNull(operator);
        try {
            list.replaceAll(operator);
        } finally {
            //elements may have changed even if the operator throws
            if(!list.isEmpty()) {
                fireContentsChanged(this, 0, list.size()-1);
            }
        }
    }
    
    @Override
    protected void removeRange(final int fromIndex, final int toIndex) {
        if(fromIndex < toIndex) {
            list.subList(fromIndex, toIndex).clear();
            ++modCount;
            fireIntervalRemoved(this, fromIndex, toIndex-1);
        }
    }
    
    @Override
    public void clear() {
        final int size = size();
        if(size > 0) {
            list.clear();
            ++modCount;
            fireIntervalRemoved(this, 0, size-1);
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
}
