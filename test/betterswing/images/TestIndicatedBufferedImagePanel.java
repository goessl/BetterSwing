package betterswing.images;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;



public class TestIndicatedBufferedImagePanel {
    public static void main(final String[] args) throws IOException {
        final BufferedImage bufferedImage = ImageIO.read(
                TestIndicatedBufferedImagePanel.class.getResource("bitmap.bmp")
        );
        IndicatedBufferedImagePanel.showDialog(null, "IndicatedBufferedImagePanel", bufferedImage);
        IndicatedBufferedImagePanel.showDialog(null, "IndicatedBufferedImagePanel", null);
    }
}
