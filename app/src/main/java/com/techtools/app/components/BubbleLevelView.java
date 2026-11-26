package com.techtools.app.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import com.techtools.app.R;

/** Decorative preview defaults to no reading: never presents a simulated measurement as live. */
public class BubbleLevelView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int outline, cyan, success, background;
    private float x, y;
    private boolean ready, level;
    public BubbleLevelView(Context context, @Nullable AttributeSet attributes) {
        super(context, attributes);
        outline = context.getColor(R.color.outline); cyan = context.getColor(R.color.cyan);
        success = context.getColor(R.color.success); background = context.getColor(R.color.surface);
    }
    public void setReading(float x, float y, boolean ready, boolean level) {
        this.x = x; this.y = y; this.ready = ready; this.level = level;
        invalidate();
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * 0.42f;
        paint.setStyle(Paint.Style.FILL); paint.setColor(background);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2 * getResources().getDisplayMetrics().density);
        paint.setColor(outline);
        canvas.drawCircle(cx, cy, radius, paint);
        canvas.drawCircle(cx, cy, radius * 0.65f, paint);
        canvas.drawLine(cx - radius, cy, cx + radius, cy, paint);
        canvas.drawLine(cx, cy - radius, cx, cy + radius, paint);
        for (int degrees = 0; degrees < 360; degrees += 15) {
            double a = Math.toRadians(degrees);
            canvas.drawLine(cx + (float) Math.cos(a) * radius * 0.9f,
                    cy + (float) Math.sin(a) * radius * 0.9f,
                    cx + (float) Math.cos(a) * radius,
                    cy + (float) Math.sin(a) * radius, paint);
        }
        paint.setColor(ready ? cyan : outline);
        canvas.drawCircle(cx, cy, radius * 0.16f, paint);
        if (!ready) return;
        // A real bubble moves toward the raised edge (opposite gravity's screen projection).
        float dx = -x / 30f, dy = y / 30f;
        float magnitude = (float) Math.hypot(dx, dy);
        if (magnitude > 1) { dx /= magnitude; dy /= magnitude; }
        float bx = cx + dx * radius * 0.8f, by = cy + dy * radius * 0.8f;
        paint.setColor(level ? success : cyan);
        paint.setStyle(Paint.Style.FILL); paint.setAlpha(55);
        canvas.drawCircle(bx, by, radius * 0.15f, paint);
        paint.setAlpha(255); paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(bx, by, radius * 0.15f, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(bx, by, radius * 0.035f, paint);
    }
}
