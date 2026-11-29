package betterswing.indicators;

import java.awt.BorderLayout;
import javax.swing.SwingConstants;



public enum IndicatorPosition {
    TOP_LEADING(BorderLayout.NORTH, SwingConstants.LEADING),
    CENTER(BorderLayout.CENTER, SwingConstants.CENTER);
    
    public final String constraint;
    public final int alignment;
    
    private IndicatorPosition(final String constraint, final int alignment) {
        this.constraint = constraint;
        this.alignment = alignment;
    }
}
