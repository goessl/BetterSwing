package betterswing.images;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.Locale;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;



/**
 * Image viewer for precisely inspecting images: zoom and pan.
 *
 * <p>The image is painted in a {@link JScrollPane} at exactly the zoomed (or
 * fitted) image size.</p>
 *
 * <p>Drawn with the chosen {@link Interpolation}, by default nearest
 * neighbour (sharp pixels, fastest). While the view moves (scrolling,
 * zooming, resizing), nearest neighbour is used anyway, so moving stays
 * smooth; the chosen interpolation follows once the view rests for
 * {@link #SETTLE_DELAY} ms.</p>
 *
 * <p>Scrolling is bounded by "the view center is inside the image": at any
 * zoom, the image can be moved until a corner reaches the center of the view,
 * so any part of it can be inspected in the middle of the screen. Moving the
 * view while fitted leaves the fitted mode, keeping the zoom.</p>
 *
 * <p>Zoom bounds, applied whenever the image or the view size changes:</p>
 * <ul>
 * <li>Minimum: the smaller of 100% and fitting the whole image into the
 *     view. Zooming out further only adds empty space.</li>
 * <li>Maximum: the larger of {@link #MAX_ZOOM} (one image pixel as
 *     64 &times; 64 screen pixels) and fitting into the view, so "fit"
 *     always fills the view, even for tiny images.</li>
 * </ul>
 *
 * <ul>
 * <li>Mouse wheel: zoom around the mouse cursor</li>
 * <li>Shift + mouse wheel: scroll horizontally</li>
 * <li>Ctrl + mouse wheel: scroll vertically</li>
 * <li>Drag with left or middle mouse button: pan</li>
 * <li>Ctrl + Plus / Ctrl + Minus: zoom in / out</li>
 * <li>Ctrl + 0: fit to view, Ctrl + 1: actual size (100%)</li>
 * <li>Arrow keys, Page Up/Down: scroll</li>
 * </ul>
 *
 * <p>This class was written by Claude (Anthropic), so its code style differs
 * from the other classes.</p>
 */
public class AdvancedImagePanel extends JPanel {

    public static final BufferedImage DEFAULT_IMAGE = null;
    /** Sharp pixels, and the fastest. */
    public static final Interpolation DEFAULT_INTERPOLATION = Interpolation.NEAREST_NEIGHBOUR;

    /** Name of the bound property for the effective zoom factor. */
    public static final String ZOOM_PROPERTY = "zoom";
    /** Name of the bound property for the interpolation. */
    public static final String INTERPOLATION_PROPERTY = "interpolation";

    /**
     * Milliseconds the view has to rest before it's drawn with the chosen
     * interpolation instead of the fast nearest neighbour.
     */
    public static final int SETTLE_DELAY = 200;

    /**
     * Maximum zoom (one image pixel as 64 &times; 64 screen pixels), unless
     * fitting a tiny image into the view needs more.
     */
    public static final double MAX_ZOOM = 64;

    /**
     * Longest zoomed image side. Java2D's accelerated pipelines compute in
     * float: beyond 2^24, coordinates lose whole pixels.
     */
    private static final int MAX_DRAW_LENGTH = 1 << 24;

    /** Steps for zooming in & out, continued by doubling/halving beyond. */
    private static final double[] ZOOM_LEVELS = {
        1.0/32, 1.0/24, 1.0/16, 1.0/12, 1.0/8, 1.0/6, 1.0/4, 1.0/3, 1.0/2, 2.0/3,
        1,
        1.5, 2, 3, 4, 6, 8, 12, 16, 24, 32, 48, 64
    };
    /** Relative tolerance when comparing zoom factors to the zoom levels. */
    private static final double ZOOM_EPSILON = 1e-6;
    /**
     * Most zoom steps per wheel event. More can't change anything (the
     * steps double/halve at the latest), and it bounds the work for absurd
     * wheel rotations.
     */
    private static final int MAX_WHEEL_STEPS = 100;

    private final ViewContainer viewContainer;
    private final JScrollPane scrollPane;
    private final JToolBar toolBar;
    private final JLabel zoomLabel;
    private final JComboBox<Interpolation> interpolationComboBox;
    /** Running while the view moves: drawn fast until it fires. */
    private final Timer settleTimer;

    private final Action zoomInAction;
    private final Action zoomOutAction;
    private final Action actualSizeAction;
    private final Action fitAction;

    private BufferedImage bufferedImage;
    /** If the image is fitted into the view; {@link #zoom} is ignored then. */
    private boolean fit = true;
    /**
     * Requested zoom factor if not {@link #fit}. The effective zoom
     * ({@link #getZoom()}) is this clamped to the current bounds, so the
     * bounds hold even after the image or the view size changed.
     */
    private double zoom = 1;
    private Interpolation interpolation = DEFAULT_INTERPOLATION;
    /** While the view moves: drawn with nearest neighbour. */
    private boolean moving = false;
    /** Last zoom factor that was displayed and fired. */
    private double displayedZoom = Double.NaN;
    /** Accumulated fractional wheel rotation (high resolution wheels, touchpads). */
    private double wheelRotation = 0;
    /** While the scroll pane lays out: view position changes aren't the user's. */
    private boolean layingOut = false;



    public AdvancedImagePanel() {
        this(DEFAULT_IMAGE);
    }

    public AdvancedImagePanel(final BufferedImage bufferedImage) {
        super(new BorderLayout());
        this.bufferedImage = bufferedImage;

        viewContainer = new ViewContainer();
        scrollPane = new JScrollPane(viewContainer,
                // Always: the view size doesn't change with the scroll bars,
                // and there's always something to scroll anyway
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS) {
            @Override
            protected void validateTree() {
                layingOut = true;
                try {
                    super.validateTree();
                } finally {
                    layingOut = false;
                }
            }
        };

        zoomOutAction = createAction("-", "Zoom out (Ctrl + Minus)", this::zoomOut);
        zoomInAction = createAction("+", "Zoom in (Ctrl + Plus)", this::zoomIn);
        actualSizeAction = createAction("1:1", "Actual size (Ctrl + 1)", this::zoomToActualSize);
        fitAction = createAction("Fit", "Fit to view (Ctrl + 0)", this::zoomToFit);

        zoomLabel = new JLabel("10000%", SwingConstants.CENTER);
        final Dimension labelSize = zoomLabel.getPreferredSize();
        zoomLabel.setPreferredSize(labelSize);
        zoomLabel.setMinimumSize(labelSize);
        zoomLabel.setMaximumSize(labelSize);

        interpolationComboBox = new JComboBox<>(Interpolation.values());
        interpolationComboBox.setSelectedItem(interpolation);
        interpolationComboBox.setToolTipText("Interpolation");
        // Keep the focus in the view for the key bindings & scrolling
        interpolationComboBox.setFocusable(false);
        // Not stretched by the tool bar
        interpolationComboBox.setMaximumSize(interpolationComboBox.getPreferredSize());
        interpolationComboBox.addActionListener(e ->
                setInterpolation((Interpolation)interpolationComboBox.getSelectedItem()));

        settleTimer = new Timer(SETTLE_DELAY, e -> settle());
        settleTimer.setRepeats(false);

        toolBar = new JToolBar();
        toolBar.setFloatable(false);
        addToolBarButton(zoomOutAction);
        toolBar.add(zoomLabel);
        addToolBarButton(zoomInAction);
        toolBar.addSeparator();
        addToolBarButton(actualSizeAction);
        addToolBarButton(fitAction);
        toolBar.addSeparator();
        toolBar.add(interpolationComboBox);

        add(toolBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Any change of the view: scrolled, zoomed, resized
        scrollPane.getViewport().addChangeListener(e -> {
            // Moved by the user (drag, wheel, keys, scroll bars) while fitted:
            // keep the zoom, but don't fit (and recenter) anymore. The viewport
            // also fires after layouts (e.g. view resized), so only a position
            // off the center counts, and none during a layout (not centered yet).
            if(fit && !layingOut
                    && !scrollPane.getViewport().getViewPosition().equals(getCenteredPosition())) {
                zoom = getZoom();
                fit = false;
            }
            // The fitted zoom changes with the view size
            updateZoomState();
            moving();
        });
        final DragHandler dragHandler = new DragHandler();
        viewContainer.addMouseListener(dragHandler);
        viewContainer.addMouseMotionListener(dragHandler);
        // The viewport receives the wheel events of everything inside it
        scrollPane.getViewport().addMouseWheelListener(this::mouseWheelMoved);
        installKeyBindings();

        updateZoomState();
    }

    private static Action createAction(final String name, final String toolTip, final Runnable runnable) {
        final Action action = new AbstractAction(name) {
            @Override
            public void actionPerformed(final ActionEvent e) {
                runnable.run();
            }
        };
        action.putValue(Action.SHORT_DESCRIPTION, toolTip);
        return action;
    }

    private void addToolBarButton(final Action action) {
        final AbstractButton button = toolBar.add(action);
        // Keep the focus in the view for the key bindings & scrolling
        button.setFocusable(false);
    }

    private void installKeyBindings() {
        final InputMap inputMap = getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        final ActionMap actionMap = getActionMap();
        final int ctrl = InputEvent.CTRL_DOWN_MASK;
        final int ctrlShift = ctrl | InputEvent.SHIFT_DOWN_MASK;

        bind(inputMap, actionMap, "zoomIn", zoomInAction,
                KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_ADD, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, ctrlShift));
        bind(inputMap, actionMap, "zoomOut", zoomOutAction,
                KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, ctrl));
        bind(inputMap, actionMap, "zoomToFit", fitAction,
                KeyStroke.getKeyStroke(KeyEvent.VK_0, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0, ctrl));
        bind(inputMap, actionMap, "zoomToActualSize", actualSizeAction,
                KeyStroke.getKeyStroke(KeyEvent.VK_1, ctrl),
                KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1, ctrl));
    }

    private static void bind(final InputMap inputMap, final ActionMap actionMap,
            final String key, final Action action, final KeyStroke... keyStrokes) {
        for(final KeyStroke keyStroke : keyStrokes) {
            inputMap.put(keyStroke, key);
        }
        actionMap.put(key, action);
    }



    /** Visible size; stable, as the scroll bars are always shown. */
    private Dimension getViewSize() {
        return scrollPane.getViewport().getExtentSize();
    }

    private static boolean isEmpty(final Dimension size) {
        return size.width <= 0 || size.height <= 0;
    }

    /**
     * @return The zoom fitting the image into the view, 1 if there is no
     *         image or the view isn't shown yet. Only for the zoom factor;
     *         the fitted size is computed in integers by {@link #getImageBounds()}.
     */
    private double getFitZoom() {
        final Dimension view = getViewSize();
        if(bufferedImage == null || isEmpty(view)) {
            return 1;
        }
        // Image sides >= 1: no division by zero
        return Math.min((double)view.width / bufferedImage.getWidth(),
                (double)view.height / bufferedImage.getHeight());
    }

    /**
     * Where the image is painted in the view container: with half the view
     * size of space before it. Fitted: in integers, exactly as wide or high
     * as the view. Zoomed: each side rounded once from the zoom factor, the
     * only floating point value; everything else is integer arithmetic.
     *
     * @return The bounds, {@code null} if there is no image.
     */
    private Rectangle getImageBounds() {
        if(bufferedImage == null) {
            return null;
        }
        final int width = bufferedImage.getWidth();
        final int height = bufferedImage.getHeight();
        final Dimension view = getViewSize();
        final Dimension size;
        if(fit && !isEmpty(view)) {
            size = BufferedImagePanel.fitSize(width, height, view.width, view.height);
            // Extreme aspect ratios round a side to 0: keep it visible
            size.width = Math.max(1, size.width);
            size.height = Math.max(1, size.height);
        } else {
            // Not fitted, or the view size isn't known yet (fit zoom 1)
            final double zoom = getZoom();
            size = new Dimension(scaleLength(width, zoom), scaleLength(height, zoom));
        }
        return new Rectangle(new Point(view.width / 2, view.height / 2), size);
    }

    /** @return The length zoomed and rounded, within [1, {@link #MAX_DRAW_LENGTH}]. */
    private static int scaleLength(final int length, final double zoom) {
        // Math.round() saturates at Long.MAX_VALUE
        return (int)Math.max(1, Math.min(MAX_DRAW_LENGTH, Math.round(length * zoom)));
    }

    /** @return The value saturated to the int range instead of overflowing. */
    private static int toInt(final long value) {
        return (int)Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }

    private double clampZoom(final double zoom) {
        return Math.max(getMinZoom(), Math.min(getMaxZoom(), zoom));
    }

    /** @return The next zoom level above (steps &gt; 0) or below (steps &lt; 0) the given zoom. */
    private static double stepZoom(final double zoom, final int steps) {
        double result = zoom;
        for(int i=0; i<Math.abs(steps); i++) {
            result = steps > 0 ? nextZoomLevel(result) : previousZoomLevel(result);
        }
        return result;
    }

    private static double nextZoomLevel(final double zoom) {
        for(final double level : ZOOM_LEVELS) {
            if(level > zoom * (1 + ZOOM_EPSILON)) {
                return level;
            }
        }
        return zoom * 2;
    }

    private static double previousZoomLevel(final double zoom) {
        for(int i=ZOOM_LEVELS.length-1; i>=0; i--) {
            if(ZOOM_LEVELS[i] < zoom * (1 - ZOOM_EPSILON)) {
                return ZOOM_LEVELS[i];
            }
        }
        return zoom / 2;
    }

    private static String formatZoom(final double zoom) {
        final double percent = zoom * 100;
        return Math.abs(percent - Math.rint(percent)) < 0.05
                ? String.format(Locale.ROOT, "%.0f%%", percent)
                : String.format(Locale.ROOT, "%.1f%%", percent);
    }

    /** Updates the zoom label, the actions and fires the zoom property if needed. */
    private void updateZoomState() {
        final boolean hasImage = bufferedImage != null;
        final double currentZoom = getZoom();

        zoomLabel.setText(hasImage ? formatZoom(currentZoom) : "");
        zoomInAction.setEnabled(hasImage && currentZoom < getMaxZoom() * (1 - ZOOM_EPSILON));
        zoomOutAction.setEnabled(hasImage && currentZoom > getMinZoom() * (1 + ZOOM_EPSILON));
        actualSizeAction.setEnabled(hasImage);
        fitAction.setEnabled(hasImage);

        final double oldZoom = displayedZoom;
        displayedZoom = currentZoom;
        firePropertyChange(ZOOM_PROPERTY, oldZoom, currentZoom);
    }

    /**
     * The view changes: draw with the fast nearest neighbour until it rests
     * for {@link #SETTLE_DELAY}. Nothing to do if that's the chosen one anyway.
     */
    private void moving() {
        if(interpolation != Interpolation.NEAREST_NEIGHBOUR) {
            moving = true;
            settleTimer.restart();
        }
    }

    /** The view rests (or the interpolation was chosen): draw with the chosen one. */
    private void settle() {
        settleTimer.stop();
        moving = false;
        viewContainer.repaint();
    }

    /** Lays out the view synchronously, e.g. to scroll to a position afterwards. */
    private void layoutNow() {
        viewContainer.invalidate();
        scrollPane.validate();
    }

    /** Scrolls to the view position, clamped to the scrollable area. */
    private void scrollTo(final int x, final int y) {
        scrollPane.getViewport().setViewPosition(clampViewPosition(x, y));
    }

    private Point clampViewPosition(final int x, final int y) {
        final Dimension extent = getViewSize();
        final Dimension size = viewContainer.getSize();
        return new Point(
                Math.max(0, Math.min(x, size.width - extent.width)),
                Math.max(0, Math.min(y, size.height - extent.height)));
    }

    /** @return The view position showing the image centered. */
    private Point getCenteredPosition() {
        final Dimension extent = getViewSize();
        return clampViewPosition(
                (viewContainer.getWidth() - extent.width) / 2,
                (viewContainer.getHeight() - extent.height) / 2);
    }

    /**
     * Changes the zoom while keeping the image point under the anchor at the
     * same position in the viewport.
     *
     * @param newZoom The new zoom factor.
     * @param anchor Point in viewport coordinates or {@code null} for the center.
     */
    private void zoomTo(final double newZoom, final Point anchor) {
        if(bufferedImage == null) {
            return;
        }
        // Nothing changes, e.g. zooming out at the minimum: stays fitted, if
        // it was. Unless not shown yet: the bounds aren't known, keep the request.
        final double clampedZoom = clampZoom(newZoom);
        if(!isEmpty(getViewSize()) && clampedZoom == getZoom()) {
            return;
        }

        final Rectangle viewRect = scrollPane.getViewport().getViewRect();
        final Point a = anchor!=null
                ? anchor
                : new Point(viewRect.width/2, viewRect.height/2);

        // Image coordinate under the anchor
        final double oldZoom = getZoom();
        Rectangle bounds = getImageBounds();
        // In double: no int overflow; oldZoom > 0 (the image is at least 1 pixel)
        final double imageX = ((double)viewRect.x + a.x - bounds.x) / oldZoom;
        final double imageY = ((double)viewRect.y + a.y - bounds.y) / oldZoom;

        fit = false;
        // Unclamped: e.g. set before the panel is shown and the view size,
        // and with it the bounds, are known. getZoom() clamps.
        zoom = newZoom;
        layoutNow();

        bounds = getImageBounds();
        scrollTo(toInt(Math.round(bounds.x + imageX * getZoom() - a.x)),
                toInt(Math.round(bounds.y + imageY * getZoom() - a.y)));
        viewContainer.repaint();
        updateZoomState();
    }

    /** Plain: zoom around the mouse cursor. Shift: scroll horizontally, Ctrl: vertically. */
    private void mouseWheelMoved(final MouseWheelEvent e) {
        if(e.isShiftDown() || e.isControlDown()) {
            // The scroll pane scrolls horizontally with Shift, else vertically
            scrollPane.dispatchEvent(SwingUtilities.convertMouseEvent(e.getComponent(), e, scrollPane));
            return;
        }
        e.consume();
        if(bufferedImage == null) {
            return;
        }

        final double rotation = e.getPreciseWheelRotation();
        if(!Double.isFinite(rotation)) {
            // NaN would stick in the sum and disable zooming for good
            return;
        }
        wheelRotation += rotation;
        // Whole steps (towards zero), the fraction stays for the next event
        final double wholeSteps = wheelRotation < 0 ? Math.ceil(wheelRotation) : Math.floor(wheelRotation);
        wheelRotation -= wholeSteps;
        final int steps = (int)Math.max(-MAX_WHEEL_STEPS, Math.min(MAX_WHEEL_STEPS, wholeSteps));
        if(steps == 0) {
            return;
        }

        final Point anchor = SwingUtilities.convertPoint(
                e.getComponent(), e.getPoint(), scrollPane.getViewport());
        // Rotating away from the user (negative) zooms in
        zoomTo(stepZoom(getZoom(), -steps), anchor);
    }



    public BufferedImage getBufferedImage() {
        return bufferedImage;
    }

    /** Sets the image and resets the view to fit the image. */
    public void setBufferedImage(final BufferedImage bufferedImage) {
        this.bufferedImage = bufferedImage;
        wheelRotation = 0;
        zoomToFit();
    }

    /**
     * @return The effective zoom factor (also when fitted), 1 = 100%, always
     *         within [{@link #getMinZoom()}, {@link #getMaxZoom()}].
     */
    public double getZoom() {
        return fit ? getFitZoom() : clampZoom(zoom);
    }

    /**
     * Sets the zoom factor, keeping the center of the view.
     *
     * @param zoom The zoom factor, 1 = 100%, clamped to
     *        [{@link #getMinZoom()}, {@link #getMaxZoom()}].
     * @throws IllegalArgumentException If the zoom isn't positive.
     */
    public void setZoom(final double zoom) throws IllegalArgumentException {
        if(!(zoom > 0)) {
            throw new IllegalArgumentException("Zoom must be positive: " + zoom);
        }
        zoomTo(zoom, null);
    }

    /**
     * @return The smaller of 100% and fitting the image into the view.
     *         Depends on the image &amp; view size.
     */
    public double getMinZoom() {
        return Math.min(1, getFitZoom());
    }

    /**
     * @return The larger of {@link #MAX_ZOOM} and fitting the image into the
     *         view, but the zoomed image at most 2^24 pixels long (huge
     *         images). Depends on the image &amp; view size.
     */
    public double getMaxZoom() {
        final double maxZoom = Math.max(MAX_ZOOM, getFitZoom());
        if(bufferedImage == null) {
            return maxZoom;
        }
        final double longestZoom = (double)MAX_DRAW_LENGTH
                / Math.max(bufferedImage.getWidth(), bufferedImage.getHeight());
        // Never below the minimum: getZoom() clamps to [min, max]
        return Math.max(getMinZoom(), Math.min(maxZoom, longestZoom));
    }

    /** @return If the image is fitted into the view and follows its size. */
    public boolean isZoomToFit() {
        return fit;
    }

    public void zoomIn() {
        zoomTo(nextZoomLevel(getZoom()), null);
    }

    public void zoomOut() {
        zoomTo(previousZoomLevel(getZoom()), null);
    }

    public void zoomToActualSize() {
        zoomTo(1, null);
    }

    /** Fits the image into the view, centered, following the view size. */
    public void zoomToFit() {
        fit = true;
        // Centered by the layout
        layoutNow();
        viewContainer.repaint();
        updateZoomState();
    }

    public Interpolation getInterpolation() {
        return interpolation;
    }

    /**
     * @param interpolation Used while the view rests; while it moves, the
     *        fast nearest neighbour is used.
     * @throws NullPointerException If the interpolation is {@code null}.
     */
    public void setInterpolation(final Interpolation interpolation) throws NullPointerException {
        Objects.requireNonNull(interpolation);
        if(interpolation == this.interpolation) {
            return;
        }
        final Interpolation oldInterpolation = this.interpolation;
        this.interpolation = interpolation;
        interpolationComboBox.setSelectedItem(interpolation);
        settle();
        firePropertyChange(INTERPOLATION_PROPERTY, oldInterpolation, interpolation);
    }

    /** @return The tool bar with the zoom controls, e.g. to hide or extend it. */
    public JToolBar getToolBar() {
        return toolBar;
    }



    public static void showDialog(final Frame parent, final String title, final BufferedImage bufferedImage) {
        showDialog(parent, title, false, bufferedImage);
    }

    public static void showDialog(final Frame parent, final String title, final boolean modal, final BufferedImage bufferedImage) {
        final JDialog dialog = new JDialog(parent, title, modal);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.getContentPane().add(new AdvancedImagePanel(bufferedImage), BorderLayout.CENTER);
        dialog.pack();
        // Big images shouldn't create a dialog larger than the screen
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setSize(
                Math.min(dialog.getWidth(), (int)(screen.width * 4L / 5)),
                Math.min(dialog.getHeight(), (int)(screen.height * 4L / 5)));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }



    /**
     * View of the scroll pane: paints the image at the zoomed (or fitted)
     * image size, with half the view size of space around it. So the view
     * center can reach every image point, but never leave the image.
     */
    private final class ViewContainer extends JPanel implements Scrollable {

        ViewContainer() {
            super(null);
            // Focusable, so the key bindings & the scroll pane's arrow keys work
            setFocusable(true);
        }

        @Override
        public Dimension getPreferredSize() {
            final Rectangle bounds = getImageBounds();
            final Dimension view = getViewSize();
            if(bounds == null) {
                // Exactly the view: nothing to scroll
                return view;
            }
            // In long, saturated: the sum can't overflow
            return new Dimension(
                    toInt(bounds.width + 2L * bounds.x),
                    toInt(bounds.height + 2L * bounds.y));
        }

        @Override
        public void doLayout() {
            if(fit) {
                // Centered, also after the view size (and with it the zoom) changed
                scrollPane.getViewport().setViewPosition(getCenteredPosition());
            }
        }

        @Override
        protected void paintComponent(final Graphics g) {
            super.paintComponent(g);

            final Rectangle bounds = getImageBounds();
            if(bounds != null) {
                final Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, moving
                        ? Interpolation.NEAREST_NEIGHBOUR.renderingHint
                        : interpolation.renderingHint);
                g2.drawImage(bufferedImage, bounds.x, bounds.y, bounds.width, bounds.height, null);
                g2.dispose();
            }
        }

        /** The natural image size, e.g. for pack(). */
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return bufferedImage != null
                    ? new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight())
                    : new Dimension();
        }

        @Override
        public int getScrollableUnitIncrement(final Rectangle visibleRect, final int orientation, final int direction) {
            return Math.max(1, visibleLength(visibleRect, orientation) / 10);
        }

        @Override
        public int getScrollableBlockIncrement(final Rectangle visibleRect, final int orientation, final int direction) {
            // In long: * 9 could overflow for huge views
            return (int)Math.max(1, visibleLength(visibleRect, orientation) * 9L / 10);
        }

        private int visibleLength(final Rectangle visibleRect, final int orientation) {
            return orientation==SwingConstants.HORIZONTAL ? visibleRect.width : visibleRect.height;
        }

        // Never smaller than the view (the space around the image is half the
        // view on each side), so never stretched to it

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return false;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }



    /** Not a wheel listener: the wheel must still reach the viewport. */
    private final class DragHandler extends MouseAdapter {

        private Point startOnScreen;
        private Point startViewPosition;

        @Override
        public void mousePressed(final MouseEvent e) {
            viewContainer.requestFocusInWindow();
            if(SwingUtilities.isLeftMouseButton(e) || SwingUtilities.isMiddleMouseButton(e)) {
                // Screen coordinates: unaffected by the view moving while dragging
                startOnScreen = e.getLocationOnScreen();
                startViewPosition = scrollPane.getViewport().getViewPosition();
                viewContainer.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }
        }

        @Override
        public void mouseDragged(final MouseEvent e) {
            if(startOnScreen != null) {
                scrollTo(toInt((long)startViewPosition.x - e.getXOnScreen() + startOnScreen.x),
                        toInt((long)startViewPosition.y - e.getYOnScreen() + startOnScreen.y));
            }
        }

        @Override
        public void mouseReleased(final MouseEvent e) {
            startOnScreen = null;
            startViewPosition = null;
            viewContainer.setCursor(null);
        }
    }
}
