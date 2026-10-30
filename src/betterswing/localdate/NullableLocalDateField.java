package betterswing.localdate;

import betterswing.editor.EditorComponent;
import betterswing.editor.InvalidInputException;
import java.text.ParseException;
import java.time.LocalDate;
import javax.swing.JFormattedTextField;



public class NullableLocalDateField
        extends JFormattedTextField implements EditorComponent<LocalDate> {
    
    public static final LocalDate DEFAULT_LOCALDATE = null;
    
    
    
    public NullableLocalDateField() {
        this(DEFAULT_LOCALDATE);
    }
    
    public NullableLocalDateField(final LocalDate date) {
        super(new NullableLocalDateFormatter());
        setColumns(10);
        setFocusLostBehavior(JFormattedTextField.PERSIST);
        set(date);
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
    public void set(final LocalDate date) {
        setValue(date);
    }
}
