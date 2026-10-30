package betterswing.text;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import java.awt.Component;
import java.awt.event.ItemEvent;
import javax.swing.JPanel;



public class NullableCheckBoxTextField
        extends JPanel implements EditorComponent<String> {
    
    public static final String DEFAULT_TEXT = null;
    public static final int DEFAULT_COLUMNS = 0;
    
    
    
    public NullableCheckBoxTextField() {
        this(DEFAULT_TEXT, DEFAULT_COLUMNS);
    }
    
    public NullableCheckBoxTextField(final String text) {
        this(text, DEFAULT_COLUMNS);
    }
    
    public NullableCheckBoxTextField(final int columns) {
        this(DEFAULT_TEXT, columns);
    }
    
    public NullableCheckBoxTextField(final String text, final int columns) {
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
        
        set(text);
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
    public void set(final String element) {
        cbCheckBox.setSelected(element != null);
        tfTextField.setText(element);
    }
    
    @Override
    public String get() {
        return cbCheckBox.isSelected() ? tfTextField.getText() : null;
    }
    
    
    
    public static Confirmed<String>
        showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Create nullable string",
                new NullableCheckBoxTextField());
    }
    
    public static Confirmed<String>
        showEditDialog(final Component parent, final String initial) {
        return EditorDialog.showEditDialog(parent, "Edit nullable string",
                new NullableCheckBoxTextField(), initial);
    }
    
    public static void
        showViewDialog(final Component parent, final String value) {
        EditorDialog.showViewDialog(parent, "View nullable string",
                new NullableCheckBoxTextField(), value);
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
