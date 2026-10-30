package betterswing.text;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import java.awt.Component;
import javax.swing.JTextField;



public class NullableTextField
        extends JTextField implements EditorComponent<String> {
    
    public static final String DEFAULT_VALUE = null;
    public static final int DEFAULT_COLUMNS = 0;
    
    private final NullIndicator nullIndicator = new NullIndicator(this);
    
    
    
    public NullableTextField() {
        this(DEFAULT_VALUE, DEFAULT_COLUMNS);
    }
    
    public NullableTextField(final String value) {
        this(value, DEFAULT_COLUMNS);
    }
    
    public NullableTextField(final int columns) {
        this(DEFAULT_VALUE, columns);
    }
    
    public NullableTextField(final String value, final int columns) {
        super(columns);
        set(value);
    }
    
    
    
    @Override
    public String get() {
        return !nullIndicator.isNull() ? getText() : null;
    }
    
    @Override
    public void set(final String text) {
        setText(text);
        nullIndicator.setNull(text == null);
    }
    
    
    
    public static Confirmed<String>
        showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Create nullable string",
                new NullableTextField());
    }
    
    public static Confirmed<String>
        showEditDialog(final Component parent, final String initial) {
        return EditorDialog.showEditDialog(parent, "Edit nullable string",
                new NullableTextField(), initial);
    }
    
    public static void
        showViewDialog(final Component parent, final String value) {
        EditorDialog.showViewDialog(parent, "View nullable string",
                new NullableTextField(), value);
    }
}
