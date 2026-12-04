package com.example.lepauzecafepos;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class AdminEmployeesController {
    private final Activity activity;
    private View rootView;
    private int activeTab = 0; // 0=Team, 1=Hours, 2=Shifts

    public AdminEmployeesController(Activity activity, View container) {
        this.activity = activity;
    }

    public void setActiveTab(int tabIndex) {
        this.activeTab = tabIndex;
        if (rootView != null) {
            updateTabHighlightStyles();
            loadActiveTabContent();
        }
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        bindViews();
        refresh();
    }

    private void bindViews() {
        if (rootView == null) return;
        View btnInvite = rootView.findViewById(R.id.btn_admin_employees_invite);
        if (btnInvite != null) {
            btnInvite.setOnClickListener(v -> Toast.makeText(activity, "Invite employee dialog", Toast.LENGTH_SHORT).show());
        }

        View tabTeam = rootView.findViewById(R.id.btn_admin_employees_tab_team);
        View tabHours = rootView.findViewById(R.id.btn_admin_employees_tab_hours);
        View tabShifts = rootView.findViewById(R.id.btn_admin_employees_tab_shifts);

        if (tabTeam != null) tabTeam.setOnClickListener(v -> setActiveTab(0));
        if (tabHours != null) tabHours.setOnClickListener(v -> setActiveTab(1));
        if (tabShifts != null) tabShifts.setOnClickListener(v -> setActiveTab(2));

        updateTabHighlightStyles();
        loadActiveTabContent();
    }

    private void updateTabHighlightStyles() {
        if (rootView == null) return;
        TextView btnTeam = rootView.findViewById(R.id.btn_admin_employees_tab_team);
        TextView btnHours = rootView.findViewById(R.id.btn_admin_employees_tab_hours);
        TextView btnShifts = rootView.findViewById(R.id.btn_admin_employees_tab_shifts);

        TextView[] tabs = new TextView[]{btnTeam, btnHours, btnShifts};
        int activeGreen = Color.parseColor("#0F7648");
        int inactiveGray = Color.parseColor("#374151");

        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i] == null) continue;
            boolean isActive = (i == activeTab);
            tabs[i].setTextColor(isActive ? activeGreen : inactiveGray);
            tabs[i].setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void loadActiveTabContent() {
        // Tab content dynamically loaded for Team, Hours, or Shifts
    }

    public void refresh() {
        if (rootView == null) return;
    }
}
