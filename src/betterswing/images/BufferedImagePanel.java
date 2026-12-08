package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;



public class BufferedImagePanel extends JPanel {
    
    public static final BufferedImage DEFAULT_IMAGE = null;
    
    private BufferedImage bufferedImage;
    
    
    
    public BufferedImagePanel() {
        this(DEFAULT_IMAGE);
    }
    
    public BufferedImagePanel(final BufferedImage bufferedImage) {
        this.bufferedImage = bufferedImage;
    }
    
    
    
    public BufferedImage getBufferedImage() {
        return bufferedImage;
    }
    
    public void setBufferedImage(final BufferedImage bufferedImage) {
        this.bufferedImage = bufferedImage;
        revalidate();
        repaint();
    }
    
    
    
    public static Dimension fitSize(final int imageWidth, final int imageHeight,
            final int areaWidth, final int areaHeight) {
        
        final long heightTimesImageWidth = (long)imageHeight * areaWidth;
        final long widthTimesImageHeight = (long)imageWidth * areaHeight;
        
        return heightTimesImageWidth <= widthTimesImageHeight
                ? new Dimension(areaWidth, roundedDivision(heightTimesImageWidth, imageWidth))
                : new Dimension(roundedDivision(widthTimesImageHeight, imageHeight), areaHeight);
    }
    
    private static int roundedDivision(final long dividend, final int divisor) {
        return (int)((dividend + divisor / 2) / divisor);
    }
    
    
    
    @Override
    public Dimension getPreferredSize() {
        return bufferedImage!=null && !isPreferredSizeSet()
                ? new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight())
                : super.getPreferredSize();
    }
    
    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);
        
        if(bufferedImage != null) {
            final Dimension size = fitSize(bufferedImage.getWidth(), bufferedImage.getHeight(), getWidth(), getHeight());
            
            final Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            
            g2.drawImage(bufferedImage, (getWidth()-size.width)/2, (getHeight()-size.height)/2,
                    size.width, size.height, null);
            g2.dispose();
        }
    }
    
    
    
    public static void showDialog(final Frame parent, final String title, final BufferedImage bufferedImage) {
        showDialog(parent, title, false, bufferedImage);
    }
    
    public static void showDialog(final Frame parent, final String title, final boolean modal, final BufferedImage bufferedImage) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new BufferedImagePanel(bufferedImage), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
