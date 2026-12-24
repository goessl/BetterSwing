package betterswing.collections.maps;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.TreeMap;



public class SortedListMap<K, V> extends ListMap<K, V> {
    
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
        
        final Map<K, V> sorted = new TreeMap<>(this.comparator);
        sorted.putAll(Objects.requireNonNull(m));
        for(final Entry<K, V> e : sorted.entrySet()) {
            list.add(new SimpleImmutableEntry<>(e));
        }
    }
    
    
    
    //List<Entry<K, V>> enabling only retrieval & removal
    //like Collections.binarySearch: index if found, else -(insertion point)-1
    @SuppressWarnings("unchecked")
    public int search(final Object key) throws ClassCastException {
        return Collections.binarySearch(
                list,
                new SimpleImmutableEntry<>((K)key, null),
                Entry.comparingByKey(comparator)
        );
    }
    
    private Entry<K, V> getAtOrNull(final int index) {
        try {
            return list.get(index);
        } catch(final IndexOutOfBoundsException ex) {
            return null;
        }
    }
    
    @Override
    public int indexOf(final Object key) {
        try {
            return Math.max(search(key), -1);
        } catch(final ClassCastException ex) {
            return -1;
        }
    }
    
    
    
    //Map<K, V>
    @Override
    public V put(final K key, final V value) {
        final int index = search(key);
        if(index >= 0) {
            final Entry<K, V> old = list.get(index);
            list.set(index, new SimpleImmutableEntry<>(old.getKey(), value));
            return old.getValue();
        } else {
            if(list.isEmpty()) {
                //binarySearch compares nothing on an empty list,
                //check type and null like TreeMap.put does
                comparator.compare(key, key);
            }
            list.add(-index-1, new SimpleImmutableEntry<>(key, value));
            return null;
        }
    }
    
    @Override
    public void putAll(final Map<? extends K, ? extends V> m) {
        for(final Entry<? extends K, ? extends V> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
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
}
