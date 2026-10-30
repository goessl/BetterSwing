package betterswing.images;

import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;



public class TestImagePanel {
    public static void main(final String[] args) throws IOException {
        final Image image = ImageIO.read(TestImagePanel.class.getResource("bitmap.bmp"));
        ImagePanel.showImageDialog(null, null, image);
    }
}
