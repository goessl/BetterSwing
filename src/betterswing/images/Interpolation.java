package betterswing.images;

import java.awt.RenderingHints;



public enum Interpolation {
    NEAREST_NEIGHBOUR(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR),
    BILINEAR(RenderingHints.VALUE_INTERPOLATION_BILINEAR),
    BICUBIC(RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    
    public final Object renderingHint;
    
    private Interpolation(final Object renderingHint) {
        this.renderingHint = renderingHint;
    }
    
    @Override
    public String toString() {
        return renderingHint.toString();
    }
}
