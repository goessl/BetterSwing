package betterswing.localdate;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.text.DefaultFormatter;



public class LocalDateFormatter extends DefaultFormatter {
    
    public static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uuuu")
                             .withResolverStyle(ResolverStyle.STRICT);
    
    
    
    public LocalDateFormatter() {
        setOverwriteMode(false);
    }
    
    
    
    @Override
    public LocalDate stringToValue(final String text) throws ParseException {
        try {
            return LocalDate.parse(text, FORMATTER);
        } catch(final DateTimeParseException ex) {
            throw (ParseException)new ParseException(
                    ex.getMessage(), ex.getErrorIndex()).initCause(ex);
        }
    }
    
    @Override
    public String valueToString(final Object value) throws ParseException {
        if(!(value instanceof LocalDate)) {
            throw new ParseException("Not a LocalDate", 0);
        }
        return valueToString((LocalDate)value);
    }
    
    public String valueToString(final LocalDate value) {
        return FORMATTER.format(value);
    }
}
