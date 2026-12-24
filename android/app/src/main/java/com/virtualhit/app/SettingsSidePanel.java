package com.virtualhit.app;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

public class SettingsSidePanel extends FrameLayout {

    public static final int COLOR_DRAWER_BG = Color.parseColor("#2A2E3D");
    public static final int COLOR_SIDEBAR_BG = Color.parseColor("#212533");
    public static final int COLOR_CARD_BG = Color.parseColor("#232736");
    public static final int COLOR_HEADER_BG = Color.parseColor("#232736");
    public static final int COLOR_BORDER = Color.parseColor("#3D455C");
    public static final int COLOR_BUTTON = Color.parseColor("#0F3153");
    public static final int COLOR_ACCENT = Color.parseColor("#00B099");
    public static final int COLOR_ACCENT_BRIGHT = Color.parseColor("#00E5FF");

    private static final int TAB_CONNECTION = 0;
    private static final int TAB_APPEARANCE = 1;
    private static final int TAB_LAYOUT = 2;
    private static final int TAB_GAMEPLAY = 3;

    private final HitboxView hitboxView;
    private final SocketClient socketClient;
    private final OnPanelEventListener eventListener;

    private LinearLayout panelContainer;
    private TextView txtConnectionPill;
    private View dotConnection;

    // Sidebar navigation
    private final LinearLayout[] navItems = new LinearLayout[4];
    private final TextView[] navLabels = new TextView[4];
    private final View[] tabPages = new View[4];
    private int activeTab = TAB_APPEARANCE;

    // Connection Controls
    private EditText editHost;
    private EditText editPort;

    // Appearance & Lights
    private View swatchBgColor;
    private TextView txtBgHex;
    private Switch swLights;
    private SeekBar sbLightsSpeed;
    private TextView txtLightSpeedVal;
    private Switch swResponsiveLights;
    private LinearLayout btnLightDefault;
    private LinearLayout btnLightCustom;
    private TextView txtLightDefault;
    private TextView txtLightCustom;
    private View swatchLightColor;

    // Layout Controls
    private Spinner spinSlot;
    private Switch swShowText;
    private Switch swEditMode;
    private LinearLayout layoutEditorControls;
    private TextView txtSelectedButtonLabel;
    private RadioGroup rgShape;
    private RadioButton rbRound, rbSquare;
    private LinearLayout squareControls;
    private SeekBar sbWidth, sbHeight, sbRadius;
    private TextView lblWidthVal, lblHeightVal, lblRadiusVal;
    private View swatchBtnNorm, swatchBtnPress;

    // Gameplay & Haptics
    private Switch swHaptics;
    private LinearLayout hapticsIntensityLayout;
    private SeekBar sbHapticIntensity;
    private TextView lblHapticVal;

    private boolean isOpen = false;
    private boolean syncingEditSwitch = false;

    public interface OnPanelEventListener {
        void onSaveConnection(String host, int port);
        void onSaveLayoutSlot(int slotIndex);
        void onLoadLayoutSlot(int slotIndex);
        void onLayoutChanged();
    }

    public SettingsSidePanel(Context context, HitboxView hitboxView, SocketClient socketClient, OnPanelEventListener eventListener) {
        super(context);
        this.hitboxView = hitboxView;
        this.socketClient = socketClient;
        this.eventListener = eventListener;
        init(context);
    }

    private void init(Context context) {
        setBackgroundColor(Color.parseColor("#AA000000"));
        setVisibility(GONE);
        setOnClickListener(v -> closePanel());

        panelContainer = new LinearLayout(context);
        panelContainer.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(COLOR_DRAWER_BG);
        dialogBg.setCornerRadius(dpToPx(context, 16));
        dialogBg.setStroke(dpToPx(context, 1), COLOR_BORDER);
        panelContainer.setBackground(dialogBg);
        panelContainer.setClickable(true);

        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int maxWidth = Math.min(dpToPx(context, 780), dm.widthPixels - dpToPx(context, 32));
        int maxHeight = Math.min(dpToPx(context, 460), dm.heightPixels - dpToPx(context, 24));

        LayoutParams params = new LayoutParams(maxWidth, maxHeight);
        params.gravity = Gravity.CENTER;
        panelContainer.setLayoutParams(params);

        // --- Header Bar ---
        LinearLayout headerBar = new LinearLayout(context);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.CENTER_VERTICAL);
        headerBar.setPadding(dpToPx(context, 16), dpToPx(context, 10), dpToPx(context, 14), dpToPx(context, 10));
        GradientDrawable headerBg = new GradientDrawable();
        headerBg.setColor(COLOR_HEADER_BG);
        headerBg.setCornerRadii(new float[]{
                dpToPx(context, 16), dpToPx(context, 16),
                dpToPx(context, 16), dpToPx(context, 16),
                0, 0, 0, 0
        });
        headerBar.setBackground(headerBg);

        TextView titleText = new TextView(context);
        titleText.setText("VirtualHit Settings");
        titleText.setTextColor(COLOR_ACCENT_BRIGHT);
        titleText.setTextSize(16);
        titleText.setTypeface(null, Typeface.BOLD);
        titleText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        headerBar.addView(titleText);

        headerBar.addView(createConnectionPill(context));

        Button btnCloseTop = new Button(context);
        btnCloseTop.setText("✕");
        btnCloseTop.setTextColor(Color.WHITE);
        btnCloseTop.setTextSize(14);
        btnCloseTop.setPadding(0, 0, 0, 0);
        btnCloseTop.setBackground(createRoundedDrawable(Color.parseColor("#343B52"), 8));
        LinearLayout.LayoutParams btnCloseParams = new LinearLayout.LayoutParams(dpToPx(context, 32), dpToPx(context, 32));
        btnCloseParams.setMargins(dpToPx(context, 10), 0, 0, 0);
        btnCloseTop.setLayoutParams(btnCloseParams);
        btnCloseTop.setOnClickListener(v -> closePanel());
        headerBar.addView(btnCloseTop);

        panelContainer.addView(headerBar);

        View headerDivider = new View(context);
        headerDivider.setBackgroundColor(COLOR_BORDER);
        headerDivider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(context, 1)));
        panelContainer.addView(headerDivider);

        // --- Body: Left Sidebar + Right Content Pane ---
        LinearLayout bodySplit = new LinearLayout(context);
        bodySplit.setOrientation(LinearLayout.HORIZONTAL);
        bodySplit.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        // Left Sidebar Rail
        LinearLayout sidebarRail = new LinearLayout(context);
        sidebarRail.setOrientation(LinearLayout.VERTICAL);
        sidebarRail.setPadding(dpToPx(context, 10), dpToPx(context, 10), dpToPx(context, 10), dpToPx(context, 10));
        GradientDrawable sideBg = new GradientDrawable();
        sideBg.setColor(COLOR_SIDEBAR_BG);
        sideBg.setCornerRadii(new float[]{0, 0, 0, 0, 0, 0, dpToPx(context, 16), dpToPx(context, 16)});
        sidebarRail.setBackground(sideBg);
        sidebarRail.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(context, 185), ViewGroup.LayoutParams.MATCH_PARENT));

        String[] tabTitles = new String[]{"Connection", "Appearance & Lights", "Layout Editor", "Gameplay & Haptics"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dpToPx(context, 12), dpToPx(context, 10), dpToPx(context, 12), dpToPx(context, 10));
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ip.setMargins(0, 0, 0, dpToPx(context, 6));
            item.setLayoutParams(ip);

            TextView lbl = new TextView(context);
            lbl.setText(tabTitles[i]);
            lbl.setTextSize(13);
            lbl.setTypeface(null, Typeface.BOLD);
            lbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            TextView arrow = new TextView(context);
            arrow.setText("›");
            arrow.setTextColor(Color.parseColor("#94A3B8"));
            arrow.setTextSize(15);

            item.addView(lbl);
            item.addView(arrow);
            item.setOnClickListener(v -> selectTab(idx));

            navItems[i] = item;
            navLabels[i] = lbl;
            sidebarRail.addView(item);
        }

        View railSpacer = new View(context);
        railSpacer.setLayoutParams(new LinearLayout.LayoutParams(1, 0, 1.0f));
        sidebarRail.addView(railSpacer);

        TextView footer = new TextView(context);
        footer.setText("VirtualHit v1.5.0\nby RJ Panda");
        footer.setTextColor(Color.parseColor("#64748B"));
        footer.setTextSize(10);
        footer.setPadding(dpToPx(context, 8), dpToPx(context, 4), dpToPx(context, 8), dpToPx(context, 2));
        sidebarRail.addView(footer);

        bodySplit.addView(sidebarRail);

        View railDivider = new View(context);
        railDivider.setBackgroundColor(COLOR_BORDER);
        railDivider.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(context, 1), ViewGroup.LayoutParams.MATCH_PARENT));
        bodySplit.addView(railDivider);

        // Right Content Pane
        ScrollView contentScroll = new ScrollView(context);
        contentScroll.setFillViewport(true);
        contentScroll.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));

        FrameLayout contentHost = new FrameLayout(context);
        contentHost.setPadding(dpToPx(context, 14), dpToPx(context, 12), dpToPx(context, 14), dpToPx(context, 12));

        tabPages[TAB_CONNECTION] = createConnectionContent(context);
        tabPages[TAB_APPEARANCE] = createAppearanceContent(context);
        tabPages[TAB_LAYOUT] = createLayoutEditorContent(context);
        tabPages[TAB_GAMEPLAY] = createGameplayContent(context);

        for (View page : tabPages) {
            contentHost.addView(page);
        }

        contentScroll.addView(contentHost);
        bodySplit.addView(contentScroll);

        panelContainer.addView(bodySplit);
        addView(panelContainer);

        selectTab(TAB_APPEARANCE);
    }

    private void selectTab(int tabIndex) {
        this.activeTab = tabIndex;
        for (int i = 0; i < 4; i++) {
            boolean selected = (i == tabIndex);
            tabPages[i].setVisibility(selected ? VISIBLE : GONE);

            GradientDrawable navBg = new GradientDrawable();
            if (selected) {
                navBg.setColor(Color.parseColor("#2900B099"));
                navBg.setStroke(dpToPx(getContext(), 1), COLOR_ACCENT);
                navLabels[i].setTextColor(COLOR_ACCENT_BRIGHT);
            } else {
                navBg.setColor(Color.TRANSPARENT);
                navLabels[i].setTextColor(Color.parseColor("#94A3B8"));
            }
            navBg.setCornerRadius(dpToPx(getContext(), 9));
            navItems[i].setBackground(navBg);
        }
    }

    public void openPanel() {
        if (isOpen) return;
        isOpen = true;
        updateConnectionStatusPill();
        refreshAppearanceStates();
        syncEditMode(hitboxView.isEditMode());
        setVisibility(VISIBLE);

        panelContainer.setAlpha(0f);
        panelContainer.setScaleX(0.90f);
        panelContainer.setScaleY(0.90f);
        panelContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(180)
                .start();
    }

    public void closePanel() {
        if (!isOpen) return;
        isOpen = false;
        panelContainer.animate()
                .alpha(0f)
                .scaleX(0.90f)
                .scaleY(0.90f)
                .setDuration(140)
                .withEndAction(() -> setVisibility(GONE))
                .start();
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void syncEditMode(boolean editMode) {
        if (swEditMode == null) return;
        syncingEditSwitch = true;
        swEditMode.setChecked(editMode);
        if (layoutEditorControls != null) {
            layoutEditorControls.setVisibility(editMode ? VISIBLE : GONE);
        }
        syncingEditSwitch = false;
    }

    public void updateConnectionStatusPill() {
        if (txtConnectionPill != null) {
            new Handler(Looper.getMainLooper()).post(() -> {
                boolean connected = socketClient != null && socketClient.isConnected();
                dotConnection.setBackground(createRoundedDrawable(
                        connected ? Color.parseColor("#00E676") : Color.parseColor("#FF1744"), 10));
                txtConnectionPill.setText(hitboxView.getConnectionStatusText());
            });
        }
    }

    private View createConnectionPill(Context ctx) {
        LinearLayout pill = new LinearLayout(ctx);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 4), dpToPx(ctx, 8), dpToPx(ctx, 4));
        pill.setBackground(createRoundedDrawable(Color.parseColor("#2E354A"), 20));

        dotConnection = new View(ctx);
        LinearLayout.LayoutParams dotP = new LinearLayout.LayoutParams(dpToPx(ctx, 9), dpToPx(ctx, 9));
        dotP.setMargins(0, 0, dpToPx(ctx, 7), 0);
        dotConnection.setLayoutParams(dotP);
        dotConnection.setBackground(createRoundedDrawable(Color.parseColor("#FF1744"), 5));

        txtConnectionPill = new TextView(ctx);
        txtConnectionPill.setText("• Disconnected");
        txtConnectionPill.setTextColor(Color.WHITE);
        txtConnectionPill.setTextSize(11);
        txtConnectionPill.setTypeface(null, Typeface.BOLD);

        Button btnReconnect = new Button(ctx);
        btnReconnect.setText("Reconnect");
        btnReconnect.setTextColor(Color.WHITE);
        btnReconnect.setTextSize(10);
        btnReconnect.setAllCaps(false);
        btnReconnect.setBackground(createRoundedDrawable(COLOR_BUTTON, 6));
        btnReconnect.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 2), dpToPx(ctx, 10), dpToPx(ctx, 2));
        LinearLayout.LayoutParams btnP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dpToPx(ctx, 26));
        btnP.setMargins(dpToPx(ctx, 8), 0, 0, 0);
        btnReconnect.setLayoutParams(btnP);
        btnReconnect.setOnClickListener(v -> {
            if (socketClient != null) {
                socketClient.connect();
                updateConnectionStatusPill();
            }
        });

        pill.addView(dotConnection);
        pill.addView(txtConnectionPill);
        pill.addView(btnReconnect);
        return pill;
    }

    // --- Tab 1: Connection ---
    private View createConnectionContent(Context ctx) {
        LinearLayout card = createCardBox(ctx, "Server Connection");

        TextView lblHost = createFieldLabel(ctx, "Host IP");
        editHost = new EditText(ctx);
        editHost.setText("127.0.0.1");
        editHost.setTextColor(Color.WHITE);
        editHost.setTextSize(13);
        editHost.setBackground(createInputDrawable(ctx));
        editHost.setPadding(dpToPx(ctx, 12), dpToPx(ctx, 8), dpToPx(ctx, 12), dpToPx(ctx, 8));

        TextView lblPort = createFieldLabel(ctx, "Port");
        lblPort.setPadding(0, dpToPx(ctx, 8), 0, dpToPx(ctx, 4));
        editPort = new EditText(ctx);
        editPort.setText("8888");
        editPort.setTextColor(Color.WHITE);
        editPort.setTextSize(13);
        editPort.setBackground(createInputDrawable(ctx));
        editPort.setPadding(dpToPx(ctx, 12), dpToPx(ctx, 8), dpToPx(ctx, 12), dpToPx(ctx, 8));

        Button btnSaveConn = createStyledFullButton(ctx, "Save & Connect");
        btnSaveConn.setOnClickListener(v -> {
            String h = editHost.getText().toString().trim();
            int p = 8888;
            try { p = Integer.parseInt(editPort.getText().toString().trim()); } catch (Exception ignored) {}
            if (eventListener != null) eventListener.onSaveConnection(h, p);
            updateConnectionStatusPill();
        });

        card.addView(lblHost);
        card.addView(editHost);
        card.addView(lblPort);
        card.addView(editPort);
        card.addView(btnSaveConn);
        return card;
    }

    // --- Tab 2: Appearance & Lights ---
    private View createAppearanceContent(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Left Card: Background
        LinearLayout bgCard = createCardBox(ctx, "Background");
        LinearLayout.LayoutParams leftP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        leftP.setMargins(0, 0, dpToPx(ctx, 8), 0);
        bgCard.setLayoutParams(leftP);

        LinearLayout bgLabelRow = new LinearLayout(ctx);
        bgLabelRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView lblBg = createFieldLabel(ctx, "Canvas Background");
        lblBg.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        txtBgHex = new TextView(ctx);
        txtBgHex.setTextColor(Color.parseColor("#94A3B8"));
        txtBgHex.setTextSize(11);
        txtBgHex.setTypeface(Typeface.MONOSPACE);
        bgLabelRow.addView(lblBg);
        bgLabelRow.addView(txtBgHex);
        bgCard.addView(bgLabelRow);

        LinearLayout bgBtnRow = new LinearLayout(ctx);
        bgBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        bgBtnRow.setPadding(0, dpToPx(ctx, 8), 0, 0);

        swatchBgColor = new View(ctx);
        LinearLayout btnCustomBg = createColorActionButton(ctx, "Custom Color", swatchBgColor, v -> {
            new ColorPickerDialog(ctx, "Background Custom Color", hitboxView.getBackgroundColor(), color -> {
                hitboxView.setBackgroundColor(color);
                refreshAppearanceStates();
                if (eventListener != null) eventListener.onLayoutChanged();
            }).show();
        });

        LinearLayout btnResetBg = createModeButton(ctx, "Default Mode", null, v -> {
            hitboxView.resetBackgroundColor();
            refreshAppearanceStates();
            if (eventListener != null) eventListener.onLayoutChanged();
        });

        bgBtnRow.addView(btnCustomBg);
        bgBtnRow.addView(btnResetBg);
        bgCard.addView(bgBtnRow);

        // Right Card: Light Effect Controls
        LinearLayout lightCard = createCardBox(ctx, "Light Effect Controls");
        LinearLayout.LayoutParams rightP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        rightP.setMargins(dpToPx(ctx, 8), 0, 0, 0);
        lightCard.setLayoutParams(rightP);

        swLights = createStyledSwitch(ctx, "Edge Glow");
        swLights.setChecked(hitboxView.isLightsEnabled());
        swLights.setOnCheckedChangeListener((bv, isChecked) -> {
            hitboxView.setLightsEnabled(isChecked);
            if (eventListener != null) eventListener.onLayoutChanged();
        });
        lightCard.addView(swLights);

        LinearLayout spdRow = new LinearLayout(ctx);
        spdRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView lblSpd = createFieldLabel(ctx, "Light Cycle Speed");
        lblSpd.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        txtLightSpeedVal = new TextView(ctx);
        txtLightSpeedVal.setTextColor(Color.parseColor("#94A3B8"));
        txtLightSpeedVal.setTextSize(11);
        spdRow.addView(lblSpd);
        spdRow.addView(txtLightSpeedVal);
        lightCard.addView(spdRow);

        sbLightsSpeed = new SeekBar(ctx);
        sbLightsSpeed.setMax(300);
        sbLightsSpeed.setProgress((int) (hitboxView.getLightsSpeed() * 100));
        sbLightsSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                float spd = Math.max(0.2f, progress / 100.0f);
                hitboxView.setLightsSpeed(spd);
                txtLightSpeedVal.setText(String.format("%.1fx", spd));
                if (fromUser && eventListener != null) eventListener.onLayoutChanged();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        lightCard.addView(sbLightsSpeed);

        swResponsiveLights = createStyledSwitch(ctx, "Responsive (Touch Glow Only)");
        swResponsiveLights.setChecked(hitboxView.isResponsiveLights());
        swResponsiveLights.setOnCheckedChangeListener((bv, isChecked) -> {
            hitboxView.setResponsiveLights(isChecked);
            if (eventListener != null) eventListener.onLayoutChanged();
        });
        lightCard.addView(swResponsiveLights);

        TextView lblLightMode = createFieldLabel(ctx, "Light Color Mode");
        lblLightMode.setPadding(0, dpToPx(ctx, 6), 0, dpToPx(ctx, 6));
        lightCard.addView(lblLightMode);

        LinearLayout lightModeRow = new LinearLayout(ctx);
        lightModeRow.setOrientation(LinearLayout.HORIZONTAL);

        txtLightDefault = new TextView(ctx);
        btnLightDefault = createModeButton(ctx, "Default Mode", txtLightDefault, v -> {
            hitboxView.setCustomLightColorMode(false);
            refreshAppearanceStates();
            if (eventListener != null) eventListener.onLayoutChanged();
        });

        swatchLightColor = new View(ctx);
        txtLightCustom = new TextView(ctx);
        btnLightCustom = createColorModeButton(ctx, "Custom Color", swatchLightColor, txtLightCustom, v -> {
            hitboxView.setCustomLightColorMode(true);
            refreshAppearanceStates();
            new ColorPickerDialog(ctx, "Light Effect Custom Color", hitboxView.getCustomLightColor(), color -> {
                hitboxView.setCustomLightColor(color);
                hitboxView.setCustomLightColorMode(true);
                refreshAppearanceStates();
                if (eventListener != null) eventListener.onLayoutChanged();
            }).show();
        });

        lightModeRow.addView(btnLightDefault);
        lightModeRow.addView(btnLightCustom);
        lightCard.addView(lightModeRow);

        row.addView(bgCard);
        row.addView(lightCard);

        refreshAppearanceStates();
        return row;
    }

    private void refreshAppearanceStates() {
        if (swatchBgColor != null) {
            int bg = hitboxView.getBackgroundColor();
            styleSwatch(swatchBgColor, bg);
            txtBgHex.setText(String.format("#%06X", (0xFFFFFF & bg)));
        }
        if (txtLightSpeedVal != null) {
            txtLightSpeedVal.setText(String.format("%.1fx", hitboxView.getLightsSpeed()));
        }
        if (btnLightDefault != null && btnLightCustom != null) {
            boolean custom = hitboxView.isCustomLightColorMode();
            styleModeButton(btnLightDefault, txtLightDefault, !custom);
            styleModeButton(btnLightCustom, txtLightCustom, custom);
            styleSwatch(swatchLightColor, hitboxView.getCustomLightColor());
        }
    }

    // --- Tab 3: Layout Editor (Backup + Slots) ---
    private View createLayoutEditorContent(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Left Card: Slots & Toggles
        LinearLayout slotsCard = createCardBox(ctx, "Layout Slots & Display");
        LinearLayout.LayoutParams leftP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        leftP.setMargins(0, 0, dpToPx(ctx, 8), 0);
        slotsCard.setLayoutParams(leftP);

        slotsCard.addView(createFieldLabel(ctx, "Select Layout Slot"));

        spinSlot = new Spinner(ctx);
        spinSlot.setBackground(createInputDrawable(ctx));
        String[] slots = new String[]{"Custom 1 (Default Hitbox)", "Custom 2 (Gamepad)", "Custom 3 (Racing)"};
        spinSlot.setAdapter(new WhiteTextSpinnerAdapter(ctx, slots));
        slotsCard.addView(spinSlot);

        LinearLayout slotBtnRow = new LinearLayout(ctx);
        slotBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        slotBtnRow.setPadding(0, dpToPx(ctx, 8), 0, dpToPx(ctx, 8));

        Button btnSaveSlot = createStyledRowButton(ctx, "Save Slot");
        btnSaveSlot.setOnClickListener(v -> {
            int pos = spinSlot.getSelectedItemPosition() + 1;
            if (eventListener != null) eventListener.onSaveLayoutSlot(pos);
        });

        Button btnLoadSlot = createStyledRowButton(ctx, "Load Slot");
        btnLoadSlot.setOnClickListener(v -> {
            int pos = spinSlot.getSelectedItemPosition() + 1;
            if (eventListener != null) eventListener.onLoadLayoutSlot(pos);
        });

        slotBtnRow.addView(btnSaveSlot);
        slotBtnRow.addView(btnLoadSlot);
        slotsCard.addView(slotBtnRow);

        swShowText = createStyledSwitch(ctx, "Show Button Text Labels");
        swShowText.setChecked(hitboxView.isShowButtonText());
        swShowText.setOnCheckedChangeListener((bv, isChecked) -> {
            hitboxView.setShowButtonText(isChecked);
            if (eventListener != null) eventListener.onLayoutChanged();
        });
        slotsCard.addView(swShowText);

        swEditMode = createStyledSwitch(ctx, "Interactive Layout Edit Mode");
        swEditMode.setChecked(hitboxView.isEditMode());
        swEditMode.setOnCheckedChangeListener((bv, isChecked) -> {
            if (syncingEditSwitch) return;
            hitboxView.setEditMode(isChecked);
            layoutEditorControls.setVisibility(isChecked ? VISIBLE : GONE);
        });
        slotsCard.addView(swEditMode);

        // Right Card: Redundant Backup Editor Controls
        LinearLayout editorCard = createCardBox(ctx, "Element Editor (Backup)");
        LinearLayout.LayoutParams rightP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        rightP.setMargins(dpToPx(ctx, 8), 0, 0, 0);
        editorCard.setLayoutParams(rightP);

        layoutEditorControls = new LinearLayout(ctx);
        layoutEditorControls.setOrientation(LinearLayout.VERTICAL);
        layoutEditorControls.setVisibility(hitboxView.isEditMode() ? VISIBLE : GONE);

        LinearLayout actionRow = new LinearLayout(ctx);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        Button btnAdd = createStyledRowButton(ctx, "Add");
        btnAdd.setOnClickListener(v -> showAddButtonPicker(ctx));

        Button btnDel = createStyledRowButton(ctx, "Delete");
        btnDel.setOnClickListener(v -> hitboxView.deleteSelectedButton());

        Button btnReset = createStyledRowButton(ctx, "Set Default");
        btnReset.setOnClickListener(v -> hitboxView.resetSelectedButtonToDefault());

        actionRow.addView(btnAdd);
        actionRow.addView(btnDel);
        actionRow.addView(btnReset);
        layoutEditorControls.addView(actionRow);

        txtSelectedButtonLabel = createFieldLabel(ctx, "Selected: None (Tap button)");
        txtSelectedButtonLabel.setPadding(0, dpToPx(ctx, 8), 0, dpToPx(ctx, 4));
        layoutEditorControls.addView(txtSelectedButtonLabel);

        rgShape = new RadioGroup(ctx);
        rgShape.setOrientation(RadioGroup.HORIZONTAL);

        rbRound = new RadioButton(ctx);
        rbRound.setText("Round");
        rbRound.setTextColor(Color.WHITE);
        rbRound.setTextSize(12);

        rbSquare = new RadioButton(ctx);
        rbSquare.setText("Square / Rect");
        rbSquare.setTextColor(Color.WHITE);
        rbSquare.setTextSize(12);

        rgShape.addView(rbRound);
        rgShape.addView(rbSquare);
        rgShape.setOnCheckedChangeListener((group, checkedId) -> {
            HitboxButton sel = hitboxView.getSelectedButton();
            if (sel != null) {
                boolean isSq = (checkedId == rbSquare.getId());
                if (sel.isDisc || sel.isJoystick) return;
                hitboxView.updateSelectedButtonShape(isSq ? HitboxButton.Shape.SQUARE : HitboxButton.Shape.CIRCLE);
                squareControls.setVisibility(isSq ? VISIBLE : GONE);
            }
        });
        layoutEditorControls.addView(rgShape);

        lblRadiusVal = createFieldLabel(ctx, "Overall Size");
        sbRadius = new SeekBar(ctx);
        sbRadius.setMax(220);
        sbRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && hitboxView.getSelectedButton() != null) {
                    float size = Math.max(20, progress);
                    lblRadiusVal.setText("Overall Size: " + (int) size + "px");
                    hitboxView.updateSelectedButtonDimensions(size * 2, size * 2);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        layoutEditorControls.addView(lblRadiusVal);
        layoutEditorControls.addView(sbRadius);

        squareControls = new LinearLayout(ctx);
        squareControls.setOrientation(LinearLayout.VERTICAL);
        squareControls.setVisibility(GONE);

        lblWidthVal = createFieldLabel(ctx, "Width");
        sbWidth = new SeekBar(ctx);
        sbWidth.setMax(300);

        lblHeightVal = createFieldLabel(ctx, "Height");
        sbHeight = new SeekBar(ctx);
        sbHeight.setMax(300);

        SeekBar.OnSeekBarChangeListener dimListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && hitboxView.getSelectedButton() != null) {
                    float w = Math.max(30, sbWidth.getProgress());
                    float h = Math.max(30, sbHeight.getProgress());
                    lblWidthVal.setText("Width: " + (int) w + "px");
                    lblHeightVal.setText("Height: " + (int) h + "px");
                    hitboxView.updateSelectedButtonDimensions(w, h);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        };
        sbWidth.setOnSeekBarChangeListener(dimListener);
        sbHeight.setOnSeekBarChangeListener(dimListener);

        squareControls.addView(lblWidthVal);
        squareControls.addView(sbWidth);
        squareControls.addView(lblHeightVal);
        squareControls.addView(sbHeight);
        layoutEditorControls.addView(squareControls);

        LinearLayout colorsRow = new LinearLayout(ctx);
        colorsRow.setOrientation(LinearLayout.HORIZONTAL);
        colorsRow.setPadding(0, dpToPx(ctx, 8), 0, 0);

        swatchBtnNorm = new View(ctx);
        LinearLayout btnNorm = createColorActionButton(ctx, "Normal Color", swatchBtnNorm, v -> {
            HitboxButton sel = hitboxView.getSelectedButton();
            if (sel != null) {
                new ColorPickerDialog(ctx, sel.label + " — Normal Color", sel.normalColor, color -> {
                    hitboxView.updateSelectedButtonColor(color, sel.pressedColor);
                    updateSelectedButtonUI(sel);
                }).show();
            }
        });

        swatchBtnPress = new View(ctx);
        LinearLayout btnPress = createColorActionButton(ctx, "Pressed Color", swatchBtnPress, v -> {
            HitboxButton sel = hitboxView.getSelectedButton();
            if (sel != null) {
                new ColorPickerDialog(ctx, sel.label + " — Pressed Color", sel.pressedColor, color -> {
                    hitboxView.updateSelectedButtonColor(sel.normalColor, color);
                    updateSelectedButtonUI(sel);
                }).show();
            }
        });

        colorsRow.addView(btnNorm);
        colorsRow.addView(btnPress);
        layoutEditorControls.addView(colorsRow);

        editorCard.addView(layoutEditorControls);
        row.addView(slotsCard);
        row.addView(editorCard);
        return row;
    }

    // --- Tab 4: Gameplay & Haptics ---
    private View createGameplayContent(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Left Card: SOCD & Turbo
        LinearLayout socdTurboCard = createCardBox(ctx, "SOCD & Turbo");
        LinearLayout.LayoutParams leftP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        leftP.setMargins(0, 0, dpToPx(ctx, 8), 0);
        socdTurboCard.setLayoutParams(leftP);

        socdTurboCard.addView(createFieldLabel(ctx, "SOCD Cleaning Rule"));

        Spinner spinSocd = new Spinner(ctx);
        spinSocd.setBackground(createInputDrawable(ctx));
        String[] socdOptions = new String[]{
                "Neutral: L+R=N, D+U=N (SF6)",
                "Up Priority: L+R=N, D+U=Up",
                "Last Input Priority"
        };
        spinSocd.setAdapter(new WhiteTextSpinnerAdapter(ctx, socdOptions));
        spinSocd.setSelection(hitboxView.getSocdMode());
        spinSocd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                hitboxView.setSocdMode(position);
                if (socketClient != null && socketClient.isConnected()) {
                    socketClient.sendSocdModeChange(position);
                }
                if (eventListener != null) eventListener.onLayoutChanged();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        socdTurboCard.addView(spinSocd);

        Switch swTurboGlobal = createStyledSwitch(ctx, "Enable Turbo Mode");
        swTurboGlobal.setChecked(hitboxView.isTurboEnabledGlobal());
        swTurboGlobal.setOnCheckedChangeListener((bv, isChecked) -> {
            hitboxView.setTurboEnabledGlobal(isChecked);
            if (eventListener != null) eventListener.onLayoutChanged();
        });
        socdTurboCard.addView(swTurboGlobal);

        TextView lblFreq = createFieldLabel(ctx, "Rapid-Fire Speed: " + hitboxView.getTurboFrequency() + " / sec");
        SeekBar sbTurboFreq = new SeekBar(ctx);
        sbTurboFreq.setMax(19);
        sbTurboFreq.setProgress(hitboxView.getTurboFrequency() - 1);
        sbTurboFreq.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int freq = progress + 1;
                hitboxView.setTurboFrequency(freq);
                lblFreq.setText("Rapid-Fire Speed: " + freq + " / sec");
                if (fromUser && eventListener != null) eventListener.onLayoutChanged();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        socdTurboCard.addView(lblFreq);
        socdTurboCard.addView(sbTurboFreq);

        // Right Card: Haptics
        LinearLayout hapticsCard = createCardBox(ctx, "Haptics");
        LinearLayout.LayoutParams rightP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        rightP.setMargins(dpToPx(ctx, 8), 0, 0, 0);
        hapticsCard.setLayoutParams(rightP);

        swHaptics = createStyledSwitch(ctx, "Vibration Touch Feedback");
        swHaptics.setChecked(hitboxView.isHapticsEnabled());
        swHaptics.setOnCheckedChangeListener((buttonView, isChecked) -> {
            hitboxView.setHapticsEnabled(isChecked);
            hapticsIntensityLayout.setVisibility(isChecked ? VISIBLE : GONE);
            if (eventListener != null) eventListener.onLayoutChanged();
        });
        hapticsCard.addView(swHaptics);

        hapticsIntensityLayout = new LinearLayout(ctx);
        hapticsIntensityLayout.setOrientation(LinearLayout.VERTICAL);
        hapticsIntensityLayout.setVisibility(hitboxView.isHapticsEnabled() ? VISIBLE : GONE);

        lblHapticVal = createFieldLabel(ctx, "Vibration Intensity: " + hitboxView.getVibrationIntensity() + "ms");
        sbHapticIntensity = new SeekBar(ctx);
        sbHapticIntensity.setMax(50);
        sbHapticIntensity.setProgress(hitboxView.getVibrationIntensity());
        sbHapticIntensity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int val = Math.max(1, progress);
                hitboxView.setVibrationIntensity(val);
                lblHapticVal.setText("Vibration Intensity: " + val + "ms");
                if (fromUser && eventListener != null) eventListener.onLayoutChanged();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        hapticsIntensityLayout.addView(lblHapticVal);
        hapticsIntensityLayout.addView(sbHapticIntensity);
        hapticsCard.addView(hapticsIntensityLayout);

        // Gyroscope Settings
        TextView lblGyroTitle = createFieldLabel(ctx, "Gyroscope Tilt Range");
        lblGyroTitle.setPadding(0, dpToPx(ctx, 10), 0, dpToPx(ctx, 2));
        GyroController gc = hitboxView.getGyroController();
        int curTilt = gc != null ? Math.round(gc.getMaxTiltDegrees()) : 35;
        TextView lblTiltVal = createFieldLabel(ctx, "Max Tilt Angle: " + curTilt + "°");
        lblTiltVal.setTextColor(Color.parseColor("#94A3B8"));

        SeekBar sbTilt = new SeekBar(ctx);
        sbTilt.setMax(45); // 15..60
        sbTilt.setProgress(Math.max(0, curTilt - 15));
        sbTilt.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int deg = progress + 15;
                lblTiltVal.setText("Max Tilt Angle: " + deg + "°");
                if (hitboxView.getGyroController() != null) {
                    hitboxView.getGyroController().setMaxTiltDegrees(deg);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        Button btnResetGyro = createStyledFullButton(ctx, "Reset Gyroscope to 0");
        btnResetGyro.setOnClickListener(v -> hitboxView.recalibrateGyro());

        hapticsCard.addView(lblGyroTitle);
        hapticsCard.addView(lblTiltVal);
        hapticsCard.addView(sbTilt);
        hapticsCard.addView(btnResetGyro);

        row.addView(socdTurboCard);
        row.addView(hapticsCard);
        return row;
    }

    public void updateSelectedButtonUI(HitboxButton btn) {
        if (txtSelectedButtonLabel == null) return;
        if (btn == null) {
            txtSelectedButtonLabel.setText("Selected: None (Tap button)");
            squareControls.setVisibility(GONE);
            rbRound.setEnabled(true);
            rbSquare.setEnabled(true);
            return;
        }
        txtSelectedButtonLabel.setText("Selected: " + btn.label + " (" + btn.id + ")");
        styleSwatch(swatchBtnNorm, btn.normalColor);
        styleSwatch(swatchBtnPress, btn.pressedColor);

        boolean lockShape = btn.isShapeLocked();
        rgShape.setAlpha(lockShape ? 0.35f : 1.0f);
        rbRound.setEnabled(!lockShape);
        rbSquare.setEnabled(!lockShape);

        if (lockShape) {
            rbRound.setChecked(true);
            squareControls.setVisibility(GONE);
        } else {
            boolean isSq = (btn.shape == HitboxButton.Shape.SQUARE || btn.isPillShape);
            rbSquare.setChecked(isSq);
            rbRound.setChecked(!isSq);
            squareControls.setVisibility(isSq ? VISIBLE : GONE);
        }

        sbWidth.setProgress((int) btn.getEffectiveWidth());
        sbHeight.setProgress((int) btn.getEffectiveHeight());
        sbRadius.setProgress((int) btn.radius);
        lblRadiusVal.setText("Overall Size: " + (int) btn.radius + "px");
        lblWidthVal.setText("Width: " + (int) btn.getEffectiveWidth() + "px");
        lblHeightVal.setText("Height: " + (int) btn.getEffectiveHeight() + "px");
    }

    private void showAddButtonPicker(Context ctx) {
        Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        int maxWidth = Math.min(dpToPx(ctx, 480), dm.widthPixels - dpToPx(ctx, 32));
        int maxHeight = Math.min(dpToPx(ctx, 440), dm.heightPixels - dpToPx(ctx, 24));

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dpToPx(ctx, 16), dpToPx(ctx, 14), dpToPx(ctx, 16), dpToPx(ctx, 14));

        GradientDrawable dialogBg = new GradientDrawable();
        dialogBg.setColor(COLOR_DRAWER_BG);
        dialogBg.setCornerRadius(dpToPx(ctx, 14));
        dialogBg.setStroke(dpToPx(ctx, 1), COLOR_BORDER);
        root.setBackground(dialogBg);

        LinearLayout headerBar = new LinearLayout(ctx);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.CENTER_VERTICAL);
        headerBar.setPadding(0, 0, 0, dpToPx(ctx, 10));

        TextView title = new TextView(ctx);
        title.setText("Add Controller Element");
        title.setTextSize(15);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(COLOR_ACCENT_BRIGHT);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        Button btnCloseDlg = new Button(ctx);
        btnCloseDlg.setText("✕");
        btnCloseDlg.setTextColor(Color.WHITE);
        btnCloseDlg.setTextSize(14);
        btnCloseDlg.setPadding(0, 0, 0, 0);
        btnCloseDlg.setBackground(createRoundedDrawable(Color.parseColor("#343B52"), 8));
        btnCloseDlg.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(ctx, 30), dpToPx(ctx, 30)));
        btnCloseDlg.setOnClickListener(v -> dialog.dismiss());

        headerBar.addView(title);
        headerBar.addView(btnCloseDlg);
        root.addView(headerBar);

        ScrollView scrollView = new ScrollView(ctx);
        scrollView.setFillViewport(true);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout listContent = new LinearLayout(ctx);
        listContent.setOrientation(LinearLayout.VERTICAL);

        String[] buttonNames = new String[]{
                "Steering Wheel (LX Axis)", "Throttle Pedal (RT Analog)",
                "Brake Pedal (LT Analog)", "Combined Pedal (LT / RT)",
                "Gyroscope Reset Button (0)",
                "D-Pad Rose (Orbital Halo)", "ABXY Action Rose (Orbital Halo)",
                "A (Light Kick)", "X (Light Punch)", "B (Medium Kick)", "Y (Medium Punch)",
                "RB (Heavy Punch)", "RT (Heavy Kick)", "LB (Extra Punch)", "LT (Extra Kick)",
                "Left Stick (LS)", "Right Stick (RS)",
                "L3 (Press Left Stick)", "R3 (Press Right Stick)",
                "SELECT (Coin)", "START (Options)", "HOME (Guide)", "TM (Turbo Mode)",
                "LEFT (◄)", "DOWN (▼)", "RIGHT (►)", "UP (▲)"
        };

        String[] buttonIds = new String[]{
                "WHEEL", "PEDAL_RT", "PEDAL_LT", "PEDAL_COMBINED", "GYRO_RESET",
                "DPAD_DISC", "ABXY_DISC",
                "LK", "LP", "MK", "MP",
                "HP", "HK", "AP", "AK",
                "LEFT_STICK", "RIGHT_STICK",
                "L3", "R3",
                "SEL", "STA", "HOM", "TPAD",
                "LEFT", "DOWN", "RIGHT", "UP"
        };

        String[] labels = new String[]{
                "WHEEL", "RT", "LT", "LT/RT", "GYRO 0",
                "D-Pad", "ABXY Pad",
                "A", "X", "B", "Y",
                "RB", "RT", "LB", "LT",
                "LS", "RS",
                "L3", "R3",
                "SEL", "STA", "HOME", "TM",
                "◄", "▼", "►", "▲"
        };

        int[] bitFlags = new int[]{
                HitboxButton.BIT_STEERING_WHEEL, HitboxButton.BIT_PEDAL_THROTTLE,
                HitboxButton.BIT_PEDAL_BRAKE, HitboxButton.BIT_PEDAL_COMBINED, HitboxButton.BIT_GYRO_RESET,
                0, 0,
                HitboxButton.BIT_LK, HitboxButton.BIT_LP, HitboxButton.BIT_MK, HitboxButton.BIT_MP,
                HitboxButton.BIT_HP, HitboxButton.BIT_HK, HitboxButton.BIT_AP, HitboxButton.BIT_AK,
                HitboxButton.BIT_LEFT_STICK, HitboxButton.BIT_RIGHT_STICK,
                HitboxButton.BIT_L3, HitboxButton.BIT_R3,
                HitboxButton.BIT_SELECT, HitboxButton.BIT_START, HitboxButton.BIT_HOME, HitboxButton.BIT_TOUCHPAD,
                HitboxButton.BIT_LEFT, HitboxButton.BIT_DOWN, HitboxButton.BIT_RIGHT, HitboxButton.BIT_UP
        };

        for (int i = 0; i < buttonNames.length; i++) {
            final int index = i;
            TextView itemText = new TextView(ctx);
            itemText.setText("• " + buttonNames[i]);
            itemText.setTextColor(Color.WHITE);
            itemText.setTextSize(13);
            itemText.setTypeface(null, Typeface.BOLD);
            itemText.setPadding(dpToPx(ctx, 12), dpToPx(ctx, 10), dpToPx(ctx, 12), dpToPx(ctx, 10));

            LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            itemParams.setMargins(0, dpToPx(ctx, 3), 0, dpToPx(ctx, 3));
            itemText.setLayoutParams(itemParams);
            itemText.setBackground(createRoundedDrawable(COLOR_CARD_BG, 8));

            itemText.setOnClickListener(v -> {
                String id = buttonIds[index];
                if ("DPAD_DISC".equals(id)) {
                    hitboxView.addDiscButton(HitboxButton.DiscType.DPAD);
                } else if ("ABXY_DISC".equals(id)) {
                    hitboxView.addDiscButton(HitboxButton.DiscType.ABXY);
                } else {
                    hitboxView.addButtonById(id, labels[index], "", bitFlags[index],
                            Color.parseColor("#1E293B"), COLOR_ACCENT);
                }
                dialog.dismiss();
            });

            listContent.addView(itemText);
        }

        scrollView.addView(listContent);
        root.addView(scrollView);

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(maxWidth, maxHeight);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    public static class WhiteTextSpinnerAdapter extends ArrayAdapter<String> {
        public WhiteTextSpinnerAdapter(Context context, String[] objects) {
            super(context, android.R.layout.simple_spinner_item, objects);
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = super.getView(position, convertView, parent);
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                tv.setTextColor(Color.WHITE);
                tv.setTextSize(12);
                tv.setTypeface(null, Typeface.BOLD);
                tv.setPadding(16, 12, 16, 12);
            }
            return v;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            View v = super.getDropDownView(position, convertView, parent);
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                tv.setTextColor(Color.WHITE);
                tv.setBackgroundColor(Color.parseColor("#1B1E29"));
                tv.setTextSize(12);
                tv.setPadding(24, 18, 24, 18);
            }
            return v;
        }
    }

    // --- UI Helpers ---
    private LinearLayout createCardBox(Context ctx, String title) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(ctx, 14), dpToPx(ctx, 12), dpToPx(ctx, 14), dpToPx(ctx, 12));

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(COLOR_CARD_BG);
        gd.setCornerRadius(dpToPx(ctx, 10));
        gd.setStroke(dpToPx(ctx, 1), COLOR_BORDER);
        card.setBackground(gd);

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title.toUpperCase());
        tvTitle.setTextColor(COLOR_ACCENT_BRIGHT);
        tvTitle.setTextSize(11);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(0, 0, 0, dpToPx(ctx, 8));
        card.addView(tvTitle);
        return card;
    }

    private TextView createFieldLabel(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#E2E8F0"));
        tv.setTextSize(12);
        tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private GradientDrawable createRoundedDrawable(int fillColor, int cornerRadiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dpToPx(getContext(), cornerRadiusDp));
        return gd;
    }

    private GradientDrawable createInputDrawable(Context ctx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor("#1B1E29"));
        gd.setCornerRadius(dpToPx(ctx, 8));
        gd.setStroke(dpToPx(ctx, 1), COLOR_BORDER);
        return gd;
    }

    private void styleSwatch(View v, int color) {
        if (v == null) return;
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dpToPx(getContext(), 4));
        gd.setStroke(dpToPx(getContext(), 1), Color.WHITE);
        v.setBackground(gd);
    }

    private LinearLayout createColorActionButton(Context ctx, String label, View swatch, OnClickListener listener) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 8), dpToPx(ctx, 10), dpToPx(ctx, 8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_BUTTON);
        bg.setCornerRadius(dpToPx(ctx, 8));
        bg.setStroke(dpToPx(ctx, 1), Color.parseColor("#1E4B7A"));
        btn.setBackground(bg);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        p.setMargins(dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3));
        btn.setLayoutParams(p);

        LinearLayout.LayoutParams swP = new LinearLayout.LayoutParams(dpToPx(ctx, 13), dpToPx(ctx, 13));
        swP.setMargins(0, 0, dpToPx(ctx, 6), 0);
        swatch.setLayoutParams(swP);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11);
        tv.setTypeface(null, Typeface.BOLD);

        btn.addView(swatch);
        btn.addView(tv);
        btn.setOnClickListener(listener);
        return btn;
    }

    private LinearLayout createModeButton(Context ctx, String label, TextView textHolder, OnClickListener listener) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 8), dpToPx(ctx, 10), dpToPx(ctx, 8));
        btn.setBackground(createRoundedDrawable(COLOR_BUTTON, 8));

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        p.setMargins(dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3));
        btn.setLayoutParams(p);

        TextView tv = textHolder != null ? textHolder : new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11);
        tv.setTypeface(null, Typeface.BOLD);

        btn.addView(tv);
        btn.setOnClickListener(listener);
        return btn;
    }

    private LinearLayout createColorModeButton(Context ctx, String label, View swatch, TextView textHolder, OnClickListener listener) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dpToPx(ctx, 10), dpToPx(ctx, 8), dpToPx(ctx, 10), dpToPx(ctx, 8));

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        p.setMargins(dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3));
        btn.setLayoutParams(p);

        LinearLayout.LayoutParams swP = new LinearLayout.LayoutParams(dpToPx(ctx, 13), dpToPx(ctx, 13));
        swP.setMargins(0, 0, dpToPx(ctx, 6), 0);
        swatch.setLayoutParams(swP);

        textHolder.setText(label);
        textHolder.setTextColor(Color.WHITE);
        textHolder.setTextSize(11);
        textHolder.setTypeface(null, Typeface.BOLD);

        btn.addView(swatch);
        btn.addView(textHolder);
        btn.setOnClickListener(listener);
        return btn;
    }

    private void styleModeButton(LinearLayout btn, TextView tv, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        if (active) {
            bg.setColor(Color.parseColor("#3300B099"));
            bg.setStroke(dpToPx(getContext(), 1), COLOR_ACCENT_BRIGHT);
            tv.setTextColor(COLOR_ACCENT_BRIGHT);
        } else {
            bg.setColor(COLOR_BUTTON);
            bg.setStroke(dpToPx(getContext(), 1), Color.parseColor("#1E4B7A"));
            tv.setTextColor(Color.WHITE);
        }
        bg.setCornerRadius(dpToPx(getContext(), 8));
        btn.setBackground(bg);
    }

    private Button createStyledFullButton(Context ctx, String text) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setBackground(createRoundedDrawable(COLOR_BUTTON, 8));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(ctx, 38));
        p.setMargins(0, dpToPx(ctx, 12), 0, 0);
        btn.setLayoutParams(p);
        return btn;
    }

    private Button createStyledRowButton(Context ctx, String text) {
        Button btn = new Button(ctx);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(11);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setAllCaps(false);
        btn.setBackground(createRoundedDrawable(COLOR_BUTTON, 8));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                0, dpToPx(ctx, 34), 1.0f);
        p.setMargins(dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3), dpToPx(ctx, 3));
        btn.setLayoutParams(p);
        return btn;
    }

    private Switch createStyledSwitch(Context ctx, String text) {
        Switch sw = new Switch(ctx);
        sw.setText(text);
        sw.setTextColor(Color.WHITE);
        sw.setTextSize(12);
        sw.setPadding(0, dpToPx(ctx, 6), 0, dpToPx(ctx, 6));
        return sw;
    }

    private int dpToPx(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
