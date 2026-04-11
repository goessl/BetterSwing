package betterswing.tables;

import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.function.BiConsumer;
import java.util.function.Function;



public class Column<T, V> extends UnmodifiableColumn<T, V> {
    
    private final BiConsumer<T, V> setter;
    
    
    
    public Column(final PropertyDescriptor descriptor) {
        super(descriptor);
        setter = descriptor.getWriteMethod()==null ? null : (final T row, final V value) -> {
            try {
                descriptor.getWriteMethod().invoke(row, value);
            } catch(final IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
                throw new RuntimeException(ex);
            }
        };
    }
    
    public Column(final String name, final Class<V> type, final Function<T, V> getter) {
        this(name, type, getter, null);
    }
    
    public Column(final String name, final Class<V> type, final Function<T, V> getter, final BiConsumer<T, V> setter) {
        super(name, type, getter);
        this.setter = setter;
    }
    
    
    
    public BiConsumer<T, V> getSetter() { return setter; }
    
    public boolean isEditable() { return setter != null; }
}
