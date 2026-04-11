package betterswing.tables;

import java.awt.BorderLayout;
import java.beans.IntrospectionException;
import java.time.LocalDate;
import java.util.Arrays;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;



public class UnmodifiableListTableTest {
    public static void main(final String[] args) {
        final UnmodifiableListTable<LocalDate> dates;
        try {
            dates = new UnmodifiableListTable<>(LocalDate.class, Arrays.asList(
                    LocalDate.of(1970, 1, 1),
                    LocalDate.of(1999, 3, 29)
            ));
        } catch(final IntrospectionException ex) {
            throw new RuntimeException(ex);
        }
        
        final JFrame frame = new JFrame("ListTable");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(new JScrollPane(new JTable(dates)), BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
    }
}
