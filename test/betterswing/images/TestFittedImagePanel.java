package betterswing.images;

import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;



public class TestFittedImagePanel {
    public static void main(final String[] args) throws IOException {
        final Image image = ImageIO.read(TestFittedImagePanel.class.getResource("bitmap.bmp"));
        FittedImagePanel.showImageDialog(null, null, image);
    }
}
