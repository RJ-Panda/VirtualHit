package com.virtualhit.app;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;

public class ColorPickerDialog extends Dialog {

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    private final String titleText;
    private final OnColorSelectedListener listener;
    private final float[] hsv = new float[3];

    private HueWheelView hueWheelView;
    private SeekBar brightnessSeek;
    private TextView txtBrightnessPct;
    private View colorPreview;
    private TextView txtHex;

    public ColorPickerDialog(@NonNull Context context, String titleText, int initialColor, OnColorSelectedListener listener) {
        super(context);
        this.titleText = titleText;
        this.listener = listener;
        Color.colorToHSV(initialColor, hsv);
        if (hsv[2] < 0.05f) {
            hsv[2] = 0.05f;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        Context ctx = getContext();
        int pad = dpToPx(ctx, 16);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, pad, pad, pad);

        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(Color.parseColor("#232736"));
        rootBg.setCornerRadius(dpToPx(ctx, 14));
        rootBg.setStroke(dpToPx(ctx, 1), Color.parseColor("#3D455C"));
        root.setBackground(rootBg);

        // Header
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        header.setPadding(0, 0, 0, dpToPx(ctx, 10));

        TextView title = new TextView(ctx);
        title.setText(titleText);
        title.setTextSize(15);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.parseColor("#00E5FF"));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        header.addView(title);
        root.addView(header);

        // Hue + Saturation Wheel
        int wheelSize = dpToPx(ctx, 176);
        hueWheelView = new HueWheelView(ctx);
        LinearLayout.LayoutParams wheelParams = new LinearLayout.LayoutParams(wheelSize, wheelSize);
        wheelParams.setMargins(0, 0, 0, dpToPx(ctx, 12));
        hueWheelView.setLayoutParams(wheelParams);
        hueWheelView.setHueSat(hsv[0], hsv[1]);
        hueWheelView.setOnWheelChangeListener((h, s) -> {
            hsv[0] = h;
            hsv[1] = s;
            updatePreview();
        });
        root.addView(hueWheelView);

        // Brightness Header Row
        LinearLayout brightHeader = new LinearLayout(ctx);
        brightHeader.setOrientation(LinearLayout.HORIZONTAL);
        brightHeader.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView lblBright = new TextView(ctx);
        lblBright.setText("Brightness");
        lblBright.setTextColor(Color.WHITE);
        lblBright.setTextSize(12);
        lblBright.setTypeface(null, Typeface.BOLD);
        lblBright.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        txtBrightnessPct = new TextView(ctx);
        txtBrightnessPct.setTextColor(Color.parseColor("#94A3B8"));
        txtBrightnessPct.setTextSize(12);

        brightHeader.addView(lblBright);
        brightHeader.addView(txtBrightnessPct);
        root.addView(brightHeader);

        // Brightness SeekBar (5% - 100%)
        brightnessSeek = new SeekBar(ctx);
        brightnessSeek.setMax(95);
        brightnessSeek.setProgress(Math.max(0, Math.min(95, Math.round(hsv[2] * 100) - 5)));
        LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekParams.setMargins(0, dpToPx(ctx, 4), 0, dpToPx(ctx, 12));
        brightnessSeek.setLayoutParams(seekParams);
        brightnessSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    hsv[2] = (progress + 5) / 100.0f;
                    updatePreview();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        root.addView(brightnessSeek);

        // Preview + Action Row
        LinearLayout bottomRow = new LinearLayout(ctx);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        bottomRow.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 8), dpToPx(ctx, 10), dpToPx(ctx, 8));
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(Color.parseColor("#1B1E29"));
        barBg.setCornerRadius(dpToPx(ctx, 8));
        barBg.setStroke(dpToPx(ctx, 1), Color.parseColor("#3D455C"));
        bottomRow.setBackground(barBg);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        colorPreview = new View(ctx);
        LinearLayout.LayoutParams swParams = new LinearLayout.LayoutParams(dpToPx(ctx, 32), dpToPx(ctx, 22));
        swParams.setMargins(0, 0, dpToPx(ctx, 8), 0);
        colorPreview.setLayoutParams(swParams);

        txtHex = new TextView(ctx);
        txtHex.setTextColor(Color.WHITE);
        txtHex.setTextSize(12);
        txtHex.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        txtHex.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        Button btnCancel = new Button(ctx);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(Color.WHITE);
        btnCancel.setTextSize(12);
        btnCancel.setAllCaps(false);
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(Color.parseColor("#343B52"));
        cancelBg.setCornerRadius(dpToPx(ctx, 7));
        btnCancel.setBackground(cancelBg);
        btnCancel.setPadding(dpToPx(ctx, 12), dpToPx(ctx, 6), dpToPx(ctx, 12), dpToPx(ctx, 6));
        LinearLayout.LayoutParams cancelP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(ctx, 34));
        cancelP.setMargins(0, 0, dpToPx(ctx, 6), 0);
        btnCancel.setLayoutParams(cancelP);
        btnCancel.setOnClickListener(v -> dismiss());

        Button btnApply = new Button(ctx);
        btnApply.setText("Apply");
        btnApply.setTextColor(Color.parseColor("#061519"));
        btnApply.setTextSize(12);
        btnApply.setTypeface(null, Typeface.BOLD);
        btnApply.setAllCaps(false);
        GradientDrawable applyBg = new GradientDrawable();
        applyBg.setColor(Color.parseColor("#00B099"));
        applyBg.setCornerRadius(dpToPx(ctx, 7));
        btnApply.setBackground(applyBg);
        btnApply.setPadding(dpToPx(ctx, 14), dpToPx(ctx, 6), dpToPx(ctx, 14), dpToPx(ctx, 6));
        btnApply.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(ctx, 34)));
        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onColorSelected(Color.HSVToColor(hsv));
            }
            dismiss();
        });

        bottomRow.addView(colorPreview);
        bottomRow.addView(txtHex);
        bottomRow.addView(btnCancel);
        bottomRow.addView(btnApply);
        root.addView(bottomRow);

        setContentView(root);
        if (getWindow() != null) {
            getWindow().setLayout(dpToPx(ctx, 320), ViewGroup.LayoutParams.WRAP_CONTENT);
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        updatePreview();
    }

    private void updatePreview() {
        int col = Color.HSVToColor(hsv);
        if (colorPreview != null) {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(col);
            gd.setCornerRadius(dpToPx(getContext(), 6));
            gd.setStroke(dpToPx(getContext(), 1), Color.WHITE);
            colorPreview.setBackground(gd);
        }
        if (txtHex != null) {
            txtHex.setText(String.format("#%06X", (0xFFFFFF & col)));
        }
        if (txtBrightnessPct != null) {
            txtBrightnessPct.setText(Math.round(hsv[2] * 100) + "%");
        }
    }

    private int dpToPx(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static class HueWheelView extends View {
        interface OnWheelChangeListener {
            void onChanged(float hue, float sat);
        }

        private Bitmap wheelBitmap;
        private float hue = 0f;
        private float sat = 1f;
        private OnWheelChangeListener listener;

        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleInner = new Paint(Paint.ANTI_ALIAS_FLAG);

        public HueWheelView(Context context) {
            super(context);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(3f);
            borderPaint.setColor(Color.parseColor("#475569"));

            reticleOuter.setStyle(Paint.Style.STROKE);
            reticleOuter.setStrokeWidth(4f);
            reticleOuter.setColor(Color.BLACK);

            reticleInner.setStyle(Paint.Style.STROKE);
            reticleInner.setStrokeWidth(2.5f);
            reticleInner.setColor(Color.WHITE);
        }

        public void setHueSat(float h, float s) {
            this.hue = h;
            this.sat = Math.max(0f, Math.min(1f, s));
            invalidate();
        }

        public void setOnWheelChangeListener(OnWheelChangeListener listener) {
            this.listener = listener;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            int size = Math.min(w, h);
            if (size <= 0) return;

            wheelBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            int[] pixels = new int[size * size];
            float r = size / 2.0f;
            float[] tempHsv = new float[]{0f, 0f, 1.0f};

            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float dx = x - r;
                    float dy = y - r;
                    float dist = (float) Math.hypot(dx, dy);
                    if (dist <= r) {
                        float deg = (float) Math.toDegrees(Math.atan2(dy, dx));
                        if (deg < 0) deg += 360f;
                        tempHsv[0] = deg;
                        tempHsv[1] = Math.min(1f, dist / r);
                        pixels[y * size + x] = Color.HSVToColor(tempHsv);
                    } else {
                        pixels[y * size + x] = Color.TRANSPARENT;
                    }
                }
            }
            wheelBitmap.setPixels(pixels, 0, size, 0, 0, size, size);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2.0f;
            float cy = getHeight() / 2.0f;
            float r = Math.min(cx, cy) - 2f;

            if (wheelBitmap != null) {
                canvas.drawBitmap(wheelBitmap, cx - wheelBitmap.getWidth() / 2.0f, cy - wheelBitmap.getHeight() / 2.0f, bitmapPaint);
            }
            canvas.drawCircle(cx, cy, r, borderPaint);

            double rad = Math.toRadians(hue);
            float rx = cx + (float) Math.cos(rad) * sat * r;
            float ry = cy + (float) Math.sin(rad) * sat * r;
            canvas.drawCircle(rx, ry, 11f, reticleOuter);
            canvas.drawCircle(rx, ry, 10f, reticleInner);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                float cx = getWidth() / 2.0f;
                float cy = getHeight() / 2.0f;
                float r = Math.min(cx, cy);
                float dx = event.getX() - cx;
                float dy = event.getY() - cy;

                float deg = (float) Math.toDegrees(Math.atan2(dy, dx));
                if (deg < 0) deg += 360f;
                hue = deg;
                sat = Math.min(1f, (float) Math.hypot(dx, dy) / Math.max(1f, r));
                invalidate();
                if (listener != null) {
                    listener.onChanged(hue, sat);
                }
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}
