package ru.playsoftware.j2meloader.ui;

import android.graphics.*;

/** Original, frame-independent LCD optical mask. No guest-frame readback or history. */
public final class LcdEffect {
    // At most 512 KiB of line vertices, well beyond a phone-sized pixel grid.
    private static final int MAX_GRID_FLOATS = 131072;
    public static final String[] NAMES = {"Off", "LCD Soft", "LCD Classic", "Scanlines", "CRT", "Grade", "Vinheta", "NTSC"};
    private final Paint wash = new Paint(), gaps = new Paint();
    private float[] grid = new float[0];
    private float cachedWidth = -1, cachedHeight = -1;
    private int cachedSourceWidth, cachedSourceHeight;

    public static int mode(int value) { return value >= 0 && value < NAMES.length ? value : 0; }
    public static int intensity(int value) { return Math.max(0, Math.min(100, value)); }
    public static float gridStrength(float scale) {
        return Float.isFinite(scale) ? Math.max(0, Math.min(1, (scale - 2f) / 2f)) : 0;
    }

    /** Bounds are the rotated picture, not the viewport or letterbox. */
    public void draw(Canvas canvas, RectF bounds, int sourceWidth, int sourceHeight,
                     int rotation, int effect, int strength) {
        effect = mode(effect); strength = intensity(strength);
        if (effect == 0 || strength == 0 || sourceWidth <= 0 || sourceHeight <= 0
                || bounds.isEmpty() || !Float.isFinite(bounds.left) || !Float.isFinite(bounds.top)
                || !Float.isFinite(bounds.right) || !Float.isFinite(bounds.bottom)
                || !Float.isFinite(bounds.width()) || !Float.isFinite(bounds.height())) return;
        int angle = Math.floorMod(rotation / 90, 4) * 90;
        boolean quarter = angle % 180 != 0;
        float width = quarter ? bounds.height() : bounds.width();
        float height = quarter ? bounds.width() : bounds.height();
        float sx = width / sourceWidth, sy = height / sourceHeight;
        float visibility = gridStrength(Math.min(sx, sy));
        int save = canvas.save();
        canvas.clipRect(bounds);
        canvas.translate(bounds.centerX(), bounds.centerY());
        canvas.rotate(angle);
        canvas.translate(-width / 2, -height / 2);
        // AbyssME Mod effects: 3 scanlines, 4 CRT, 5 grid, 6 vignette, 7 NTSC.
        if (effect >= 3) { drawModEffect(canvas, width, height, sourceWidth, sourceHeight, effect, strength); canvas.restoreToCount(save); return; }
        wash.setColor(Color.argb(Math.round((effect == 1 ? 8 : 17) * strength / 100f),128,128,128));
        canvas.drawRect(0, 0, width, height, wash);
        if (visibility > 0 && 4L * ((long) sourceWidth + sourceHeight) <= MAX_GRID_FLOATS) {
            prepare(width, height, sourceWidth, sourceHeight);
            gaps.setColor(Color.argb(Math.round((effect == 1 ? 48 : 96) * visibility * strength / 100f),0,0,0));
            gaps.setStrokeWidth(1);
            canvas.drawLines(grid, gaps);
        }
        canvas.restoreToCount(save);
    }


    private void drawModEffect(Canvas canvas, float width, float height, int sw, int sh, int effect, int strength) {
        float k = strength / 100f;
        if (effect == 3 || effect == 4 || effect == 7) {
            // Horizontal scanlines aligned to source rows.
            gaps.setColor(Color.argb(Math.round((effect == 3 ? 90 : 120) * k), 0, 0, 0));
            gaps.setStrokeWidth(Math.max(1f, height / Math.max(1, sh) / 3f));
            float step = height / Math.max(1, sh);
            for (float y = step * 0.75f; y < height; y += step) canvas.drawLine(0, y, width, y, gaps);
        }
        if (effect == 4 || effect == 5) {
            // Aperture grille / grid: vertical lines aligned to source columns.
            gaps.setColor(Color.argb(Math.round((effect == 4 ? 55 : 100) * k), 0, 0, 0));
            gaps.setStrokeWidth(1f);
            float step = width / Math.max(1, sw);
            for (float x = step - 0.5f; x < width; x += step) canvas.drawLine(x, 0, x, height, gaps);
            if (effect == 5) {
                float stepY = height / Math.max(1, sh);
                for (float y = stepY - 0.5f; y < height; y += stepY) canvas.drawLine(0, y, width, y, gaps);
            }
        }
        if (effect == 7) {
            // NTSC: soft colour fringing bands + slight wash.
            wash.setColor(Color.argb(Math.round(14 * k), 255, 180, 120));
            canvas.drawRect(0, 0, width, height, wash);
            gaps.setStrokeWidth(Math.max(1f, width / Math.max(1, sw) / 2f));
            float step = width / Math.max(1, sw) * 3f;
            int[] tint = {Color.argb(Math.round(28 * k), 255, 60, 60),
                    Color.argb(Math.round(28 * k), 60, 255, 60),
                    Color.argb(Math.round(28 * k), 60, 60, 255)};
            int i = 0;
            for (float x = 0; x < width; x += step / 3f) { gaps.setColor(tint[i++ % 3]); canvas.drawLine(x, 0, x, height, gaps); }
        }
        if (effect == 4 || effect == 6) {
            // Vignette: darkened corners (CRT includes it).
            float radius = Math.max(width, height) * 0.75f;
            RadialGradient gradient = new RadialGradient(width / 2f, height / 2f, radius,
                    new int[]{Color.TRANSPARENT, Color.argb(Math.round(170 * k), 0, 0, 0)},
                    new float[]{0.55f, 1f}, Shader.TileMode.CLAMP);
            wash.setShader(gradient);
            canvas.drawRect(0, 0, width, height, wash);
            wash.setShader(null);
        }
    }

    private void prepare(float width, float height, int sourceWidth, int sourceHeight) {
        if (width == cachedWidth && height == cachedHeight && sourceWidth == cachedSourceWidth
                && sourceHeight == cachedSourceHeight) return;
        int length = (sourceWidth + sourceHeight) * 4;
        if (grid.length != length) grid = new float[length];
        int point = 0;
        // Match nearest-neighbour pixel boundaries, including fractional Fit scales.
        // A minified repeating texture aliases thin gaps into periodically dark bands.
        for (int x = 1; x <= sourceWidth; x++) {
            float edge = Math.round(x * width / sourceWidth);
            grid[point++] = edge - .5f; grid[point++] = 0;
            grid[point++] = edge - .5f; grid[point++] = height;
        }
        for (int y = 1; y <= sourceHeight; y++) {
            float edge = Math.round(y * height / sourceHeight);
            grid[point++] = 0; grid[point++] = edge - .5f;
            grid[point++] = width; grid[point++] = edge - .5f;
        }
        cachedWidth = width; cachedHeight = height;
        cachedSourceWidth = sourceWidth; cachedSourceHeight = sourceHeight;
    }
}
