package betterswing.wizards;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import java.awt.Component;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.Objects;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


public class LoginPanel
        extends JPanel implements EditorComponent<Entry<String, String>> {
    
    public static final SimpleImmutableEntry<String, String> DEFAULT
            = new SimpleImmutableEntry<>("", "");
    
    private Entry<String, String> initial;
    
    
    
    public LoginPanel() {
        this(DEFAULT);
    }
    
    public LoginPanel(final Entry<String, String> value) {
        initial = normalise(value);
        initComponents();
    }
    
    
    public static Confirmed<Entry<String, String>> showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Login", new LoginPanel());
    }
    
    
    
    public static Entry<String, String> normalise(final Entry<String, String> value) {
        return new SimpleImmutableEntry<>(
            value!=null && value.getKey()!=null ? value.getKey() : DEFAULT.getKey(),
            value!=null && value.getValue()!=null ? value.getValue() : DEFAULT.getValue()
        );
    }
    
    
    @Override
    public void setEnabled(final boolean enabled) {
        super.setEnabled(enabled);
        tfUsername.setEnabled(enabled);
        pfPassword.setEnabled(enabled);
    }
    
    @Override
    public void setEditable(final boolean editable) {
        tfUsername.setEditable(editable);
        pfPassword.setEditable(editable);
    }
    
    @Override
    public boolean isDirty() {
        return !Objects.equals(initial.getKey(), tfUsername.getText())
            || !Objects.equals(initial.getValue(), new String(pfPassword.getPassword()));
    }
    
    @Override
    public Entry<String, String> get() {
        return new SimpleImmutableEntry<>(
            tfUsername.getText(),
            new String(pfPassword.getPassword())
        );
    }
    
    @Override
    public void set(final Entry<String, String> value) {
        initial = normalise(value);
        tfUsername.setText(initial.getKey());
        pfPassword.setText(initial.getValue());
    }
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lUsername = new javax.swing.JLabel();
        lPassword = new javax.swing.JLabel();
        tfUsername = new JTextField(initial.getKey());
        pfPassword = new JPasswordField(initial.getValue());

        setLayout(new java.awt.GridBagLayout());

        lUsername.setText("Username:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(lUsername, gridBagConstraints);

        lPassword.setText("Password:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(lPassword, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(tfUsername, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(pfPassword, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lPassword;
    private javax.swing.JLabel lUsername;
    private javax.swing.JPasswordField pfPassword;
    private javax.swing.JTextField tfUsername;
    // End of variables declaration//GEN-END:variables
}
