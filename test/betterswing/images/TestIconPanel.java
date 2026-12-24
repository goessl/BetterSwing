package betterswing.images;

import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;



public class TestIconPanel {
    public static void main(final String[] args) throws IOException {
        final Icon icon = new ImageIcon(ImageIO.read(
                TestIconPanel.class.getResource("bitmap.bmp")
        ));
        IconPanel.showDialog(null, "IconPanel", icon, null);
        IconPanel.showDialog(null, "IconPanel", icon, "<null>");
        IconPanel.showDialog(null, "IconPanel", null, null);
        IconPanel.showDialog(null, "IconPanel", null, "<null>");
    }
}
