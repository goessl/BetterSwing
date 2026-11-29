package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class ImagePanel extends JPanel {
    
    public static final Image DEFAULT_IMAGE = null;
    
    private final JLabel label;
    
    
    
    public ImagePanel() {
        this(DEFAULT_IMAGE);
    }
    
    public ImagePanel(final Image image) {
        super(new BorderLayout());
        
        label = new JLabel((String)null, SwingConstants.CENTER);
        add(label, BorderLayout.CENTER);
        
        updateImage(image);
    }
    
    
    
    private void updateImage(final Image image) {
        if(image != null) {
            label.setIcon(new ImageIcon(image));
            label.setText(null);
            label.setEnabled(true);
        } else {
            label.setIcon(null);
            label.setText("<null>");
            label.setEnabled(false);
        }
        revalidate();
        repaint();
    }
    
    
    
    public void setImage(final Image image) {
        updateImage(image);
    }
    
    
    
    public static void showImageDialog(final Frame parent, final String title, final Image image) {
        showImageDialog(parent, title, false, image);
    }
    
    public static void showImageDialog(final Frame parent, final String title, final boolean modal, final Image image) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new ImagePanel(image), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
