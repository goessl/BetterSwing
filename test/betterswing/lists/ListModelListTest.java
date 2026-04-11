package betterswing.lists;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;



public class ListModelListTest {
    public static void main(final String[] args) {
        final ListModelList<String> people = new ListModelList<>(Arrays.asList(
                "Hansi",
                "Lissi",
                "Peter",
                "Gudrun",
                "Manfred"
        ));
        
        
        final JFrame frame = new JFrame("ListModelList");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        final JList<String> list = new JList<>(people);
        frame.add(new JScrollPane(list), BorderLayout.CENTER);
        
        final JPanel controls = new JPanel(new GridLayout(0, 1));
        final JButton addButton = new JButton("Add");
        addButton.addActionListener((final ActionEvent e) -> {
            final String person = JOptionPane.showInputDialog(addButton, "Person:");
            if(person != null) {
                people.add(person);
            }
        });
        controls.add(addButton);
        final JButton editButton = new JButton("Edit");
        editButton.addActionListener((final ActionEvent e) -> {
            final int index = list.getSelectedIndex();
            if(index >= 0) {
                final String person = JOptionPane.showInputDialog(addButton, "Person:", people.get(index));
                if(person != null) {
                    people.set(index, person);
                }
            }
        });
        controls.add(editButton);
        final JButton removeButton = new JButton("Remove");
        removeButton.addActionListener((final ActionEvent e) -> {
            final int[] indices = list.getSelectedIndices();
            for(int i=indices.length-1; i>=0; i--) {
                people.remove(indices[i]);
            }
        });
        controls.add(removeButton);
        frame.add(controls, BorderLayout.SOUTH);
        
        frame.pack();
        frame.setVisible(true);
    }
}
