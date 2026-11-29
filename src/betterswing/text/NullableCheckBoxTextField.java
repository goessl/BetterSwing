package betterswing.text;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import java.awt.Component;
import java.awt.event.ItemEvent;
import java.util.Objects;
import javax.swing.JPanel;



public class NullableCheckBoxTextField
        extends JPanel implements EditorComponent<String> {
    
    public static final String DEFAULT_VALUE = null;
    public static final int DEFAULT_COLUMNS = 0;
    
    private String initial;
    
    
    
    public NullableCheckBoxTextField() {
        this(DEFAULT_VALUE, DEFAULT_COLUMNS);
    }
    
    public NullableCheckBoxTextField(final String value) {
        this(value, DEFAULT_COLUMNS);
    }
    
    public NullableCheckBoxTextField(final int columns) {
        this(DEFAULT_VALUE, columns);
    }
    
    public NullableCheckBoxTextField(final String value, final int columns) {
        initComponents();
        tfTextField.setColumns(columns);
        
        cbCheckBox.addItemListener((final ItemEvent e) -> {
            tfTextField.setEnabled(isEnabled() && cbCheckBox.isSelected());
            if(!cbCheckBox.isSelected()) {
                tfTextField.setText(null);
            }
        });
        //user clicks only; a disabled field ignores the request
        cbCheckBox.addActionListener(e -> tfTextField.requestFocusInWindow());
        
        set(value);
    }
    
    
    
    @Override
    public void setEnabled(final boolean enabled) {
        super.setEnabled(enabled);
        cbCheckBox.setEnabled(enabled && tfTextField.isEditable());
        tfTextField.setEnabled(enabled && cbCheckBox.isSelected());
    }
    
    @Override
    public void setEditable(final boolean editable) {
        tfTextField.setEditable(editable);
        cbCheckBox.setEnabled(isEnabled() && editable);
    }
    
    @Override
    public boolean isDirty() {
        return !Objects.equals(get(), initial);
    }
    
    @Override
    public String get() {
        return cbCheckBox.isSelected() ? tfTextField.getText() : null;
    }
    
    @Override
    public void set(final String value) {
        initial = value;
        cbCheckBox.setSelected(value != null);
        tfTextField.setText(value);
    }
    
    
    
    public static Confirmed<String>
        showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Create nullable string",
                new NullableCheckBoxTextField());
    }
    
    public static Confirmed<String>
        showEditDialog(final Component parent, final String value) {
        return EditorDialog.showEditDialog(parent, "Edit nullable string",
                new NullableCheckBoxTextField(value));
    }
    
    public static void
        showViewDialog(final Component parent, final String value) {
        EditorDialog.showViewDialog(parent, "View nullable string",
                new NullableCheckBoxTextField(value));
    }
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cbCheckBox = new javax.swing.JCheckBox();
        tfTextField = new javax.swing.JTextField();

        setLayout(new java.awt.BorderLayout());
        add(cbCheckBox, java.awt.BorderLayout.WEST);

        tfTextField.setEnabled(false);
        add(tfTextField, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox cbCheckBox;
    private javax.swing.JTextField tfTextField;
    // End of variables declaration//GEN-END:variables
}
