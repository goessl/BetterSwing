package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class ImagePanel extends JPanel {
    
    private final JLabel label = new JLabel();
    
    
    
    public ImagePanel() {
        add(label);
    }
    
    public ImagePanel(final Image image) {
        add(label, BorderLayout.CENTER);
        setImage(image);
    }
    
    public ImagePanel(final boolean isDoubleBuffered, final Image image) {
        super(isDoubleBuffered);
        add(label, BorderLayout.CENTER);
        setImage(image);
    }
    
    
    
    public void setImage(final Image image) {
        label.setIcon(image!=null ? new ImageIcon(image) : null);
        revalidate();
        repaint();
    }
    
    
    
    public static void showImageDialog(final Frame parent, final String title, final Image image) {
        final JDialog dialog = new JDialog(parent, title);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new ImagePanel(image), java.awt.BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
    
    public static void showImageDialog(final Frame parent, final String title, final boolean modal, final Image image) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new ImagePanel(image), java.awt.BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
