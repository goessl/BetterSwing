package betterswing.text;

import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;



public class NullIndicator {
    private final JLabel label = new JLabel("<null>");
    
    public NullIndicator(final JTextComponent component) {
        component.setLayout(new BorderLayout());
        label.setHorizontalAlignment(SwingConstants.LEADING);
        label.setEnabled(false);
        component.add(label, BorderLayout.NORTH);
        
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
    
    public NullIndicator(final JComponent component) {
        component.setLayout(new BorderLayout());
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setEnabled(false);
        component.add(label, BorderLayout.NORTH);
    }
    
    
    
    public boolean isNull() {
        return label.isVisible();
    }
    
    public void setNull(final boolean isNull) {
        label.setVisible(isNull);
    }
}
