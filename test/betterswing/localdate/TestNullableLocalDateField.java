package betterswing.localdate;

import betterswing.editor.InvalidInputException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;



public class TestNullableLocalDateField extends JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TestNullableLocalDateField.class.getName());
    
    public TestNullableLocalDateField() {
        initComponents();
    }
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tfLocalDate = new betterswing.localdate.NullableLocalDateField();
        pControls = new javax.swing.JPanel();
        btSet = new javax.swing.JButton();
        btGet = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().add(tfLocalDate, java.awt.BorderLayout.CENTER);

        pControls.setLayout(new java.awt.GridLayout(1, 0));

        btSet.setText("Set");
        btSet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onSet(evt);
            }
        });
        pControls.add(btSet);

        btGet.setText("Get");
        btGet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                onGet(evt);
            }
        });
        pControls.add(btGet);

        getContentPane().add(pControls, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents
    
    private void onSet(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_onSet
        final String input = JOptionPane.showInputDialog(this, "Date:", "Set", JOptionPane.QUESTION_MESSAGE);
        if(input != null) {
            if(!input.isEmpty()) {
                try {
                    tfLocalDate.set(LocalDate.parse(input));
                } catch(final DateTimeParseException ex) {
                    System.out.println("DateTimeParseException: " + ex.getMessage());
                }
            } else {
                tfLocalDate.set(null);
            }
        }
    }//GEN-LAST:event_onSet
    
    private void onGet(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_onGet
        try {
            System.out.println(tfLocalDate.get());
        } catch(final InvalidInputException ex) {
            System.out.println("InvalidInputException: " + ex.getMessage());
        }
    }//GEN-LAST:event_onGet
    
    
    
    public static void main(final String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for(final javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch(final ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        
        java.awt.EventQueue.invokeLater(() -> new TestNullableLocalDateField().setVisible(true));
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btGet;
    private javax.swing.JButton btSet;
    private javax.swing.JPanel pControls;
    private betterswing.localdate.NullableLocalDateField tfLocalDate;
    // End of variables declaration//GEN-END:variables
}
