package com.example.lepauzecafepos;

import android.app.Activity;
import android.view.View;

public class AdminEmployeesController {
    private View rootView;

    public AdminEmployeesController(Activity activity, View container) {
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        refresh();
    }

    public void refresh() {
        if (rootView == null) return;
        // TODO: Load and display employees team, shifts, and hours records
    }
}
