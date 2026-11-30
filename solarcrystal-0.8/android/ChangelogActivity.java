package com.terra.android;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class ChangelogActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(10, 15, 27);
    private static final int PANEL = Color.rgb(22, 31, 48);
    private static final int MUTED = Color.rgb(166, 182, 204);
    private LinearLayout entries;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(12));
        root.setBackgroundColor(BACKGROUND);

        TextView eyebrow = text("UNIVERSE LAUNCHER  /  SOLARCRYSTAL", 11, MUTED, true);
        root.addView(eyebrow);

        TextView title = text("Changelogs", 30, Color.WHITE, true);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(8);
        root.addView(title, titleParams);

        TextView subtitle = text("Updates, improvements and fixes.", 14, MUTED, false);
        LinearLayout.LayoutParams subtitleParams = params(-1, -2);
        subtitleParams.topMargin = dp(4);
        root.addView(subtitle, subtitleParams);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, dp(16), 0, dp(14));
        TextView activeTab = text("  OVERVIEW  ", 12, Color.WHITE, true);
        activeTab.setBackground(background(Color.rgb(39, 57, 84), dp(18)));
        TextView currentTab = text("  CHANGELOGS  ", 12, Color.rgb(126, 177, 255), true);
        currentTab.setBackground(background(Color.rgb(29, 54, 91), dp(18)));
        tabs.addView(activeTab);
        LinearLayout.LayoutParams tabParams = params(-2, dp(34));
        tabParams.leftMargin = dp(8);
        tabs.addView(currentTab, tabParams);
        root.addView(tabs);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        entries = new LinearLayout(this);
        entries.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(entries);
        addEntry("0.9.14", "Launcher interface refresh",
            "Added a dedicated changelogs screen, a new launcher dashboard panel and clearer update navigation.",
            "INTERFACE", "NEW");
        addEntry("0.9.13", "Hardware keyboard input",
            "Added a keyboard input bridge for movement, jump and common navigation keys.",
            "INPUT", "UPDATE");
        addEntry("0.9.12", "Touch block interaction",
            "Added touch actions for breaking and placing blocks, plus independent movement and camera joysticks.",
            "CONTROLS", "UPDATE");
        addEntry("0.9.11", "First-person voxel exploration",
            "Added a first-person voxel preview controller with movement and camera rotation.",
            "PREVIEW", "UPDATE");
        addEntry("0.9.10", "Voxel mesh renderer",
            "Added OpenGL ES voxel mesh rendering for the interactive preview.",
            "GRAPHICS", "UPDATE");
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        TextView footer = text("SOLARCRYSTAL  •  CHANGELOG ARCHIVE", 10, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = params(-1, dp(34));
        footerParams.topMargin = dp(8);
        root.addView(footer, footerParams);
        setContentView(root);
    }

    private void addEntry(String version, String heading, String description, String category, String badge) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(background(PANEL, dp(16)));
        LinearLayout.LayoutParams cardParams = params(-1, -2);
        cardParams.bottomMargin = dp(12);
        entries.addView(card, cardParams);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView versionView = text("VERSION " + version, 11, Color.rgb(130, 178, 255), true);
        top.addView(versionView, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView badgeView = text(badge, 10, Color.rgb(190, 213, 245), true);
        badgeView.setPadding(dp(9), dp(5), dp(9), dp(5));
        badgeView.setBackground(background(Color.rgb(37, 55, 80), dp(12)));
        top.addView(badgeView);
        card.addView(top);

        TextView headingView = text(heading, 18, Color.WHITE, true);
        LinearLayout.LayoutParams headingParams = params(-1, -2);
        headingParams.topMargin = dp(10);
        card.addView(headingView, headingParams);

        TextView descriptionView = text(description, 13, MUTED, false);
        descriptionView.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams descriptionParams = params(-1, -2);
        descriptionParams.topMargin = dp(7);
        card.addView(descriptionView, descriptionParams);

        TextView categoryView = text(category, 10, Color.rgb(126, 177, 255), true);
        LinearLayout.LayoutParams categoryParams = params(-1, -2);
        categoryParams.topMargin = dp(12);
        card.addView(categoryView, categoryParams);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
