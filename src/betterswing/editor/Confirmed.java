package betterswing.editor;

import java.util.NoSuchElementException;



public final class Confirmed<T> {
    
    private final boolean present;
    private final T value;
    
    
    
    public Confirmed() {
        this(false, null);
    }
    
    public Confirmed(final T value) {
        this(true, value);
    }
    
    private Confirmed(final boolean present, final T value) {
        this.present = present;
        this.value = value;
    }
    
    
    
    public boolean isPresent() {
        return present;
    }
    
    public boolean isEmpty() {
        return !present;
    }
    
    public T get() {
        if(!present) {
            throw new NoSuchElementException("Nothing confirmed");
        }
        return value;
    }
}
