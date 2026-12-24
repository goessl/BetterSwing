package betterswing.localdate;

import betterswing.editor.Confirmed;
import betterswing.editor.EditorComponent;
import betterswing.editor.EditorDialog;
import betterswing.editor.InvalidInputException;
import java.awt.Component;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.Objects;
import javax.swing.JFormattedTextField;



public class NullableLocalDateField
        extends JFormattedTextField implements EditorComponent<LocalDate> {
    
    public static final LocalDate DEFAULT_VALUE = null;
    
    private LocalDate initial;
    
    
    
    public NullableLocalDateField() {
        this(DEFAULT_VALUE);
    }
    
    public NullableLocalDateField(final LocalDate value) {
        super(new NullableLocalDateFormatter());
        setColumns(10);
        setFocusLostBehavior(JFormattedTextField.PERSIST);
        set(value);
    }
    
    
    
    @Override
    public boolean isDirty() {
        try {
            return !Objects.equals(get(), initial);
        } catch(final InvalidInputException ex) {
            return true;
        }
    }
    
    @Override
    public LocalDate get() throws InvalidInputException {
        try {
            commitEdit();
        } catch(final ParseException ex) {
            throw new InvalidInputException(ex.getMessage(), this, ex);
        }
        return (LocalDate)getValue();
    }
    
    @Override
    public void set(final LocalDate value) {
        initial = value;
        setValue(value);
    }
    
    
    
    public static Confirmed<LocalDate>
        showCreateDialog(final Component parent) {
        return EditorDialog.showCreateDialog(parent, "Create nullable LocalDate",
                new NullableLocalDateField());
    }
    
    public static Confirmed<LocalDate>
        showEditDialog(final Component parent, final LocalDate value) {
        return EditorDialog.showEditDialog(parent, "Edit nullable LocalDate",
                new NullableLocalDateField(value));
    }
    
    public static void
        showViewDialog(final Component parent, final LocalDate value) {
        EditorDialog.showViewDialog(parent, "View nullable LocalDate",
                new NullableLocalDateField(value));
    }
}
