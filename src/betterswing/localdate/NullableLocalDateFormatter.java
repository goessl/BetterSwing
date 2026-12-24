package betterswing.localdate;

import java.text.ParseException;
import java.time.LocalDate;



public class NullableLocalDateFormatter extends LocalDateFormatter {
    
    @Override
    public LocalDate stringToValue(final String text) throws ParseException {
        if(text!=null && !text.isEmpty()) {
            return super.stringToValue(text);
        } else {
            return null;
        }
    }
    
    @Override
    public String valueToString(final Object value) throws ParseException {
        return value!=null ? super.valueToString(value) : null;
    }
    
    @Override
    public String valueToString(final LocalDate value) {
        return value!=null ? super.valueToString(value) : null;
    }
}
