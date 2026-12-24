package betterswing.collections.tables;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;



public class Column<T, V> implements Function<T, V>, BiConsumer<T, V> {
    
    private final String name;
    private final Class<V> type;
    private final Function<? super T, ? extends V> getter;
    private final BiConsumer<? super T, ? super V> setter;
    
    
    
    public Column(
            final String name,
            final Class<V> type,
            final Function<? super T, ? extends V> getter)
            throws NullPointerException {
        this(name, type, getter, null);
    }
    
    public Column(
            final String name,
            final Class<V> type,
            final Function<? super T, ? extends V> getter,
            final BiConsumer<? super T, ? super V> setter)
            throws NullPointerException {
        this.name = name;
        this.type = Objects.requireNonNull(type);
        this.getter = Objects.requireNonNull(getter);
        this.setter = setter;
    }
    
    
    
    public static <T> List<? extends Column<T, ?>> ofBean(final Class<T> type)
            throws IntrospectionException, NullPointerException {
        return ofBean(type, false, false);
    }
    
    public static <T> List<? extends Column<T, ?>> ofBean(
            final Class<T> type,
            final boolean editable,
            final boolean allowNullRows)
            throws IntrospectionException, NullPointerException {
        
        final List<Column<T, ?>> columns = new ArrayList<>();
        for(final PropertyDescriptor descriptor :
                Introspector.getBeanInfo(type, Object.class)
                        .getPropertyDescriptors()) {
            if(descriptor.getReadMethod() != null) {
                columns.add(new Column<>(descriptor, editable, allowNullRows));
            }
        }
        return columns;
    }
    
    @SuppressWarnings("unchecked")
    public Column(
            final PropertyDescriptor descriptor,
            final boolean editable,
            final boolean allowNullRows)
            throws NullPointerException, IllegalArgumentException {
        
        Objects.requireNonNull(descriptor);
        
        this.name = descriptor.getDisplayName();
        
        //box primitive types
        this.type = (Class<V>)MethodType.methodType(
                descriptor.getPropertyType()).wrap().returnType();
        
        final Method readMethod = descriptor.getReadMethod();
        if(readMethod == null) {
            throw new IllegalArgumentException("Property "
                    + descriptor.getDisplayName() + " is not readable");
        }
        final Function<T, V> getter = (final T row) -> {
            try {
                return (V)readMethod.invoke(row);
            } catch(final InvocationTargetException ex) {
                //let deeper exception bubble through
                if(ex.getCause() instanceof RuntimeException) {
                    throw (RuntimeException)ex.getCause();
                }
                throw new RuntimeException(ex.getCause());
            } catch(final IllegalAccessException ex) {
                throw new RuntimeException(ex);
            }
        };
        if(allowNullRows) {
            this.getter = (final T row) -> row==null ? null : getter.apply(row);
        } else {
            this.getter = getter;
        }
        
        final Method writeMethod = editable ?
                descriptor.getWriteMethod() : null;
        if(writeMethod == null) {
            this.setter = null;
        } else {
            this.setter = (final T row, final V value) -> {
                try {
                    writeMethod.invoke(row, value);
                } catch(final InvocationTargetException ex) {
                    //let deeper exception bubble through
                    if(ex.getCause() instanceof RuntimeException) {
                        throw (RuntimeException)ex.getCause();
                    }
                    throw new RuntimeException(ex.getCause());
                } catch(final IllegalAccessException ex) {
                    throw new RuntimeException(ex);
                }
            };
        }
    }
    
    
    
    public String getName() {
        return name;
    }
    
    public Class<V> getType() {
        return type;
    }
    
    
    public boolean isEditable() {
        return setter != null;
    }
    
    @Override
    public V apply(final T t) throws NullPointerException, RuntimeException {
        return getter.apply(t);
    }
    
    @Override
    public void accept(final T t, final V v)
            throws UnsupportedOperationException, NullPointerException,
            RuntimeException {
        if(setter == null) {
            throw new UnsupportedOperationException(
                    "Column " + getName() + " is not editable"
            );
        }
        setter.accept(t, v);
    }
}
