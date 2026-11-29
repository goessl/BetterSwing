package betterswing.indicators;

import javax.swing.JComponent;



public class NullIndicator extends FlagIndicator {
    
    public static final boolean DEFAULT_IS_NULL = true;
    
    
    
    public NullIndicator(final JComponent component,
                         final IndicatorPosition position)
            throws NullPointerException, IllegalStateException {
        this(component, position, DEFAULT_IS_NULL);
    }
    
    public NullIndicator(final JComponent component,
                         final IndicatorPosition position,
                         final boolean isNull)
            throws NullPointerException, IllegalStateException {
        super(component, position, "<null>", isNull);
    }
    
    
    
    public boolean isNull() {
        return isFlag();
    }
    
    public void setNull(final boolean isNull) {
        setFlag(isNull);
    }
}
