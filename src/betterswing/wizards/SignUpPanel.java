package betterswing.wizards;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import betterswing.editor.InvalidInputException;
import java.awt.Component;
import java.util.Arrays;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;



public class SignUpPanel extends JPanel implements EditorComponent<Credentials> {
    
    private Credentials initial;
    
    
    
    public SignUpPanel() {
        this(LoginPanel.DEFAULT);
    }
    
    public SignUpPanel(final Credentials value) {
        initial = LoginPanel.normalise(value);
        initComponents();
    }
    
    
    
    public static Confirmed<Credentials> showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Sign up", new SignUpPanel());
    }
    
    
    
    @Override
    public void setEnabled(final boolean enabled) {
        super.setEnabled(enabled);
        tfUsername.setEnabled(enabled);
        pfPassword.setEnabled(enabled);
        pfRepeat.setEnabled(enabled);
    }
    
    @Override
    public void setEditable(final boolean editable) {
        tfUsername.setEditable(editable);
        pfPassword.setEditable(editable);
        pfRepeat.setEditable(editable);
    }
    
    @Override
    public boolean isDirty() {
        try {
            return !get().equals(initial);
        } catch(final InvalidInputException ex) {
            return true;
        }
    }
    
    @Override
    public Credentials get() throws InvalidInputException {
        final char[] password = pfPassword.getPassword();
        final char[] repeated = pfRepeat.getPassword();
        if(!Arrays.equals(password, repeated)) {
            throw new InvalidInputException("Repeated password doesn't match", pfRepeat, null);
        }
        return new Credentials(tfUsername.getText(), password);
    }
    
    @Override
    public void set(final Credentials value) {
        initial = LoginPanel.normalise(value);
        tfUsername.setText(initial.getUsername());
        pfPassword.setText(initial.getPassword());
        pfRepeat.setText(initial.getPassword());
    }
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lUsername = new javax.swing.JLabel();
        lPassword = new javax.swing.JLabel();
        lRepeat = new javax.swing.JLabel();
        tfUsername = new JTextField(initial.getUsername());
        pfPassword = new JPasswordField(initial.getPassword());
        pfRepeat = new JPasswordField(initial.getPassword());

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

        lRepeat.setText("Repeat:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weighty = 1.0;
        add(lRepeat, gridBagConstraints);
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
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        add(pfRepeat, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lPassword;
    private javax.swing.JLabel lRepeat;
    private javax.swing.JLabel lUsername;
    private javax.swing.JPasswordField pfPassword;
    private javax.swing.JPasswordField pfRepeat;
    private javax.swing.JTextField tfUsername;
    // End of variables declaration//GEN-END:variables
}
