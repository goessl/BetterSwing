package betterswing.text;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import betterswing.indicators.IndicatorPosition;
import java.awt.Component;
import java.util.Objects;
import javax.swing.JTextField;



public class NullableTextField
        extends JTextField implements EditorComponent<String> {
    
    public static final String DEFAULT_VALUE = null;
    public static final int DEFAULT_COLUMNS = 0;
    
    private String initial;
    private final TextNullIndicator textNullIndicator =
            new TextNullIndicator(this, IndicatorPosition.TOP_LEADING);
    
    
    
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
    public boolean isDirty() {
        return !Objects.equals(get(), initial);
    }
    
    @Override
    public String get() {
        return textNullIndicator.getText();
    }
    
    @Override
    public void set(final String value) {
        initial = value;
        setText(value);
        textNullIndicator.setNull(value == null);
    }
    
    
    
    public static Confirmed<String>
        showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Create nullable string",
                new NullableTextField());
    }
    
    public static Confirmed<String>
        showEditDialog(final Component parent, final String value) {
        return EditorDialog.showEditDialog(parent, "Edit nullable string",
                new NullableTextField(value));
    }
    
    public static void
        showViewDialog(final Component parent, final String value) {
        EditorDialog.showViewDialog(parent, "View nullable string",
                new NullableTextField(value));
    }
}
