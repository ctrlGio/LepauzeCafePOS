package com.example.lepauzecafepos;

import android.app.Activity;
import android.view.View;
import android.widget.Toast;

public class AdminMenuController {
    private final Activity activity;
    private View rootView;

    public AdminMenuController(Activity activity, View container) {
        this.activity = activity;
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        refresh();
    }

    public void refresh() {
        if (rootView == null) return;
        View btnAdd = rootView.findViewById(R.id.btn_add_menu_item);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> Toast.makeText(activity, "Add menu item dialog", Toast.LENGTH_SHORT).show());
        }
    }
}
