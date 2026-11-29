package betterswing.text;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import betterswing.indicators.IndicatorPosition;
import java.awt.Component;
import java.util.Objects;
import javax.swing.JTextArea;



public class NullableTextArea
        extends JTextArea implements EditorComponent<String> {
    
    public static final String DEFAULT_VALUE = null;
    public static final int DEFAULT_ROWS = 0, DEFAULT_COLUMNS = 0;
    
    private String initial;
    private final TextNullIndicator textNullIndicator =
            new TextNullIndicator(this, IndicatorPosition.CENTER);
    
    
    
    public NullableTextArea() {
        this(DEFAULT_VALUE, DEFAULT_ROWS, DEFAULT_COLUMNS);
    }
    
    public NullableTextArea(final String value) {
        this(value, DEFAULT_ROWS, DEFAULT_COLUMNS);
    }
    
    public NullableTextArea(final int rows, final int columns) {
        this(DEFAULT_VALUE, rows, columns);
    }
    
    public NullableTextArea(final String value, final int rows, final int columns) {
        super(rows, columns);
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
                new NullableTextArea());
    }
    
    public static Confirmed<String>
        showEditDialog(final Component parent, final String value) {
        return EditorDialog.showEditDialog(parent, "Edit nullable string",
                new NullableTextArea(value));
    }
    
    public static void
        showViewDialog(final Component parent, final String value) {
        EditorDialog.showViewDialog(parent, "View nullable string",
                new NullableTextArea(value));
    }
}
