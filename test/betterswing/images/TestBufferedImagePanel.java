package betterswing.images;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;



public class TestBufferedImagePanel {
    public static void main(final String[] args) throws IOException {
        final BufferedImage bufferedImage = ImageIO.read(
                TestBufferedImagePanel.class.getResource("bitmap.bmp")
        );
        BufferedImagePanel.showDialog(null, "BufferedImagePanel", bufferedImage);
        BufferedImagePanel.showDialog(null, "BufferedImagePanel", null);
    }
}
