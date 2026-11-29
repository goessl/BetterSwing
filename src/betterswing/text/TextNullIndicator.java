package betterswing.text;

import betterswing.indicators.IndicatorPosition;
import betterswing.indicators.NullIndicator;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Objects;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;



public class TextNullIndicator extends NullIndicator {
    
    private final JTextComponent component;
    
    
    
    public TextNullIndicator(final JTextComponent component,
                             final IndicatorPosition position)
            throws NullPointerException, IllegalStateException {
        this(
            component,
            position,
            Objects.requireNonNull(component).getText().isEmpty()
        );
    }
    
    public TextNullIndicator(final JTextComponent component,
                             final IndicatorPosition position,
                             final boolean isNull)
            throws NullPointerException, IllegalStateException {
        
        super(component, position, checkIllegalState(component, isNull));
        
        this.component = component;
        
        component.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(final DocumentEvent e) {
                setNull(false);
            }
            @Override
            public void removeUpdate(final DocumentEvent e) { }
            @Override
            public void changedUpdate(final DocumentEvent e) { }
        });
        
        component.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(final KeyEvent e) {
                if((e.getKeyCode()==KeyEvent.VK_BACK_SPACE
                        || e.getKeyCode()==KeyEvent.VK_DELETE)
                        && component.getText().isEmpty()
                        && component.isEditable() && component.isEnabled()) {
                    setNull(true);
                    e.consume();
                }
            }
        });
    }
    
    private static boolean checkIllegalState(final JTextComponent component,
                                             final boolean isNull)
            throws IllegalStateException {
        if(isNull && !component.getText().isEmpty()) {
            throw new IllegalStateException("Document is not empty");
        }
        return isNull;
    }
    
    
    
    public String getText() {
        return isNull() ? null : component.getText();
    }
    
    @Override
    public void setFlag(final boolean flag) {
        super.setFlag(flag);
        if(flag) {
            component.setText("");
        }
    }
}
