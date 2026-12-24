package betterswing.editor;

import java.util.Objects;
import javax.swing.JComponent;



public final class InvalidInputException extends Exception {
    
    private final JComponent component;
    
    
    
    public InvalidInputException(
            final String message,
            final JComponent component,
            final Throwable cause)
            throws NullPointerException {
        super(message, cause);
        this.component = Objects.requireNonNull(component);
    }
    
    
    
    public JComponent getComponent() {
        return component;
    }
}
