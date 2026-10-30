package betterswing.editor;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;



public class EditorDialog<T> extends JDialog {
    private final EditorComponent<T> component;
    private final boolean editable;
    private final T initial;
    private Confirmed<T> result = new Confirmed<>();
    
    private <P extends JComponent & EditorComponent<T>> EditorDialog(
            final Component parent, final String title, final P component,
            final T value, final boolean editable) {
        
        super(windowOf(parent), title, ModalityType.APPLICATION_MODAL);
        this.editable = editable;
        this.component = component;
        initial = value;
        
        component.set(value);
        component.setEditable(editable);
        
        //editable
        //OK Cancel
        //not editable
        //Close
        final JPanel pButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        final JButton cancel = new JButton(editable ? "Cancel" : "Close");
        if(editable) {
            final JButton ok = new JButton("OK");
            ok.addActionListener(e -> onOk());
            pButtons.add(ok);
            getRootPane().setDefaultButton(ok);
        } else {
            getRootPane().setDefaultButton(cancel);
        }
        pButtons.add(cancel);
        
        //confirmation dialog
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(final WindowEvent e) {
                onCancel();
            }
        });
        cancel.addActionListener(e -> onCancel());
        //escape -> close/cancel
        getRootPane().registerKeyboardAction(e -> onCancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        
        add(component, BorderLayout.CENTER);
        add(pButtons, BorderLayout.SOUTH);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(parent);
    }
    
    private void onOk() {
        //loop on invalid inputs
        try {
            result = new Confirmed<>(component.get());
            dispose();
        } catch(final InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
            e.getComponent().requestFocusInWindow();
        }
    }
    
    private void onCancel() {
        //loop while editable & unconfirmed inputs have been made
        if(!editable || !isDirty() || JOptionPane.showConfirmDialog(this,
                "Discard changes?", getTitle(), JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
    
    private boolean isDirty() {
        try {
            return !Objects.equals(component.get(), initial);
        } catch(final InvalidInputException e) {
            return true; //unparseable input is a change
        }
    }
    
    private static Window windowOf(final Component c) {
        if(c == null) {
            return null;
        }
        if(c instanceof Window) {
            return (Window)c;
        } else {
            return SwingUtilities.getWindowAncestor(c);
        }
    }
    
    
    
    private static <T, P extends JComponent & EditorComponent<T>> Confirmed<T>
        show(final Component parent, final String title, final P component,
            final T element, final boolean editable) {
        final EditorDialog<T> dialog =
                new EditorDialog<>(parent, title, component, element, editable);
        dialog.setVisible(true);
        return dialog.result;
    }
    
    
    public static <T, P extends JComponent & EditorComponent<T>> Confirmed<T>
            showCreateDialog(final Component parent, final P component) {
        return showCreateDialog(parent, "Create", component);
    }
    
    public static <T, P extends JComponent & EditorComponent<T>> Confirmed<T>
            showCreateDialog(
                final Component parent, final String title, final P component) {
        return show(parent, title, component, null, true);
    }
    
    
    public static <T, P extends JComponent & EditorComponent<T>> Confirmed<T>
            showEditDialog(
                final Component parent, final P component, final T value) {
        return showEditDialog(parent, "Edit", component, value);
    }
    
    public static <T, P extends JComponent & EditorComponent<T>> Confirmed<T>
            showEditDialog(
                final Component parent, final String title,
                final P component, final T value) {
        return show(parent, title, component, value, true);
    }
    
    
    public static <T, P extends JComponent & EditorComponent<T>> void
            showViewDialog(
                final Component parent, final P component, final T value) {
        showViewDialog(parent, "View", component, value);
    }
    
    public static <T, P extends JComponent & EditorComponent<T>> void
            showViewDialog(
                final Component parent, final String title,
                final P component, final T value) {
        show(parent, title, component, value, false);
    }
}
