package com.example.lepauzecafepos;

import android.app.Activity;
import android.view.View;

public class AdminMenuController {
    private View rootView;

    public AdminMenuController(Activity activity, View container) {
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        refresh();
    }

    public void refresh() {
        if (rootView == null) return;
        // TODO: Load and display menu items list and customizations for Admin
    }
}
