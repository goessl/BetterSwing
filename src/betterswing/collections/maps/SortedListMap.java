package betterswing.collections.maps;

import betterswing.collections.lists.ArrayListModel;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import javax.swing.ListModel;
import javax.swing.event.ListDataListener;



public class SortedListMap<K, V> extends AbstractMap<K, V> implements ListModel<Entry<K, V>> {

    private final ArrayListModel<Entry<K, V>> list = new ArrayListModel<>();
    private final Comparator<? super K> comparator;



    public SortedListMap() {
        this(Collections.<K, V>emptyMap(), null);
    }

    public SortedListMap(final Comparator<? super K> comparator) {
        this(Collections.<K, V>emptyMap(), comparator);
    }

    public SortedListMap(final Map<? extends K, ? extends V> m) {
        this(m, null);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public SortedListMap(final Map<? extends K, ? extends V> m, final Comparator<? super K> comparator) throws NullPointerException {
        this.comparator = comparator!=null ? comparator : (Comparator)Comparator.naturalOrder();
        putAll(Objects.requireNonNull(m));
    }



    //List<Entry<K, V>> enabling only removal
    public Entry<K, V> getAt(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }

    public Entry<K, V> removeAt(final int index) throws IndexOutOfBoundsException {
        return list.remove(index);
    }

    //like Collections.binarySearch: index if found, else -(insertion point)-1
    @SuppressWarnings("unchecked")
    public int search(final Object key) throws ClassCastException {
        return Collections.binarySearch(
                list,
                new SimpleImmutableEntry<K, V>((K)key, null),
                Entry.<K, V>comparingByKey(comparator)
        );
    }

    public int indexOf(final Object key) {
        try {
            return Math.max(search(key), -1);
        } catch(final ClassCastException ex) {
            return -1;
        }
    }



    //Map<K, V>
    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean containsKey(final Object key) {
        return search(key) >= 0;
    }


    @Override
    public V get(final Object key) {
        final int index = search(key);
        return index>=0 ? list.get(index).getValue() : null;
    }


    @Override
    public V put(final K key, final V value) {
        final int index = search(key);
        if(index >= 0) {
            //keeps the stored key like TreeMap (may differ if the comparator isn't consistent with equals)
            final Entry<K, V> old = list.get(index);
            list.set(index, new SimpleImmutableEntry<>(old.getKey(), value));
            return old.getValue();
        }
        if(list.isEmpty()) {
            //binarySearch compares nothing on an empty list,
            //check type and null like TreeMap.put does
            comparator.compare(key, key);
        }
        list.add(-index-1, new SimpleImmutableEntry<>(key, value));
        return null;
    }

    //keys stay the same, so the order does too
    @Override
    public void replaceAll(final BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        for(int i=0; i<list.size(); ++i) {
            final Entry<K, V> e = list.get(i);
            list.set(i, new SimpleImmutableEntry<>(e.getKey(), function.apply(e.getKey(), e.getValue())));
        }
    }


    @Override
    public V remove(final Object key) {
        final int index = search(key);
        return index>=0 ? list.remove(index).getValue() : null;
    }

    @Override
    public void clear() {
        list.clear();
    }


    @Override
    public Set<Entry<K, V>> entrySet() {
        return new AbstractSet<Entry<K, V>>() {
            @Override
            public int size() {
                return list.size();
            }

            @Override
            public Iterator<Entry<K, V>> iterator() {
                return new Iterator<Entry<K, V>>() {
                    private final ListIterator<Entry<K, V>> iterator = list.listIterator();

                    @Override
                    public boolean hasNext() {
                        return iterator.hasNext();
                    }

                    @Override
                    public Entry<K, V> next() {
                        final Entry<K, V> entry = iterator.next();
                        final int index = iterator.previousIndex();
                        return new ProxyEntry<>(
                                entry,
                                (final V old, final V value) -> {
                                    list.set(index, new SimpleImmutableEntry<>(entry.getKey(), value));
                                }
                        );
                    }

                    @Override
                    public void remove() {
                        iterator.remove();
                    }
                };
            }
        };
    }



    //SortedMap<K, V>
    public Comparator<? super K> comparator() {
        return comparator;
    }

    public K firstKey() throws NoSuchElementException {
        try {
            return list.get(0).getKey();
        } catch(final IndexOutOfBoundsException ex) {
            throw new NoSuchElementException(ex.getMessage());
        }
    }

    public K lastKey() throws NoSuchElementException {
        try {
            return list.get(list.size()-1).getKey();
        } catch(final IndexOutOfBoundsException ex) {
            throw new NoSuchElementException(ex.getMessage());
        }
    }



    //NavigableMap<K, V>
    //returned entries are the stored immutable ones, like TreeMap's snapshots
    private Entry<K, V> getAtOrNull(final int index) {
        try {
            return list.get(index);
        } catch(final IndexOutOfBoundsException ex) {
            return null;
        }
    }

    private static <K> K keyOrNull(final Entry<K, ?> entry) {
        return entry!=null ? entry.getKey() : null;
    }

    public Entry<K, V> firstEntry() {
        return getAtOrNull(0);
    }

    public Entry<K, V> lastEntry() {
        return getAtOrNull(list.size()-1);
    }

    public Entry<K, V> lowerEntry(final K key) {
        final int index = search(key);
        return getAtOrNull(index>=0 ? index-1 : -index-2);
    }

    public Entry<K, V> floorEntry(final K key) {
        final int index = search(key);
        return getAtOrNull(index>=0 ? index : -index-2);
    }

    public Entry<K, V> ceilingEntry(final K key) {
        final int index = search(key);
        return getAtOrNull(index>=0 ? index : -index-1);
    }

    public Entry<K, V> higherEntry(final K key) {
        final int index = search(key);
        return getAtOrNull(index>=0 ? index+1 : -index-1);
    }

    public K lowerKey(final K key) {
        return keyOrNull(lowerEntry(key));
    }

    public K floorKey(final K key) {
        return keyOrNull(floorEntry(key));
    }

    public K ceilingKey(final K key) {
        return keyOrNull(ceilingEntry(key));
    }

    public K higherKey(final K key) {
        return keyOrNull(higherEntry(key));
    }

    public Entry<K, V> pollFirstEntry() {
        return !list.isEmpty() ? list.remove(0) : null;
    }

    public Entry<K, V> pollLastEntry() {
        return !list.isEmpty() ? list.remove(list.size()-1) : null;
    }



    //ListModel<Entry<K, V>>
    @Override
    public int getSize() {
        return list.getSize();
    }

    @Override
    public Entry<K, V> getElementAt(final int index) throws IndexOutOfBoundsException {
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
