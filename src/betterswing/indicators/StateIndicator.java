package betterswing.indicators;

import java.util.Objects;
import java.util.function.Function;
import javax.swing.JComponent;



public class StateIndicator<S> {
    
    public static final Function<Object, String> DEFAULT_STATE_TO_STRING =
            s -> Objects.toString(s, null);
    
    private final StringIndicator stringIndicator;
    private final Function<? super S, String> stateToString;
    private S state;
    
    
    
    public StateIndicator(final JComponent component,
                          final IndicatorPosition position)
            throws NullPointerException, IllegalStateException {
        this(component, position, DEFAULT_STATE_TO_STRING, null);
    }
    
    public StateIndicator(final JComponent component,
                          final IndicatorPosition position,
                          final S state)
            throws NullPointerException, IllegalStateException {
        this(component, position, DEFAULT_STATE_TO_STRING, state);
    }
    
    public StateIndicator(final JComponent component,
                          final IndicatorPosition position,
                          final Function<? super S, String> stateToString)
            throws NullPointerException, IllegalStateException {
        this(component, position, stateToString, null);
    }
    
    public StateIndicator(final JComponent component,
                          final IndicatorPosition position,
                          final Function<? super S, String> stateToString,
                          final S state)
            throws NullPointerException, IllegalStateException {
        
        this.state = state;
        this.stateToString = Objects.requireNonNull(stateToString);
        stringIndicator = new StringIndicator(
                component, position, stateToString.apply(state)
        );
    }
    
    
    
    public S getState() {
        return state;
    }
    
    public void setState(final S state) {
        this.state = state;
        stringIndicator.setString(stateToString.apply(state));
    }
}
