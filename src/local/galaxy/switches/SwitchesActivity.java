// Copyright 2026 Frank Perez
// SPDX-License-Identifier: Apache-2.0
package local.galaxy.switches;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.content.res.ColorStateList;
import android.database.ContentObserver;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class SwitchesActivity extends Activity {
    private static final String L4S = "sem_wifi_l4s_enabled";
    private static final int OFF = 0, ON = 1, AUTO = 2;
    private static final int SURFACE = 0xfaffffff, INK = 0xff0f2a44, ACCENT = 0xff2861b8;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ContentObserver changes = new ContentObserver(handler) {
        @Override public void onChange(boolean selfChange) { refresh(); }
    };
    private Button locationButton, l4sButton;
    private TextView message;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[] {0xfff9f8ee, 0xffedf6ff, 0xffdceaf7}));
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(20));
        scroll.addView(page);
        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.switches);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        brand.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView publisher = text("Blue View", 20, true);
        publisher.setPadding(dp(12), 0, 0, 0);
        brand.addView(publisher);
        page.addView(brand);
        TextView title = text("Location Privacy Control for Samsung Galaxy", 28, true);
        title.setPadding(0, dp(16), 0, 0);
        page.addView(title);
        page.addView(text("By Frank Perez", 15, false));
        locationButton = addControl(page, "Location", "Green means device location is off. Red means permitted apps can use it.",
            R.string.location_what, R.string.location_why, R.string.location_how,
            R.string.location_who, R.string.location_technical);
        l4sButton = addControl(page, "Wi-Fi L4S", "Controls low-latency signaling on compatible Wi-Fi networks.",
            R.string.l4s_what, R.string.l4s_why, R.string.l4s_how,
            R.string.l4s_who, R.string.l4s_technical);
        message = text("", 15, false);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(message);
        LinearLayout links = new LinearLayout(this);
        links.setOrientation(LinearLayout.HORIZONTAL);
        addSiteLink(links, "Blue View", "https://blueview.ai");
        addSiteLink(links, "BVOS", "https://bvos.blueview.ai");
        page.addView(links);
        locationButton.setOnClickListener(v -> change(true));
        l4sButton.setOnClickListener(v -> change(false));
        setContentView(scroll);
        getWindow().getInsetsController().setSystemBarsAppearance(
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
    }

    private Button addControl(LinearLayout page, String name, String description,
                              int what, int why, int how, int who, int technical) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(SURFACE);
        background.setCornerRadius(dp(20));
        background.setStroke(dp(1), 0xffcfdfed);
        card.setBackground(background);
        LinearLayout.LayoutParams margins = new LinearLayout.LayoutParams(-1, -2);
        margins.topMargin = dp(16);
        page.addView(card, margins);
        card.addView(text(name, 23, true));
        card.addView(text(description, 16, false));
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setTextSize(17);
        button.setTextColor(INK);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
        size.topMargin = dp(10);
        card.addView(button, size);
        Button help = new Button(this, null, android.R.attr.borderlessButtonStyle);
        help.setAllCaps(false);
        help.setTextColor(ACCENT);
        help.setText("About " + name);
        card.addView(help);

        LinearLayout guide = new LinearLayout(this);
        guide.setOrientation(LinearLayout.VERTICAL);
        addExplanation(guide, "What it does", what);
        addExplanation(guide, "Why use it", why);
        addExplanation(guide, "How to use it", how);
        addExplanation(guide, "Who controls it", who);
        addExplanation(guide, "Technical details", technical);
        guide.setVisibility(View.GONE);
        card.addView(guide);
        help.setOnClickListener(v -> {
            boolean opening = guide.getVisibility() != View.VISIBLE;
            guide.setVisibility(opening ? View.VISIBLE : View.GONE);
            help.setText((opening ? "Hide guide for " : "About ") + name);
        });
        return button;
    }

    private void addSiteLink(LinearLayout row, String label, String url) {
        Button link = new Button(this, null, android.R.attr.borderlessButtonStyle);
        link.setText(label);
        link.setAllCaps(false);
        link.setTextColor(ACCENT);
        link.setContentDescription("Open " + label + " website");
        link.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException unavailable) {
                message.setText("Open " + url + " in a web browser.");
            }
        });
        row.addView(link);
    }

    private void addExplanation(LinearLayout guide, String heading, int body) {
        TextView section = text(heading, 17, true);
        section.setAccessibilityHeading(true);
        section.setPadding(0, dp(12), 0, dp(2));
        guide.addView(section);
        guide.addView(text(getString(body), 16, false));
    }

    private TextView text(String value, int sp, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(INK);
        view.setTextSize(sp);
        view.setPadding(0, dp(3), 0, dp(3));
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    @Override protected void onResume() {
        super.onResume();
        ContentResolver resolver = getContentResolver();
        resolver.registerContentObserver(Settings.Secure.getUriFor(Settings.Secure.LOCATION_MODE), false, changes);
        resolver.registerContentObserver(Settings.Global.getUriFor(L4S), false, changes);
        refresh();
    }

    @Override protected void onPause() {
        getContentResolver().unregisterContentObserver(changes);
        handler.removeCallbacksAndMessages(null);
        super.onPause();
    }

    private void refresh() {
        boolean location = getSystemService(LocationManager.class).isLocationEnabled();
        render(locationButton, "Location", location ? ON : OFF);
        int l4s = Settings.Global.getInt(getContentResolver(), L4S, -1);
        render(l4sButton, "L4S", l4s);
    }

    private void render(Button button, String name, int mode) {
        boolean available = mode == OFF || mode == ON || mode == AUTO;
        String state;
        int background;
        switch (mode) {
            case OFF:
                state = "OFF";
                background = button == locationButton ? 0xff186246 : 0xff506073;
                break;
            case ON:
                state = "ON";
                background = button == locationButton ? 0xff99354a : ACCENT;
                break;
            case AUTO:
                state = "AUTO";
                background = 0xff845502;
                break;
            default:
                state = "Unavailable";
                background = 0xff506073;
        }
        String action = mode == OFF ? "Tap to turn on" : "Tap to turn off";
        button.setEnabled(available);
        button.setText(available ? state + "   ·   " + action : state);
        button.setContentDescription(name + ", " + button.getText());
        button.setTextColor(0xffffffff);
        button.setBackgroundTintList(ColorStateList.valueOf(background));
    }

    private void change(boolean location) {
        ContentResolver resolver = getContentResolver();
        try {
            boolean accepted;
            if (location) {
                boolean enable = !getSystemService(LocationManager.class).isLocationEnabled();
                accepted = Settings.Secure.putInt(resolver, Settings.Secure.LOCATION_MODE,
                    enable ? Settings.Secure.LOCATION_MODE_HIGH_ACCURACY : Settings.Secure.LOCATION_MODE_OFF);
            } else {
                int current = Settings.Global.getInt(resolver, L4S, -1);
                if (current < OFF || current > AUTO) { refresh(); return; }
                accepted = Settings.Global.putInt(resolver, L4S, current == OFF ? ON : OFF);
            }
            message.setText(accepted ? "" : "Android declined the change.");
        } catch (SecurityException denied) {
            message.setText("Android requires the secure settings permission to change this switch.");
        }
        refresh();
        handler.postDelayed(this::refresh, 300);
    }
}
