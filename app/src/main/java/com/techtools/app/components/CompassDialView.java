package com.techtools.app.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import com.techtools.app.R;

/** Magnetic bearing at the top marker. Cardinal labels remain upright as the dial turns. */
public final class CompassDialView extends View {
    private static final String[] POINTS = {"N", "L", "S", "O"};
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path pointer = new Path();
    private final int accent, muted, outline;
    private int heading = -1;

    public CompassDialView(Context context) {
        super(context);
        accent = context.getColor(R.color.cyan);
        muted = context.getColor(R.color.text_secondary);
        outline = context.getColor(R.color.outline);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setHeading(int degrees) {
        if (heading == degrees) return;
        heading = degrees;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (heading < 0) return;
        float scale = Math.min(getWidth(), getHeight()) / 210f;
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.scale(scale, scale);
        pen.setStyle(Paint.Style.STROKE);
        pen.setStrokeWidth(1);
        pen.setColor(outline);
        canvas.drawCircle(0, 0, 90, pen);
        canvas.drawCircle(0, 0, 57, pen);
        canvas.drawLine(-14, 0, 14, 0, pen);
        canvas.drawLine(0, -14, 0, 14, pen);
        canvas.save();
        canvas.rotate(-heading);
        for (int tick = 0; tick < 72; tick++) {
            boolean major = tick % 6 == 0;
            pen.setColor(major ? muted : outline);
            pen.setStrokeWidth(major ? 2 : 1);
            canvas.drawLine(0, -90, 0, major ? -78 : -85, pen);
            canvas.rotate(5);
        }
        canvas.restore();
        pen.setStyle(Paint.Style.FILL);
        pen.setTextSize(15);
        pen.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < POINTS.length; i++) {
            double angle = Math.toRadians(i * 90 - heading);
            pen.setColor(i == 0 ? accent : muted);
            canvas.drawText(POINTS[i], (float) Math.sin(angle) * 68,
                    (float) -Math.cos(angle) * 68 - (pen.ascent() + pen.descent()) / 2, pen);
        }
        pen.setColor(accent);
        pointer.rewind();
        pointer.moveTo(-5, -101);
        pointer.lineTo(5, -101);
        pointer.lineTo(0, -92);
        pointer.close();
        canvas.drawPath(pointer, pen);
        canvas.drawCircle(0, 0, 3, pen);
        canvas.restore();
    }
}
