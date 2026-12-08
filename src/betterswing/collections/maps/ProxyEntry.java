package betterswing.collections.maps;

import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.function.BiConsumer;



public class ProxyEntry<K, V> extends SimpleEntry<K, V> {
    
    private final BiConsumer<V, V> listener;
    
    
    
    public ProxyEntry(final Entry<K, V> entry, final BiConsumer<V, V> listener) {
        super(entry);
        this.listener = listener;
    }
    
    public ProxyEntry(final K key, final V value, final BiConsumer<V, V> listener) {
        super(key, value);
        this.listener = listener;
    }
    
    
    
    @Override
    public V setValue(final V value) {
        final V old = getValue();
        super.setValue(value);
        if(listener != null) {
            listener.accept(old, value);
        }
        return old;
    }
}
