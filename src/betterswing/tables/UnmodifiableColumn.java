package betterswing.tables;

import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;



public class UnmodifiableColumn<T, V> {
    
    private final String name;
    private final Class<V> type;
    private final Function<T, V> getter;
    
    
    
    public UnmodifiableColumn(final PropertyDescriptor descriptor) {
        this(
            descriptor.getDisplayName(),
            (Class<V>)descriptor.getPropertyType(),
            (final T row) -> {
                try {
                    return (V)descriptor.getReadMethod().invoke(row);
                } catch(final IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
                    throw new RuntimeException(ex);
                }}
        );
    }
    
    public UnmodifiableColumn(final String name, final Class<V> type, final Function<T, V> getter) {
        this.name = name;
        this.type = type;
        this.getter = getter;
    }
    
    
    
    public String getName() { return name; }
    public Class<V> getType() { return type; }
    public Function<T, V> getGetter() { return getter; }
}
