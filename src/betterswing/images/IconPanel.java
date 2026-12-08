package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Frame;
import javax.swing.Icon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;



public class IconPanel extends JPanel {
    
    public static final Icon DEFAULT_ICON = null;
    public static final String DEFAULT_NULL_INDICATION = null;
    
    private final JLabel label;
    private String nullIndication;
    
    
    
    public IconPanel() {
        this(DEFAULT_ICON, DEFAULT_NULL_INDICATION);
    }
    
    public IconPanel(final Icon icon) {
        this(icon, DEFAULT_NULL_INDICATION);
    }
    
    public IconPanel(final String nullIndication) {
        this(DEFAULT_ICON, nullIndication);
    }
    
    public IconPanel(final Icon icon, final String nullIndication) {
        super(new BorderLayout());
        this.nullIndication = nullIndication;
        label = new JLabel(textOf(icon), icon, SwingConstants.CENTER);
        label.setEnabled(isEnabled() && (icon!=null || nullIndication==null));
        add(label, BorderLayout.CENTER);
    }
    
    
    
    private String textOf(final Icon icon) {
        return icon!=null ? null : nullIndication;
    }
    
    
    
    public String getNullIndication() {
        return nullIndication;
    }
    
    @Override
    public void setEnabled(final boolean enabled) {
        super.setEnabled(enabled);
        label.setEnabled(enabled && (label.getIcon()!=null || nullIndication==null));
    }
    
    public void setIcon(final Icon icon) {
        label.setIcon(icon);
        label.setText(textOf(icon));
        label.setEnabled(isEnabled() && (icon!=null || nullIndication==null));
    }
    
    public void setNullIndication(final String nullIndication) {
        this.nullIndication = nullIndication;
        label.setText(textOf(label.getIcon()));
        label.setEnabled(isEnabled() && (label.getIcon()!=null || nullIndication==null));
    }
    
    
    
    public static void showDialog(final Frame parent, final String title, final Icon icon, final String nullIndication) {
        showDialog(parent, title, false, icon, nullIndication);
    }
    
    public static void showDialog(final Frame parent, final String title, final boolean modal, final Icon icon, final String nullIndication) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new IconPanel(icon, nullIndication), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
