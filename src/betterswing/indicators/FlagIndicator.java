package betterswing.indicators;

import java.util.Objects;
import java.util.function.Function;
import javax.swing.JComponent;



public class FlagIndicator extends StateIndicator<Boolean> {
    
    public static final boolean DEFAULT_FLAG = false;
    
    
    
    public FlagIndicator(final JComponent component,
                         final IndicatorPosition position,
                         final String string)
            throws NullPointerException, IllegalStateException {
        this(component, position, string, DEFAULT_FLAG);
    }
    
    public FlagIndicator(final JComponent component,
                         final IndicatorPosition position,
                         final String string,
                         final boolean flag)
            throws NullPointerException, IllegalStateException {
        super(component, position, flagToString(string), flag);
    }
    
    private static Function<Boolean, String> flagToString(final String string)
            throws NullPointerException {
        Objects.requireNonNull(string);
        return (final Boolean f) -> f!=null&&f ? string : null;
    }
    
    
    
    public boolean isFlag() {
        final Boolean f = getState();
        return f!=null && f;
    }
    
    public void setFlag(final boolean flag) {
        setState(flag);
    }
}
