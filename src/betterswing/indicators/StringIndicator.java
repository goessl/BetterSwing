package betterswing.indicators;

import java.awt.BorderLayout;
import java.util.Objects;
import javax.swing.JComponent;
import javax.swing.JLabel;



public class StringIndicator {
    
    public static final String DEFAULT_STRING = null;
    
    private final JLabel label;
    
    
    
    public StringIndicator(final JComponent component,
                           final IndicatorPosition position)
            throws NullPointerException, IllegalStateException {
        this(component, position, DEFAULT_STRING);
    }
    
    public StringIndicator(final JComponent component,
                           final IndicatorPosition position,
                           final String string)
            throws NullPointerException, IllegalStateException {
        
        Objects.requireNonNull(component);
        Objects.requireNonNull(position);
        if(component.getClientProperty(StringIndicator.class) != null) {
            throw new IllegalStateException("Component already has an indicator");
        }
        component.putClientProperty(StringIndicator.class, this);
        
        label = new JLabel(string, position.alignment);
        label.setEnabled(false);
        label.setVisible(string != null);
        
        component.setLayout(new BorderLayout());
        component.add(label, position.constraint);
    }
    
    
    
    public String getString() {
        return label.getText();
    }
    
    public void setString(final String string) {
        label.setText(string);
        label.setVisible(string != null);
    }
}
