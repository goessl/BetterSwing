package betterswing.images;

import betterswing.indicators.IndicatorPosition;
import betterswing.indicators.NullIndicator;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.image.BufferedImage;
import javax.swing.JDialog;
import javax.swing.WindowConstants;



public class IndicatedBufferedImagePanel extends BufferedImagePanel {
    
    private final NullIndicator nullIndicator;
    
    
    
    public IndicatedBufferedImagePanel() {
        this(DEFAULT_IMAGE);
    }
    
    public IndicatedBufferedImagePanel(final BufferedImage bufferedImage) {
        super(bufferedImage);
        nullIndicator = new NullIndicator(this, IndicatorPosition.CENTER, bufferedImage==null);
    }
    
    
    
    @Override
    public void setBufferedImage(final BufferedImage bufferedImage) {
        super.setBufferedImage(bufferedImage);
        nullIndicator.setNull(bufferedImage == null);
    }
    
    
    
    public static void showDialog(final Frame parent, final String title, final BufferedImage bufferedImage) {
        showDialog(parent, title, false, bufferedImage);
    }
    
    public static void showDialog(final Frame parent, final String title, final boolean modal, final BufferedImage bufferedImage) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new IndicatedBufferedImagePanel(bufferedImage), BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
