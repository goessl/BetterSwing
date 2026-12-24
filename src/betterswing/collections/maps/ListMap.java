package betterswing.collections.maps;

import betterswing.collections.lists.ArrayListModel;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import javax.swing.ListModel;
import javax.swing.event.ListDataListener;



public class ListMap<K, V> extends AbstractMap<K, V> implements ListModel<Entry<K, V>> {
    
    protected final ArrayListModel<Entry<K, V>> list = new ArrayListModel<>();
    
    
    
    public ListMap() {
    }
    
    public ListMap(final Map<? extends K, ? extends V> m) {
        addEntries(new LinkedHashMap<>(m));
    }
    
    private void addEntries(final Map<K, V> m) {
        final List<Entry<K, V>> added = new ArrayList<>(m.size());
        for(final Entry<K, V> e : m.entrySet()) {
            added.add(new SimpleImmutableEntry<>(e));
        }
        list.addAll(added);
    }
    
    
    
    //List<Entry<K, V>> enabling only retrieval & removal
    public Entry<K, V> getAt(final int index) throws IndexOutOfBoundsException {
        return list.get(index);
    }
    
    public Entry<K, V> removeAt(final int index) throws IndexOutOfBoundsException {
        return list.remove(index);
    }
    
    public int indexOf(final Object key) {
        for(int i=0; i<list.size(); ++i) {
            if(Objects.equals(list.get(i).getKey(), key)) {
                return i;
            }
        }
        return -1;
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
        return indexOf(key) >= 0;
    }
    
    
    @Override
    public V get(final Object key) {
        final int index = indexOf(key);
        return index>=0 ? list.get(index).getValue() : null;
    }
    
    
    @Override
    public V put(final K key, final V value) {
        final int index = indexOf(key);
        if(index >= 0) {
            final Entry<K, V> old = list.get(index);
            list.set(index, new SimpleImmutableEntry<>(old.getKey(), value));
            return old.getValue();
        } else {
            list.add(new SimpleImmutableEntry<>(key, value));
            return null;
        }
    }
    
    @Override
    public void putAll(final Map<? extends K, ? extends V> m) {
        final Map<K, V> added = new LinkedHashMap<>();
        for(final Entry<? extends K, ? extends V> e : m.entrySet()) {
            final int index = indexOf(e.getKey());
            if(index >= 0) {
                list.set(index, new SimpleImmutableEntry<>(list.get(index).getKey(), e.getValue()));
            } else {
                added.put(e.getKey(), e.getValue());
            }
        }
        addEntries(added);
    }
    
    @Override
    public void replaceAll(final BiFunction<? super K, ? super V, ? extends V> function) throws NullPointerException {
        Objects.requireNonNull(function);
        list.replaceAll((final Entry<K, V> entry) -> {
            return new SimpleImmutableEntry<>(entry.getKey(), function.apply(entry.getKey(), entry.getValue()));
        });
    }
    
    
    @Override
    public V remove(final Object key) {
        final int index = indexOf(key);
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
