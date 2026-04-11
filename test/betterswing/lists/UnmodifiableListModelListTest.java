package betterswing.lists;

import java.awt.BorderLayout;
import java.util.Arrays;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JScrollPane;



public class UnmodifiableListModelListTest {
    public static void main(final String[] args) {
        final UnmodifiableListModelList<String> people = new UnmodifiableListModelList<>(Arrays.asList(
                "Hansi",
                "Lissi",
                "Peter",
                "Gudrun",
                "Manfred"
        ));
        
        final JFrame frame = new JFrame("ListModelList");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new JScrollPane(new JList<>(people)), BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
    }
}
