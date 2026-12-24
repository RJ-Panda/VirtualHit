package com.virtualhit.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

public class FloatingEditorPopup extends FrameLayout {

    public interface OnExitEditorListener {
        void onExitEditor();
    }

    private final HitboxView hitboxView;
    private final OnExitEditorListener exitListener;

    private final LinearLayout cardContainer;
    private final LinearLayout drawerContainer;
    private final LinearLayout extraPropsRow;

    private final TextView txtSelectedLabel;
    private final SeekBar sbSize;
    private final TextView txtSizeVal;
    private final View swatchNormal;
    private final View swatchPressed;
    private final Button btnExpand;

    private final RadioGroup rgShape;
    private final RadioButton rbRound;
    private final RadioButton rbSquare;

    private HitboxButton currentButton;
    private boolean isDrawerExpanded = false;
    private boolean updatingUi = false;

    private float dragStartRawX;
    private float dragStartRawY;
    private float dragStartTransX;
    private float dragStartTransY;

    public FloatingEditorPopup(Context context, HitboxView hitboxView, OnExitEditorListener exitListener) {
        super(context);
        this.hitboxView = hitboxView;
        this.exitListener = exitListener;

        setVisibility(GONE);

        cardContainer = new LinearLayout(context);
        cardContainer.setOrientation(LinearLayout.VERTICAL);
        updateContainerBackground(false);

        LayoutParams containerParams = new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        containerParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        containerParams.topMargin = dpToPx(context, 12);
        cardContainer.setLayoutParams(containerParams);
        cardContainer.setClickable(true);

        // --- Top Minimalist Pill Bar ---
        LinearLayout pillBar = new LinearLayout(context);
        pillBar.setOrientation(LinearLayout.HORIZONTAL);
        pillBar.setGravity(Gravity.CENTER_VERTICAL);
        pillBar.setPadding(dpToPx(context, 12), dpToPx(context, 6), dpToPx(context, 10), dpToPx(context, 6));

        // Drag Handle + Label
        LinearLayout dragHandle = new LinearLayout(context);
        dragHandle.setOrientation(LinearLayout.HORIZONTAL);
        dragHandle.setGravity(Gravity.CENTER_VERTICAL);
        dragHandle.setPadding(0, dpToPx(context, 2), dpToPx(context, 8), dpToPx(context, 2));

        TextView grip = new TextView(context);
        grip.setText("⋮⋮ ");
        grip.setTextColor(Color.parseColor("#94A3B8"));
        grip.setTextSize(14);
        grip.setTypeface(null, Typeface.BOLD);

        txtSelectedLabel = new TextView(context);
        txtSelectedLabel.setText("Button");
        txtSelectedLabel.setTextColor(Color.parseColor("#00E5FF"));
        txtSelectedLabel.setTextSize(13);
        txtSelectedLabel.setTypeface(null, Typeface.BOLD);

        dragHandle.addView(grip);
        dragHandle.addView(txtSelectedLabel);
        dragHandle.setOnTouchListener((v, event) -> handleDrag(event));
        pillBar.addView(dragHandle);

        // Size Slider
        TextView lblSize = new TextView(context);
        lblSize.setText("Size");
        lblSize.setTextColor(Color.WHITE);
        lblSize.setTextSize(11);
        lblSize.setTypeface(null, Typeface.BOLD);
        lblSize.setPadding(dpToPx(context, 4), 0, dpToPx(context, 4), 0);
        pillBar.addView(lblSize);

        sbSize = new SeekBar(context);
        sbSize.setMax(220);
        LinearLayout.LayoutParams sbParams = new LinearLayout.LayoutParams(dpToPx(context, 110), ViewGroup.LayoutParams.WRAP_CONTENT);
        sbSize.setLayoutParams(sbParams);
        sbSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !updatingUi && currentButton != null) {
                    float r = Math.max(20, progress);
                    txtSizeVal.setText(String.valueOf((int) r));
                    hitboxView.updateSelectedButtonDimensions(r * 2f, r * 2f);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        pillBar.addView(sbSize);

        txtSizeVal = new TextView(context);
        txtSizeVal.setText("60");
        txtSizeVal.setTextColor(Color.parseColor("#94A3B8"));
        txtSizeVal.setTextSize(11);
        txtSizeVal.setPadding(0, 0, dpToPx(context, 8), 0);
        pillBar.addView(txtSizeVal);

        // Normal Color Button
        swatchNormal = new View(context);
        LinearLayout btnNormal = createColorPillButton(context, "Normal", swatchNormal, v -> {
            if (currentButton == null) return;
            new ColorPickerDialog(context, currentButton.label + " — Normal Color", currentButton.normalColor, color -> {
                hitboxView.updateSelectedButtonColor(color, currentButton.pressedColor);
                updateSwatches();
            }).show();
        });
        pillBar.addView(btnNormal);

        // Pressed Color Button
        swatchPressed = new View(context);
        LinearLayout btnPressed = createColorPillButton(context, "Pressed", swatchPressed, v -> {
            if (currentButton == null) return;
            new ColorPickerDialog(context, currentButton.label + " — Pressed Color", currentButton.pressedColor, color -> {
                hitboxView.updateSelectedButtonColor(currentButton.normalColor, color);
                updateSwatches();
            }).show();
        });
        pillBar.addView(btnPressed);

        // Expand / Collapse Drawer Button (click listener attached after drawer & divider are initialized)
        btnExpand = createIconButton(context, "▾", null);
        pillBar.addView(btnExpand);

        // Deselect / Close Button
        Button btnClose = createIconButton(context, "✕", v -> hitboxView.setSelectedButton(null));
        pillBar.addView(btnClose);

        cardContainer.addView(pillBar);

        // --- Expandable Drawer ---
        drawerContainer = new LinearLayout(context);
        drawerContainer.setOrientation(LinearLayout.HORIZONTAL);
        drawerContainer.setGravity(Gravity.CENTER_VERTICAL);
        drawerContainer.setPadding(dpToPx(context, 12), dpToPx(context, 8), dpToPx(context, 12), dpToPx(context, 10));
        drawerContainer.setVisibility(GONE);

        // Divider line above drawer
        View divider = new View(context);
        divider.setBackgroundColor(Color.parseColor("#3D455C"));
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(context, 1)));

        // Shape Radio Buttons (disabled for Roses & Joysticks)
        rgShape = new RadioGroup(context);
        rgShape.setOrientation(RadioGroup.HORIZONTAL);

        rbRound = new RadioButton(context);
        rbRound.setText("Round");
        rbRound.setTextColor(Color.WHITE);
        rbRound.setTextSize(11);

        rbSquare = new RadioButton(context);
        rbSquare.setText("Square");
        rbSquare.setTextColor(Color.WHITE);
        rbSquare.setTextSize(11);

        rgShape.addView(rbRound);
        rgShape.addView(rbSquare);
        rgShape.setOnCheckedChangeListener((group, checkedId) -> {
            if (updatingUi || currentButton == null) return;
            if (currentButton.isDisc || currentButton.isJoystick) return;
            boolean isSq = (checkedId == rbSquare.getId());
            hitboxView.updateSelectedButtonShape(isSq ? HitboxButton.Shape.SQUARE : HitboxButton.Shape.CIRCLE);
        });
        drawerContainer.addView(rgShape);

        View spacer = new View(context);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(context, 12), 1));
        drawerContainer.addView(spacer);

        // Set Default -> Exit Editor -> Delete
        Button btnDefault = createDrawerActionButton(context, "Set Default", "#273244", "#475569", Color.WHITE, v -> {
            hitboxView.resetSelectedButtonToDefault();
        });
        Button btnExitEditor = createDrawerActionButton(context, "Exit Editor", "#0F3153", "#00B099", Color.parseColor("#00E5FF"), v -> {
            hitboxView.setEditMode(false);
            if (exitListener != null) {
                exitListener.onExitEditor();
            }
        });
        Button btnDelete = createDrawerActionButton(context, "Delete", "#4C1D2D", "#E11D48", Color.parseColor("#FDA4AF"), v -> {
            hitboxView.deleteSelectedButton();
        });

        drawerContainer.addView(btnDefault);
        drawerContainer.addView(btnExitEditor);
        drawerContainer.addView(btnDelete);

        // Wrap divider + drawer + extra racing/gyro row
        extraPropsRow = new LinearLayout(context);
        extraPropsRow.setOrientation(LinearLayout.HORIZONTAL);
        extraPropsRow.setGravity(Gravity.CENTER_VERTICAL);
        extraPropsRow.setPadding(dpToPx(context, 12), 0, dpToPx(context, 12), dpToPx(context, 10));
        extraPropsRow.setVisibility(GONE);

        LinearLayout drawerWrapper = new LinearLayout(context);
        drawerWrapper.setOrientation(LinearLayout.VERTICAL);
        drawerWrapper.addView(divider);
        drawerWrapper.addView(drawerContainer);
        drawerWrapper.addView(extraPropsRow);
        // Tie visibility to drawerContainer via helper
        btnExpand.setOnClickListener(v -> {
            isDrawerExpanded = !isDrawerExpanded;
            drawerContainer.setVisibility(isDrawerExpanded ? VISIBLE : GONE);
            divider.setVisibility(isDrawerExpanded ? VISIBLE : GONE);
            refreshExtraPropsRow();
            btnExpand.setText(isDrawerExpanded ? "▴" : "▾");
            updateContainerBackground(isDrawerExpanded);
        });
        divider.setVisibility(GONE);

        cardContainer.addView(drawerWrapper);
        addView(cardContainer);
    }

    public void updateSelection(HitboxButton button) {
        this.currentButton = button;
        if (button == null || !hitboxView.isEditMode()) {
            setVisibility(GONE);
            return;
        }

        setVisibility(VISIBLE);
        updatingUi = true;

        txtSelectedLabel.setText(button.label);
        int r = Math.max(20, Math.min(220, Math.round(button.radius)));
        sbSize.setProgress(r);
        txtSizeVal.setText(String.valueOf(r));
        updateSwatches();

        boolean lockShape = button.isShapeLocked();
        rgShape.setAlpha(lockShape ? 0.35f : 1.0f);
        rbRound.setEnabled(!lockShape);
        rbSquare.setEnabled(!lockShape);
        if (lockShape) {
            rbRound.setChecked(true);
        } else {
            boolean isSq = (button.shape == HitboxButton.Shape.SQUARE || button.isPillShape);
            rbSquare.setChecked(isSq);
            rbRound.setChecked(!isSq);
        }

        refreshExtraPropsRow();
        updatingUi = false;
    }

    private void refreshExtraPropsRow() {
        extraPropsRow.removeAllViews();
        if (!isDrawerExpanded || currentButton == null) {
            extraPropsRow.setVisibility(GONE);
            return;
        }
        Context ctx = getContext();
        boolean hasExtra = false;

        if (currentButton.isSteeringWheel) {
            hasExtra = true;
            String angLabel = currentButton.wheelAngleLimit <= 0 ? "Angle: ∞" : ("Angle: " + currentButton.wheelAngleLimit + "°");
            Button btnAngle = createDrawerActionButton(ctx, angLabel, "#1E293B", "#475569", Color.WHITE, v -> {
                int[] opts = new int[]{120, 180, 300, 360, -1};
                int idx = 0;
                for (int i = 0; i < opts.length; i++) {
                    if (opts[i] == currentButton.wheelAngleLimit) { idx = (i + 1) % opts.length; break; }
                }
                currentButton.wheelAngleLimit = opts[idx];
                hitboxView.postInvalidate();
                refreshExtraPropsRow();
            });
            CheckBox cbReset = createCompactCheck(ctx, "Auto-Reset", currentButton.wheelAutoReset, checked -> {
                currentButton.wheelAutoReset = checked;
            });
            CheckBox cbGyro = createCompactCheck(ctx, "Gyro (X)", currentButton.gyroEnabled, checked -> {
                currentButton.gyroEnabled = checked;
                currentButton.gyroAxisX = true;
                currentButton.gyroAxisY = false;
            });
            extraPropsRow.addView(btnAngle);
            extraPropsRow.addView(cbReset);
            extraPropsRow.addView(cbGyro);
        } else if (currentButton.isPedal) {
            hasExtra = true;
            CheckBox cbHoriz = createCompactCheck(ctx, "Horiz", currentButton.pedalHorizontal, checked -> {
                currentButton.pedalHorizontal = checked;
                hitboxView.postInvalidate();
            });
            CheckBox cbInv = createCompactCheck(ctx, "Invert", currentButton.pedalInvert, checked -> {
                currentButton.pedalInvert = checked;
                hitboxView.postInvalidate();
            });
            CheckBox cbMaint = createCompactCheck(ctx, "Maintain", currentButton.pedalMaintain, checked -> {
                currentButton.pedalMaintain = checked;
                if (!checked) currentButton.pedalValue = 0f;
                hitboxView.postInvalidate();
                refreshExtraPropsRow();
            });
            extraPropsRow.addView(cbHoriz);
            extraPropsRow.addView(cbInv);
            extraPropsRow.addView(cbMaint);

            if (currentButton.pedalType == HitboxButton.PEDAL_COMBINED) {
                Button btnDz = createDrawerActionButton(ctx, "DZ: " + Math.round(currentButton.combinedDeadzone * 100) + "%",
                        "#1E293B", "#475569", Color.WHITE, v -> {
                    float[] dzOpts = new float[]{0.0f, 0.05f, 0.08f, 0.12f, 0.18f};
                    int idx = 0;
                    for (int i = 0; i < dzOpts.length; i++) {
                        if (Math.abs(dzOpts[i] - currentButton.combinedDeadzone) < 0.02f) { idx = (i + 1) % dzOpts.length; break; }
                    }
                    currentButton.combinedDeadzone = dzOpts[idx];
                    hitboxView.postInvalidate();
                    refreshExtraPropsRow();
                });
                CheckBox cbGyro = createCompactCheck(ctx, "Gyro (Y)", currentButton.gyroEnabled, checked -> {
                    currentButton.gyroEnabled = checked;
                    currentButton.gyroAxisX = false;
                    currentButton.gyroAxisY = true;
                });
                extraPropsRow.addView(btnDz);
                extraPropsRow.addView(cbGyro);
            } else if (currentButton.pedalMaintain) {
                String[] dNames = new String[]{"Detect: Off", "Detect: Dec", "Detect: Inc"};
                Button btnDet = createDrawerActionButton(ctx, dNames[currentButton.pedalDetectMode],
                        "#1E293B", "#475569", Color.WHITE, v -> {
                    currentButton.pedalDetectMode = (currentButton.pedalDetectMode + 1) % 3;
                    refreshExtraPropsRow();
                });
                extraPropsRow.addView(btnDet);
            }
        } else if (currentButton.isJoystick) {
            hasExtra = true;
            CheckBox cbGyro = createCompactCheck(ctx, "Use Gyro", currentButton.gyroEnabled, checked -> {
                currentButton.gyroEnabled = checked;
                if (checked && !currentButton.gyroAxisX && !currentButton.gyroAxisY) {
                    currentButton.gyroAxisX = true;
                    currentButton.gyroAxisY = true;
                }
                refreshExtraPropsRow();
            });
            extraPropsRow.addView(cbGyro);
            if (currentButton.gyroEnabled) {
                extraPropsRow.addView(createCompactCheck(ctx, "Axis X", currentButton.gyroAxisX, c -> currentButton.gyroAxisX = c));
                extraPropsRow.addView(createCompactCheck(ctx, "Axis Y", currentButton.gyroAxisY, c -> currentButton.gyroAxisY = c));
            }
        }

        extraPropsRow.setVisibility(hasExtra ? VISIBLE : GONE);
    }

    private interface OnCheckChanged {
        void onChanged(boolean checked);
    }

    private CheckBox createCompactCheck(Context ctx, String label, boolean initial, OnCheckChanged cb) {
        CheckBox box = new CheckBox(ctx);
        box.setText(label);
        box.setTextColor(Color.WHITE);
        box.setTextSize(11);
        box.setChecked(initial);
        box.setOnCheckedChangeListener((bv, isChecked) -> cb.onChanged(isChecked));
        return box;
    }

    private void updateSwatches() {
        if (currentButton == null) return;
        styleSwatch(swatchNormal, currentButton.normalColor);
        styleSwatch(swatchPressed, currentButton.pressedColor);
    }

    private void styleSwatch(View v, int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dpToPx(getContext(), 3));
        gd.setStroke(dpToPx(getContext(), 1), Color.WHITE);
        v.setBackground(gd);
    }

    private void updateContainerBackground(boolean expanded) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#EE222634"));
        bg.setCornerRadius(dpToPx(getContext(), expanded ? 14 : 24));
        bg.setStroke(dpToPx(getContext(), 1), Color.parseColor("#475569"));
        cardContainer.setBackground(bg);
    }

    private boolean handleDrag(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragStartRawX = event.getRawX();
                dragStartRawY = event.getRawY();
                dragStartTransX = cardContainer.getTranslationX();
                dragStartTransY = cardContainer.getTranslationY();
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = event.getRawX() - dragStartRawX;
                float dy = event.getRawY() - dragStartRawY;
                float newX = dragStartTransX + dx;
                float newY = dragStartTransY + dy;

                int maxOffsetX = Math.max(0, (getWidth() - cardContainer.getWidth()) / 2);
                int maxOffsetY = Math.max(0, getHeight() - cardContainer.getHeight() - dpToPx(getContext(), 20));
                newX = Math.max(-maxOffsetX, Math.min(maxOffsetX, newX));
                newY = Math.max(0, Math.min(maxOffsetY, newY));

                cardContainer.setTranslationX(newX);
                cardContainer.setTranslationY(newY);
                return true;
        }
        return false;
    }

    private LinearLayout createColorPillButton(Context ctx, String text, View swatch, OnClickListener listener) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER_VERTICAL);
        btn.setPadding(dpToPx(ctx, 8), dpToPx(ctx, 5), dpToPx(ctx, 8), dpToPx(ctx, 5));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#0F3153"));
        bg.setCornerRadius(dpToPx(ctx, 7));
        bg.setStroke(dpToPx(ctx, 1), Color.parseColor("#1E4B7A"));
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(dpToPx(ctx, 3), 0, dpToPx(ctx, 3), 0);
        btn.setLayoutParams(p);

        LinearLayout.LayoutParams swP = new LinearLayout.LayoutParams(dpToPx(ctx, 12), dpToPx(ctx, 12));
        swP.setMargins(0, 0, dpToPx(ctx, 5), 0);
        swatch.setLayoutParams(swP);

        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11);
        tv.setTypeface(null, Typeface.BOLD);

        btn.addView(swatch);
        btn.addView(tv);
        btn.setOnClickListener(listener);
        return btn;
    }

    private Button createIconButton(Context ctx, String symbol, OnClickListener listener) {
        Button btn = new Button(ctx);
        btn.setText(symbol);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12);
        btn.setPadding(0, 0, 0, 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#334155"));
        bg.setCornerRadius(dpToPx(ctx, 6));
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dpToPx(ctx, 28), dpToPx(ctx, 28));
        p.setMargins(dpToPx(ctx, 3), 0, dpToPx(ctx, 2), 0);
        btn.setLayoutParams(p);
        btn.setOnClickListener(listener);
        return btn;
    }

    private Button createDrawerActionButton(Context ctx, String text, String fillHex, String strokeHex, int textColor, OnClickListener listener) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(11);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 4), dpToPx(ctx, 10), dpToPx(ctx, 4));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(fillHex));
        bg.setCornerRadius(dpToPx(ctx, 7));
        bg.setStroke(dpToPx(ctx, 1), Color.parseColor(strokeHex));
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(ctx, 30));
        p.setMargins(dpToPx(ctx, 3), 0, dpToPx(ctx, 3), 0);
        btn.setLayoutParams(p);
        btn.setOnClickListener(listener);
        return btn;
    }

    private int dpToPx(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
