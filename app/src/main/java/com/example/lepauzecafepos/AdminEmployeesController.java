package com.example.lepauzecafepos;

import android.app.Activity;
import android.view.View;
import android.widget.Toast;

public class AdminEmployeesController {
    private final Activity activity;
    private View rootView;

    public AdminEmployeesController(Activity activity, View container) {
        this.activity = activity;
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        refresh();
    }

    public void refresh() {
        if (rootView == null) return;
        View btnInvite = rootView.findViewById(R.id.btn_admin_employees_invite);
        if (btnInvite != null) {
            btnInvite.setOnClickListener(v -> Toast.makeText(activity, "Invite employee dialog", Toast.LENGTH_SHORT).show());
        }
    }
}
