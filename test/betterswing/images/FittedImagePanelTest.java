package betterswing.images;

import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;



public class FittedImagePanelTest {
    public static void main(String[] args) throws IOException {
        final Image image = ImageIO.read(FittedImagePanelTest.class.getResource("bitmap.bmp"));
        FittedImagePanel.showImageDialog(null, null, image);
    }
}
