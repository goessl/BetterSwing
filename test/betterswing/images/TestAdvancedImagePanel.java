package betterswing.images;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;



public class TestAdvancedImagePanel {
    public static void main(final String[] args) throws IOException {
        final BufferedImage bufferedImage = ImageIO.read(TestAdvancedImagePanel.class.getResource("bitmap.bmp"));
        AdvancedImagePanel.showDialog(null, "AdvancedImagePanel", bufferedImage);
        AdvancedImagePanel.showDialog(null, "AdvancedImagePanel", null);

        //AdvancedImagePanel.showDialog(null, null, bufferedImage);
    }
}
