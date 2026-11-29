package betterswing.indicators;

import java.util.Objects;
import javax.swing.JComponent;



public class FlagIndicator {
    
    public static final boolean DEFAULT_FLAG = false;
    
    private final StringIndicator stringIndicator;
    private final String string;
    private boolean flag;
    
    
    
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
        
        this.string = Objects.requireNonNull(string);
        this.flag = flag;
        stringIndicator = new StringIndicator(
                component,
                position,
                flag ? string : null
        );
    }
    
    
    
    public boolean isFlag() {
        return flag;
    }
    
    public void setFlag(final boolean flag) {
        this.flag = flag;
        stringIndicator.setString(flag ? string : null);
    }
}
