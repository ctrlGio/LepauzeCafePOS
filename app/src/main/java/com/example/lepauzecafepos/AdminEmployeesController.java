package com.example.lepauzecafepos;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.lepauzecafepos.model.CashierUser;
import com.example.lepauzecafepos.model.ShiftSession;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminEmployeesController {
    private final Activity activity;
    private final ViewGroup workspaceContainer;
    private View rootView;
    private int activeTab = 0; // 0=Team, 1=Hours, 2=Shifts

    public AdminEmployeesController(Activity activity, ViewGroup workspaceContainer) {
        this.activity = activity;
        this.workspaceContainer = workspaceContainer;
    }

    public void setActiveTab(int tabIndex) {
        this.activeTab = tabIndex;
        if (workspaceContainer != null) {
            loadTabWorkspace();
        }
    }

    public void bindAndRefresh(View rootView) {
        this.rootView = rootView;
        bindViewsForCurrentTab();
        refresh();
    }

    private void loadTabWorkspace() {
        if (workspaceContainer == null) return;
        workspaceContainer.removeAllViews();

        int layoutRes = R.layout.view_admin_employees_team;
        if (activeTab == 1) {
            layoutRes = R.layout.view_admin_employees_hours;
        } else if (activeTab == 2) {
            layoutRes = R.layout.view_admin_employees_shift;
        }

        rootView = LayoutInflater.from(activity).inflate(layoutRes, workspaceContainer, false);
        workspaceContainer.addView(rootView);
        bindViewsForCurrentTab();
        refresh();
    }

    private void bindViewsForCurrentTab() {
        if (rootView == null) return;

        if (activeTab == 0) {
            View tabTeam = rootView.findViewById(R.id.btn_admin_employees_tab_team);
            View tabHours = rootView.findViewById(R.id.btn_admin_employees_tab_hours);
            View tabShifts = rootView.findViewById(R.id.btn_admin_employees_tab_shifts);

            if (tabTeam != null) tabTeam.setOnClickListener(v -> setActiveTab(0));
            if (tabHours != null) tabHours.setOnClickListener(v -> setActiveTab(1));
            if (tabShifts != null) tabShifts.setOnClickListener(v -> setActiveTab(2));

            View btnInvite = rootView.findViewById(R.id.btn_admin_employees_invite);
            if (btnInvite != null) {
                btnInvite.setOnClickListener(v -> showAddEmployeeDialog());
            }
        } else if (activeTab == 1) {
            View tabTeam = rootView.findViewById(R.id.btn_hours_tab_team);
            View tabHours = rootView.findViewById(R.id.btn_hours_tab_hours);
            View tabShifts = rootView.findViewById(R.id.btn_hours_tab_shifts);

            if (tabTeam != null) tabTeam.setOnClickListener(v -> setActiveTab(0));
            if (tabHours != null) tabHours.setOnClickListener(v -> setActiveTab(1));
            if (tabShifts != null) tabShifts.setOnClickListener(v -> setActiveTab(2));

            View btnCsv = rootView.findViewById(R.id.btn_admin_hours_download_csv);
            if (btnCsv != null) {
                btnCsv.setOnClickListener(v -> Toast.makeText(activity, "Hours CSV downloaded", Toast.LENGTH_SHORT).show());
            }
        } else if (activeTab == 2) {
            View tabTeam = rootView.findViewById(R.id.btn_shifts_tab_team);
            View tabHours = rootView.findViewById(R.id.btn_shifts_tab_hours);
            View tabShifts = rootView.findViewById(R.id.btn_shifts_tab_shifts);

            if (tabTeam != null) tabTeam.setOnClickListener(v -> setActiveTab(0));
            if (tabHours != null) tabHours.setOnClickListener(v -> setActiveTab(1));
            if (tabShifts != null) tabShifts.setOnClickListener(v -> setActiveTab(2));
        }
    }

    public void refresh() {
        if (rootView == null) return;

        if (activeTab == 0) {
            List<CashierUser> users = PosStorageManager.getInstance().getUsers();
            boolean hasActive = PosStorageManager.getInstance().hasActiveShift();

            TextView tvWorkingVal = rootView.findViewById(R.id.tv_admin_employees_working_value);
            if (tvWorkingVal != null) tvWorkingVal.setText(hasActive ? "1" : "0");

            TextView tvTeamVal = rootView.findViewById(R.id.tv_admin_employees_team_value);
            if (tvTeamVal != null) tvTeamVal.setText(String.valueOf(users.size()));

            TextView tvSecCount = rootView.findViewById(R.id.tv_admin_employees_section_count);
            if (tvSecCount != null) tvSecCount.setText(users.size() + " people");

            ShiftSession activeShift = PosStorageManager.getInstance().getActiveShift();
            TextView tvOwnerStatus = rootView.findViewById(R.id.tv_admin_employees_owner_status);
            View ivOwnerDot = rootView.findViewById(R.id.iv_admin_employees_owner_status_dot);

            if (activeShift != null && activeShift.isActive) {
                if (tvOwnerStatus != null) {
                    tvOwnerStatus.setText("Working since " + formatTime(activeShift.startedAtMillis));
                    tvOwnerStatus.setTextColor(Color.parseColor("#0F7648"));
                }
                if (ivOwnerDot != null) ivOwnerDot.setVisibility(View.VISIBLE);
            } else {
                if (tvOwnerStatus != null) {
                    tvOwnerStatus.setText("Off duty");
                    tvOwnerStatus.setTextColor(Color.parseColor("#6B7280"));
                }
                if (ivOwnerDot != null) ivOwnerDot.setVisibility(View.GONE);
            }
        }
    }

    private void showAddEmployeeDialog() {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_admin_employee_add, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnClose = dialogView.findViewById(R.id.btn_close_add_employee);
        View btnCancel = dialogView.findViewById(R.id.btn_cancel_add_employee);
        View btnSave = dialogView.findViewById(R.id.btn_save_employee);

        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());
        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());

        EditText etName = dialogView.findViewById(R.id.et_employee_name);
        AutoCompleteTextView actvRole = dialogView.findViewById(R.id.actv_employee_role);

        EditText etPin1 = dialogView.findViewById(R.id.et_emp_pin_1);
        EditText etPin2 = dialogView.findViewById(R.id.et_emp_pin_2);
        EditText etPin3 = dialogView.findViewById(R.id.et_emp_pin_3);
        EditText etPin4 = dialogView.findViewById(R.id.et_emp_pin_4);
        EditText etPin5 = dialogView.findViewById(R.id.et_emp_pin_5);
        EditText etPin6 = dialogView.findViewById(R.id.et_emp_pin_6);

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : "";
                String role = actvRole != null ? actvRole.getText().toString().trim() : "Cashier";

                StringBuilder pinSb = new StringBuilder();
                if (etPin1 != null) pinSb.append(etPin1.getText().toString());
                if (etPin2 != null) pinSb.append(etPin2.getText().toString());
                if (etPin3 != null) pinSb.append(etPin3.getText().toString());
                if (etPin4 != null) pinSb.append(etPin4.getText().toString());
                if (etPin5 != null) pinSb.append(etPin5.getText().toString());
                if (etPin6 != null) pinSb.append(etPin6.getText().toString());

                String pin = pinSb.toString().trim();

                if (name.isEmpty()) {
                    if (etName != null) etName.setError("Name required");
                    return;
                }

                if (pin.length() != 6) {
                    Toast.makeText(activity, "POS PIN must be 6 digits", Toast.LENGTH_SHORT).show();
                    return;
                }

                CashierUser newUser = new CashierUser(
                        String.valueOf(System.currentTimeMillis()),
                        name,
                        role,
                        pin
                );
                PosStorageManager.getInstance().getUsers().add(newUser);
                refresh();

                dialog.dismiss();
                Toast.makeText(activity, "Employee '" + name + "' added successfully!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private String formatTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(new Date(millis));
    }
}
