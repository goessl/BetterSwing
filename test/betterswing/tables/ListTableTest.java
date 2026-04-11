package betterswing.tables;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.beans.IntrospectionException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;



public class ListTableTest {
    public static void main(final String[] args) {
        final ListTable<LocalDate> dates;
        try {
            dates = new ListTable<>(LocalDate.class, Arrays.asList(
                    LocalDate.of(1970, 1, 1),
                    LocalDate.of(1999, 3, 29)
            ));
        } catch(final IntrospectionException ex) {
            throw new RuntimeException(ex);
        }
        
        
        final JFrame frame = new JFrame("ListTable");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        final JTable list = new JTable(dates);
        frame.add(new JScrollPane(list), BorderLayout.CENTER);
        
        final JPanel controls = new JPanel(new GridLayout(0, 1));
        final JButton addButton = new JButton("Add");
        addButton.addActionListener((final ActionEvent e) -> {
            final String input = JOptionPane.showInputDialog(addButton, "Person:");
            if(input != null) {
                try {
                    dates.add(LocalDate.parse(input));
                } catch(final DateTimeException ex) {
                    JOptionPane.showMessageDialog(frame, ex.getMessage(), ex.getClass().getName(), JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        controls.add(addButton);
        final JButton editButton = new JButton("Edit");
        editButton.addActionListener((final ActionEvent e) -> {
            final int index = list.getSelectedRow();
            if(index >= 0) {
                final String input = JOptionPane.showInputDialog(addButton, "Person:", dates.get(index));
                  try {
                    dates.set(index, LocalDate.parse(input));
                } catch(final DateTimeException ex) {
                    JOptionPane.showMessageDialog(frame, ex.getMessage(), ex.getClass().getName(), JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        controls.add(editButton);
        final JButton removeButton = new JButton("Remove");
        removeButton.addActionListener((final ActionEvent e) -> {
            final int[] indices = list.getSelectedRows();
            for(int i=indices.length-1; i>=0; i--) {
                dates.remove(indices[i]);
            }
        });
        controls.add(removeButton);
        frame.add(controls, BorderLayout.SOUTH);
        
        frame.pack();
        frame.setVisible(true);
    }
}
