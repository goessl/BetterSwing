package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;



public class FittedImagePanel extends JPanel {
    
    public static final Image DEFAULT_IMAGE = null;
    
    private Image image;
    
    
    
    public FittedImagePanel() {
        this(DEFAULT_IMAGE);
    }
    
    public FittedImagePanel(final Image image) {
        updateImage(image);
    }
    
    
    
    private void updateImage(final Image image) {
        this.image = image;
        setPreferredSize(image != null
                ? new Dimension(image.getWidth(null), image.getHeight(null))
                : null);
        revalidate();
        repaint();
    }
    
    
    
    public Image getImage() {
        return image;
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
        dialog.getContentPane().add(new FittedImagePanel(image), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
    
    
    
    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);
        
        if(image != null) {
            final int panelHeight = getHeight();
            final int panelWidth = getWidth();
            final int imageHeight = image.getHeight(null);
            final int imageWidth = image.getWidth(null);
            if(imageWidth<=0 || imageHeight<=0) {
                return;
            }
            
            final Graphics2D g2 = (Graphics2D)g.create();
            
            final double scale = Math.min((double)panelHeight/imageHeight, (double)panelWidth/imageWidth);
            final int drawHeight = (int)Math.floor(scale * imageHeight);
            final int drawWidth = (int)Math.floor(scale * imageWidth);
            final int y = (panelHeight - drawHeight) / 2;
            final int x = (panelWidth - drawWidth) / 2;
            
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.drawImage(image, x, y, drawWidth, drawHeight, this);
            g2.dispose();
        }
    }
}
