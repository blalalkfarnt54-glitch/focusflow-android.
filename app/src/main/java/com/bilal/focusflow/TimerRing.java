package com.bilal.focusflow;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

public class TimerRing extends View {

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private final float stroke;
    private float progress = 1f;
    private boolean focus = true;

    public TimerRing(Context context) {
        this(context, null);
    }

    public TimerRing(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        stroke = 12 * density;
        setLayerType(LAYER_TYPE_SOFTWARE, null);

        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(stroke);
        track.setColor(0xFF12285A);

        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(stroke);
        arc.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setProgress(float p) {
        progress = Math.max(0f, Math.min(1f, p));
        invalidate();
    }

    public void setFocus(boolean f) {
        if (focus != f) {
            focus = f;
            applyShader();
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float pad = stroke + 6 * density;
        rect.set(pad, pad, w - pad, h - pad);
        applyShader();
    }

    private void applyShader() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        int c1 = focus ? 0xFF1D4ED8 : 0xFF059669;
        int c2 = focus ? 0xFF38BDF8 : 0xFF34D399;
        arc.setShader(new SweepGradient(w / 2f, h / 2f,
                new int[]{c1, c2, c1}, new float[]{0f, 0.5f, 1f}));
        arc.setShadowLayer(10 * density, 0, 0, c2);
    }

    @Override
    protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        c.drawOval(rect, track);
        if (progress > 0f) {
            c.save();
            c.rotate(-90, cx, cy);
            c.drawArc(rect, 0, 360f * progress, false, arc);
            c.restore();
        }
    }
  }
