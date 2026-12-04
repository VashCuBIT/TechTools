package com.techtools.app.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import com.techtools.app.R;

/** Fixed side markers follow the phone; the central line follows the world horizon. */
public final class HorizonLevelView extends View {
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int outline, reference, accent, aligned;
    private float angle;
    private boolean level, verticalReference;

    public HorizonLevelView(Context context, AttributeSet attributes) {
        super(context, attributes);
        outline = context.getColor(R.color.outline);
        reference = context.getColor(R.color.text_primary);
        accent = context.getColor(R.color.cyan);
        aligned = context.getColor(R.color.success);
    }

    public void setReading(float angle, boolean verticalReference, boolean level) {
        this.angle = angle;
        this.verticalReference = verticalReference;
        this.level = level;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float unit = Math.min(getWidth() / 252f, getHeight() / 192f);
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.scale(unit, unit);
        pen.setStyle(Paint.Style.STROKE);
        pen.setColor(outline);
        pen.setStrokeWidth(1);
        canvas.drawCircle(0, 0, 78, pen);
        canvas.save();
        for (int tick = 0; tick < 72; tick++) {
            canvas.drawLine(0, -78, 0, tick % 6 == 0 ? -68 : -74, pen);
            canvas.rotate(5);
        }
        canvas.restore();
        pen.setStrokeCap(Paint.Cap.ROUND);
        pen.setStrokeWidth(3);
        pen.setColor(reference);
        canvas.save();
        if (verticalReference) canvas.rotate(90);
        float markerEnd = verticalReference ? 94 : 114;
        canvas.drawLine(-markerEnd, 0, -83, 0, pen);
        canvas.drawLine(83, 0, markerEnd, 0, pen);
        canvas.restore();
        canvas.rotate(angle);
        pen.setColor(level ? aligned : accent);
        canvas.drawLine(-77, 0, -5, 0, pen);
        canvas.drawLine(5, 0, 77, 0, pen);
        canvas.drawCircle(0, 0, 5, pen);
        canvas.restore();
    }
}
