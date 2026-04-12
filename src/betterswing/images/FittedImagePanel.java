package betterswing.images;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JDialog;
import javax.swing.JPanel;



public class FittedImagePanel extends JPanel {
    
    private Image image;
    
    
    
    public FittedImagePanel() {
        image = null;
    }
    
    public FittedImagePanel(final Image image) {
        setImage(image);
    }
    
    public FittedImagePanel(final boolean isDoubleBuffered, final Image image) {
        super(isDoubleBuffered);
        setImage(image);
    }
    
    
    
    public Image getImage() {
        return image;
    }
    
    public void setImage(final Image image) {
        this.image = image;
        if(image != null) {
            setPreferredSize(new Dimension(image.getWidth(this), image.getHeight(this)));
        }
        repaint();
    }
    
    
    
    public static void showImageDialog(final Frame parent, final String title, final Image image) {
        final JDialog dialog = new JDialog(parent, title);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new FittedImagePanel(image), java.awt.BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
    
    public static void showImageDialog(final Frame parent, final String title, final boolean modal, final Image image) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new FittedImagePanel(image), java.awt.BorderLayout.CENTER);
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
            final int imageHeight = image.getHeight(this);
            final int imageWidth = image.getWidth(this);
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
