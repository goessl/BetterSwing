package betterswing.images;

import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;



public class ImagePanelTest {
    public static void main(String[] args) throws IOException {
        final Image image = ImageIO.read(ImagePanelTest.class.getResource("bitmap.bmp"));
        ImagePanel.showImageDialog(null, null, image);
    }
}
