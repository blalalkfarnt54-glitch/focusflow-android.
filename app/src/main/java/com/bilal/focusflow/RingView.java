package com.bilal.focusflow;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

public class RingView extends View {

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pctPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private final float stroke;
    private int progress = 0;

    public RingView(Context context) {
        this(context, null);
    }

    public RingView(Context context, AttributeSet attrs) {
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
        arc.setShadowLayer(10 * density, 0, 0, 0xFF38BDF8);

        pctPaint.setColor(Color.WHITE);
        pctPaint.setTextAlign(Paint.Align.CENTER);
        pctPaint.setTextSize(38 * density);
        pctPaint.setFakeBoldText(true);

        labelPaint.setColor(0xFFCBD5E1);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(12 * density);
    }

    public void setProgress(int p) {
        progress = Math.max(0, Math.min(100, p));
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float pad = stroke + 6 * density;
        rect.set(pad, pad, w - pad, h - pad);
        arc.setShader(new SweepGradient(w / 2f, h / 2f,
                new int[]{0xFF1D4ED8, 0xFF38BDF8, 0xFF1D4ED8},
                new float[]{0f, 0.5f, 1f}));
    }

    @Override
    protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;

        c.drawOval(rect, track);

        if (progress > 0) {
            c.save();
            c.rotate(-90, cx, cy);
            c.drawArc(rect, 0, 360f * progress / 100f, false, arc);
            c.restore();
        }

        String s = progress + "%";
        float baseline = cy + pctPaint.getTextSize() * 0.1f;
        c.drawTextRun(s, 0, s.length(), 0, s.length(), cx, baseline, false, pctPaint);
        c.drawText("من هدف اليوم", cx, baseline + labelPaint.getTextSize() * 1.6f, labelPaint);
    }
                       }
