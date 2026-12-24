package betterswing.wizards;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import java.awt.Component;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;



public class LoginPanel extends JPanel implements EditorComponent<Credentials> {
    
    public static final Credentials DEFAULT = new Credentials("", "");
    
    private Credentials initial;
    
    
    
    public LoginPanel() {
        this(DEFAULT);
    }
    
    public LoginPanel(final Credentials value) {
        initial = normalise(value);
        initComponents();
    }
    
    
    
    public static Confirmed<Credentials> showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Login", new LoginPanel());
    }
    
    
    
    public static Credentials normalise(final Credentials value) {
        return new Credentials(
            value!=null && value.getUsername()!=null
                    ? value.getUsername()
                    : DEFAULT.getUsername(),
            value!=null && value.getPassword()!=null
                    ? value.getPassword()
                    : DEFAULT.getPassword()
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
        return !get().equals(initial);
    }
    
    @Override
    public Credentials get() {
        return new Credentials(tfUsername.getText(), pfPassword.getPassword());
    }
    
    @Override
    public void set(final Credentials value) {
        initial = normalise(value);
        tfUsername.setText(initial.getUsername());
        pfPassword.setText(initial.getPassword());
    }
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lUsername = new javax.swing.JLabel();
        lPassword = new javax.swing.JLabel();
        tfUsername = new JTextField(initial.getUsername());
        pfPassword = new JPasswordField(initial.getPassword());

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
