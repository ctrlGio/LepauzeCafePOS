package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.lepauzecafepos.model.CashMovement;
import com.example.lepauzecafepos.model.CashierUser;
import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;
import com.example.lepauzecafepos.model.ShiftSession;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminEmployeesController {
    private final Activity activity;
    private final ViewGroup workspaceContainer;
    private View rootView;
    private int activeTab = 0; // 0=Team, 1=Hours, 2=Shifts, 3=Employee Detail

    private String selectedShiftFilter = "Active"; // "Active", "Closed", "All"
    private ShiftSession selectedDetailShift = null;

    private int selectedHoursRange = 0; // 0=Today, 1=This week, 2=This month, 3=Pick dates
    private long customHoursStart = 0L;
    private long customHoursEnd = Long.MAX_VALUE;
    private String customHoursDateText = "";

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

    public void showEmployeeDetail(ShiftSession shift) {
        this.selectedDetailShift = shift;
        this.activeTab = 3;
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
        } else if (activeTab == 3) {
            layoutRes = R.layout.view_admin_employee_detail;
        }

        rootView = LayoutInflater.from(activity).inflate(layoutRes, workspaceContainer, false);
        workspaceContainer.addView(rootView);
        bindViewsForCurrentTab();
        refresh();
    }

    private void bindViewsForCurrentTab() {
        if (rootView == null) return;

        updateTabHighlightStyles();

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

            MaterialButton btnHoursToday = rootView.findViewById(R.id.btn_hours_range_today);
            MaterialButton btnHoursWeek = rootView.findViewById(R.id.btn_hours_range_week);
            MaterialButton btnHoursMonth = rootView.findViewById(R.id.btn_hours_range_month);
            MaterialButton btnHoursPick = rootView.findViewById(R.id.btn_hours_range_pick_dates);

            if (btnHoursToday != null) btnHoursToday.setOnClickListener(v -> {
                selectedHoursRange = 0;
                updateHoursRangeStyles();
                refreshHoursWorkspace();
            });

            if (btnHoursWeek != null) btnHoursWeek.setOnClickListener(v -> {
                selectedHoursRange = 1;
                updateHoursRangeStyles();
                refreshHoursWorkspace();
            });

            if (btnHoursMonth != null) btnHoursMonth.setOnClickListener(v -> {
                selectedHoursRange = 2;
                updateHoursRangeStyles();
                refreshHoursWorkspace();
            });

            if (btnHoursPick != null) btnHoursPick.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                new android.app.DatePickerDialog(activity, (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);
                    customHoursStart = chosen.getTimeInMillis();

                    Calendar chosenEnd = Calendar.getInstance();
                    chosenEnd.set(year, month, dayOfMonth, 23, 59, 59);
                    chosenEnd.set(Calendar.MILLISECOND, 999);
                    customHoursEnd = chosenEnd.getTimeInMillis();

                    SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
                    customHoursDateText = sdf.format(chosen.getTime());

                    selectedHoursRange = 3;
                    updateHoursRangeStyles();
                    refreshHoursWorkspace();
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            });

            updateHoursRangeStyles();
            refreshHoursWorkspace();
        } else if (activeTab == 2) {
            View tabTeam = rootView.findViewById(R.id.btn_shifts_tab_team);
            View tabHours = rootView.findViewById(R.id.btn_shifts_tab_hours);
            View tabShifts = rootView.findViewById(R.id.btn_shifts_tab_shifts);

            if (tabTeam != null) tabTeam.setOnClickListener(v -> setActiveTab(0));
            if (tabHours != null) tabHours.setOnClickListener(v -> setActiveTab(1));
            if (tabShifts != null) tabShifts.setOnClickListener(v -> setActiveTab(2));

            MaterialButton btnActive = rootView.findViewById(R.id.btn_shifts_filter_active);
            MaterialButton btnClosed = rootView.findViewById(R.id.btn_shifts_filter_closed);
            MaterialButton btnAll = rootView.findViewById(R.id.btn_shifts_filter_all);

            if (btnActive != null) btnActive.setOnClickListener(v -> { selectedShiftFilter = "Active"; refresh(); });
            if (btnClosed != null) btnClosed.setOnClickListener(v -> { selectedShiftFilter = "Closed"; refresh(); });
            if (btnAll != null) btnAll.setOnClickListener(v -> { selectedShiftFilter = "All"; refresh(); });
        } else if (activeTab == 3) {
            View btnBack = rootView.findViewById(R.id.tv_employee_detail_back);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> setActiveTab(2));
            }
        }
    }

    private void updateTabHighlightStyles() {
        if (rootView == null) return;

        View tabTeam = rootView.findViewById(activeTab == 1 ? R.id.btn_hours_tab_team : (activeTab == 2 ? R.id.btn_shifts_tab_team : R.id.btn_admin_employees_tab_team));
        View tabHours = rootView.findViewById(activeTab == 1 ? R.id.btn_hours_tab_hours : (activeTab == 2 ? R.id.btn_shifts_tab_hours : R.id.btn_admin_employees_tab_hours));
        View tabShifts = rootView.findViewById(activeTab == 1 ? R.id.btn_hours_tab_shifts : (activeTab == 2 ? R.id.btn_shifts_tab_shifts : R.id.btn_admin_employees_tab_shifts));

        View[] tabs = new View[]{tabTeam, tabHours, tabShifts};
        int activeBg = Color.parseColor("#FFFFFF");
        int inactiveBg = Color.parseColor("#ECEEED");
        int activeText = Color.parseColor("#111827");
        int inactiveText = Color.parseColor("#6B7280");

        for (int i = 0; i < tabs.length; i++) {
            View tab = tabs[i];
            if (tab == null) continue;
            boolean isActive = (i == activeTab);
            tab.setBackgroundTintList(ColorStateList.valueOf(isActive ? activeBg : inactiveBg));
            if (tab instanceof TextView) {
                TextView tv = (TextView) tab;
                tv.setTextColor(isActive ? activeText : inactiveText);
                tv.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
            }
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
        } else if (activeTab == 2) {
            refreshShiftsTab();
        } else if (activeTab == 3) {
            refreshEmployeeDetailTab();
        }
    }

    private void refreshShiftsTab() {
        if (rootView == null) return;

        MaterialButton btnActive = rootView.findViewById(R.id.btn_shifts_filter_active);
        MaterialButton btnClosed = rootView.findViewById(R.id.btn_shifts_filter_closed);
        MaterialButton btnAll = rootView.findViewById(R.id.btn_shifts_filter_all);

        styleFilterButton(btnActive, "Active".equalsIgnoreCase(selectedShiftFilter));
        styleFilterButton(btnClosed, "Closed".equalsIgnoreCase(selectedShiftFilter));
        styleFilterButton(btnAll, "All".equalsIgnoreCase(selectedShiftFilter));

        LinearLayout containerShifts = rootView.findViewById(R.id.container_admin_shifts_rows);
        if (containerShifts == null) return;
        containerShifts.removeAllViews();

        List<ShiftSession> displayShifts = new ArrayList<>();
        ShiftSession activeShift = PosStorageManager.getInstance().getActiveShift();
        List<ShiftSession> closedShifts = PosStorageManager.getInstance().getShiftLogs();

        if ("Active".equalsIgnoreCase(selectedShiftFilter)) {
            if (activeShift != null && activeShift.isActive) {
                displayShifts.add(activeShift);
            }
        } else if ("Closed".equalsIgnoreCase(selectedShiftFilter)) {
            displayShifts.addAll(closedShifts);
        } else {
            if (activeShift != null && activeShift.isActive) {
                displayShifts.add(activeShift);
            }
            displayShifts.addAll(closedShifts);
        }

        for (ShiftSession shift : displayShifts) {
            View rowView = LayoutInflater.from(activity).inflate(R.layout.item_admin_shifts_row, containerShifts, false);

            TextView tvAvatar = rowView.findViewById(R.id.tv_shifts_row_avatar);
            if (tvAvatar != null && shift.cashierName != null && !shift.cashierName.isEmpty()) {
                tvAvatar.setText(shift.cashierName.substring(0, 1).toUpperCase(Locale.US));
            }

            TextView tvName = rowView.findViewById(R.id.tv_shifts_row_name);
            if (tvName != null) tvName.setText(shift.cashierName);

            TextView tvRole = rowView.findViewById(R.id.tv_shifts_row_role);
            if (tvRole != null) tvRole.setText(shift.cashierRole);

            TextView tvStarted = rowView.findViewById(R.id.tv_shifts_row_started);
            if (tvStarted != null) tvStarted.setText(formatDateAndTime(shift.startedAtMillis));

            TextView tvDuration = rowView.findViewById(R.id.tv_shifts_row_duration);
            if (tvDuration != null) tvDuration.setText(formatDuration(shift.startedAtMillis, shift.endedAtMillis));

            TextView tvOpening = rowView.findViewById(R.id.tv_shifts_row_opening);
            if (tvOpening != null) tvOpening.setText(formatPeso(shift.openingCash));

            TextView tvSales = rowView.findViewById(R.id.tv_shifts_row_sales);
            if (tvSales != null) tvSales.setText(formatPeso(shift.currentSales));

            TextView tvStatus = rowView.findViewById(R.id.tv_shifts_row_status);
            if (tvStatus != null) {
                tvStatus.setText(shift.isActive ? "Active" : "Closed");
                tvStatus.setTextColor(Color.parseColor(shift.isActive ? "#0F7648" : "#C85A2B"));
            }

            rowView.setOnClickListener(v -> showEmployeeDetail(shift));
            containerShifts.addView(rowView);
        }
    }

    private void styleFilterButton(MaterialButton button, boolean isSelected) {
        if (button == null) return;
        int activeGreen = Color.parseColor("#0F7648");
        int transparent = Color.TRANSPARENT;
        int darkText = Color.parseColor("#FFFFFF");
        int neutralText = Color.parseColor("#374151");

        button.setBackgroundTintList(ColorStateList.valueOf(isSelected ? activeGreen : transparent));
        button.setTextColor(isSelected ? darkText : neutralText);
    }

    private void refreshEmployeeDetailTab() {
        if (rootView == null) return;
        ShiftSession shift = selectedDetailShift != null ? selectedDetailShift : PosStorageManager.getInstance().getActiveShift();
        if (shift == null) return;

        TextView tvName = rootView.findViewById(R.id.tv_employee_detail_name);
        if (tvName != null) tvName.setText(shift.cashierName);

        TextView tvStatus = rootView.findViewById(R.id.tv_employee_detail_status);
        if (tvStatus != null) {
            tvStatus.setText(shift.isActive ? "Active" : "Closed");
            tvStatus.setTextColor(Color.parseColor(shift.isActive ? "#0F7648" : "#C85A2B"));
        }

        TextView tvStarted = rootView.findViewById(R.id.tv_employee_detail_started);
        if (tvStarted != null) tvStarted.setText(formatTime(shift.startedAtMillis));

        TextView tvEnded = rootView.findViewById(R.id.tv_employee_detail_ended);
        if (tvEnded != null) tvEnded.setText(shift.endedAtMillis > 0 ? formatTime(shift.endedAtMillis) : "—");

        TextView tvDuration = rootView.findViewById(R.id.tv_employee_detail_duration);
        if (tvDuration != null) tvDuration.setText(formatDuration(shift.startedAtMillis, shift.endedAtMillis));

        TextView tvOpening = rootView.findViewById(R.id.tv_employee_detail_opening);
        if (tvOpening != null) tvOpening.setText(formatPeso(shift.openingCash));

        TextView tvCashSales = rootView.findViewById(R.id.tv_employee_detail_cash_sales);
        if (tvCashSales != null) tvCashSales.setText(formatPeso(shift.cashSales));

        TextView tvNonCashSales = rootView.findViewById(R.id.tv_employee_detail_non_cash_sales);
        if (tvNonCashSales != null) tvNonCashSales.setText(formatPeso(shift.currentSales - shift.cashSales));

        TextView tvTx = rootView.findViewById(R.id.tv_employee_detail_transactions);
        if (tvTx != null) tvTx.setText(String.valueOf(shift.transactionCount));

        // Cash drawer fields
        TextView tvCashIn = rootView.findViewById(R.id.tv_employee_detail_cash_in);
        if (tvCashIn != null) tvCashIn.setText(formatPeso(shift.cashIn));

        TextView tvCashOut = rootView.findViewById(R.id.tv_employee_detail_cash_out);
        if (tvCashOut != null) tvCashOut.setText(formatPeso(shift.cashOut));

        TextView tvExpenses = rootView.findViewById(R.id.tv_employee_detail_expenses);
        if (tvExpenses != null) tvExpenses.setText(formatPeso(shift.expenses));

        TextView tvExpected = rootView.findViewById(R.id.tv_employee_detail_expected_cash);
        if (tvExpected != null) tvExpected.setText(formatPeso(shift.getExpectedCashInDrawer()));

        // Populate Cash Movements
        LinearLayout containerMovements = rootView.findViewById(R.id.container_employee_detail_cash_movements);
        View dividerMovements = rootView.findViewById(R.id.divider_employee_detail_cash_movements);
        if (containerMovements != null) {
            containerMovements.removeAllViews();
            List<CashMovement> movements = PosStorageManager.getInstance().getCashMovements();
            if (!movements.isEmpty() && dividerMovements != null) {
                dividerMovements.setVisibility(View.VISIBLE);
            }
            for (CashMovement cm : movements) {
                if (cm == null) continue;
                View row = LayoutInflater.from(activity).inflate(R.layout.item_admin_cash_movement_row, containerMovements, false);
                TextView tvType = row.findViewById(R.id.tv_cash_movement_type);
                TextView tvMeta = row.findViewById(R.id.tv_cash_movement_meta);
                TextView tvAmount = row.findViewById(R.id.tv_cash_movement_amount);

                if (tvType != null) {
                    tvType.setText(cm.getType());
                    if ("Cash out".equalsIgnoreCase(cm.getType()) || "Expense".equalsIgnoreCase(cm.getType())) {
                        tvType.setTextColor(Color.parseColor("#C85A2B"));
                    } else {
                        tvType.setTextColor(Color.parseColor("#0F7648"));
                    }
                }
                if (tvMeta != null) {
                    tvMeta.setText(cm.getNote() + " · " + formatTime(cm.getTimestampMillis()));
                }
                if (tvAmount != null) {
                    tvAmount.setText(formatPeso(cm.getAmount()));
                }
                containerMovements.addView(row);
            }
        }

        // Interactive Heatmap Grid
        LinearLayout gridContainer = rootView.findViewById(R.id.container_employee_calendar_grid);
        TextView tvSelectedDay = rootView.findViewById(R.id.tv_employee_detail_selected_day);
        if (gridContainer != null) {
            gridContainer.removeAllViews();
            List<Order> orders = PosStorageManager.getInstance().getOrders();

            for (int col = 0; col < 12; col++) {
                LinearLayout colLayout = new LinearLayout(activity);
                colLayout.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        (int) (14 * activity.getResources().getDisplayMetrics().density),
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                lp.setMargins(0, 0, (int) (4 * activity.getResources().getDisplayMetrics().density), 0);
                colLayout.setLayoutParams(lp);

                for (int row = 0; row < 5; row++) {
                    View cell = new View(activity);
                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                            (int) (12 * activity.getResources().getDisplayMetrics().density),
                            (int) (12 * activity.getResources().getDisplayMetrics().density)
                    );
                    cellLp.setMargins(0, 0, 0, (int) (4 * activity.getResources().getDisplayMetrics().density));
                    cell.setLayoutParams(cellLp);

                    boolean hasSales = (col == 11 && row == 4) || (!orders.isEmpty() && col == 11 && row == 3);
                    cell.setBackgroundColor(Color.parseColor(hasSales ? "#0F7648" : "#E5E7EB"));

                    final int currentCol = col;
                    final int currentRow = row;
                    cell.setOnClickListener(v -> {
                        if (tvSelectedDay != null) {
                            if (hasSales) {
                                double salesSum = orders.isEmpty() ? 1525.00 : orders.get(0).getTotalAmount();
                                int txs = orders.isEmpty() ? 1 : orders.size();
                                tvSelectedDay.setText(txs + " sales made on Dec " + (currentCol + 1) + ", 2026 · " + formatPeso(salesSum));
                            } else {
                                tvSelectedDay.setText("0 sales made on Dec " + (currentCol + 1) + ", 2026");
                            }
                        }
                    });

                    colLayout.addView(cell);
                }
                gridContainer.addView(colLayout);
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

    private String formatPeso(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return "₱" + formatter.format(amount);
    }

    private String formatTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    private String formatDateAndTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());
        return sdf.format(new Date(millis));
    }

    private String formatDuration(long startMillis, long endMillis) {
        long end = endMillis > 0 ? endMillis : System.currentTimeMillis();
        long elapsedMillis = Math.max(0L, end - startMillis);
        long totalMinutes = elapsedMillis / (60 * 1000);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        return hours + "h " + minutes + "m";
    }

    private void updateHoursRangeStyles() {
        if (rootView == null) return;
        MaterialButton btnToday = rootView.findViewById(R.id.btn_hours_range_today);
        MaterialButton btnWeek = rootView.findViewById(R.id.btn_hours_range_week);
        MaterialButton btnMonth = rootView.findViewById(R.id.btn_hours_range_month);
        MaterialButton btnPick = rootView.findViewById(R.id.btn_hours_range_pick_dates);

        MaterialButton[] buttons = new MaterialButton[]{btnToday, btnWeek, btnMonth, btnPick};
        int activeGreen = Color.parseColor("#0F7648");
        int neutralText = Color.parseColor("#111827");

        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == null) continue;
            boolean isActive = (i == selectedHoursRange);
            buttons[i].setBackgroundTintList(ColorStateList.valueOf(isActive ? activeGreen : Color.TRANSPARENT));
            buttons[i].setTextColor(isActive ? Color.WHITE : neutralText);
            buttons[i].setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void refreshHoursWorkspace() {
        if (rootView == null) return;
        TextView tvHoursDateLabel = rootView.findViewById(R.id.tv_hours_selected_date_label);

        long now = System.currentTimeMillis();
        long start = 0L;
        long end = Long.MAX_VALUE;

        if (selectedHoursRange == 0) {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            start = cal.getTimeInMillis();
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            if (tvHoursDateLabel != null) tvHoursDateLabel.setText(sdf.format(new Date()));
        } else if (selectedHoursRange == 1) {
            start = now - (7L * 24L * 60L * 60L * 1000L);
            if (tvHoursDateLabel != null) tvHoursDateLabel.setText("This week");
        } else if (selectedHoursRange == 2) {
            start = now - (30L * 24L * 60L * 60L * 1000L);
            if (tvHoursDateLabel != null) tvHoursDateLabel.setText("This month");
        } else if (selectedHoursRange == 3) {
            start = customHoursStart;
            end = customHoursEnd;
            if (tvHoursDateLabel != null && !customHoursDateText.isEmpty()) {
                tvHoursDateLabel.setText(customHoursDateText);
            }
        }

        List<ShiftSession> shiftLogs = PosStorageManager.getInstance().getShiftLogs();
        ShiftSession activeShift = PosStorageManager.getInstance().getActiveShift();

        List<ShiftSession> filteredShifts = new ArrayList<>();
        if (activeShift != null && activeShift.startedAtMillis >= start && activeShift.startedAtMillis <= end) {
            filteredShifts.add(activeShift);
        }
        for (ShiftSession s : shiftLogs) {
            if (s != null && s.startedAtMillis >= start && s.startedAtMillis <= end) {
                filteredShifts.add(s);
            }
        }

        ViewGroup containerRows = rootView.findViewById(R.id.container_admin_hours_rows);
        if (containerRows != null) {
            containerRows.removeAllViews();
            if (filteredShifts.isEmpty()) {
                TextView tvEmpty = new TextView(activity);
                tvEmpty.setText("No hours recorded for selected period.");
                tvEmpty.setTextColor(Color.parseColor("#6B7280"));
                tvEmpty.setPadding(20, 20, 20, 20);
                containerRows.addView(tvEmpty);
            } else {
                for (ShiftSession shift : filteredShifts) {
                    View rowView = LayoutInflater.from(activity).inflate(R.layout.item_admin_hours_row, containerRows, false);
                    TextView tvAvatar = rowView.findViewById(R.id.tv_hours_row_avatar);
                    TextView tvName = rowView.findViewById(R.id.tv_hours_row_name);
                    TextView tvStarted = rowView.findViewById(R.id.tv_hours_row_started);
                    TextView tvEnded = rowView.findViewById(R.id.tv_hours_row_ended);
                    TextView tvHours = rowView.findViewById(R.id.tv_hours_row_hours);

                    String initial = (shift.cashierName != null && !shift.cashierName.isEmpty()) ? shift.cashierName.substring(0, 1).toUpperCase(Locale.US) : "S";
                    if (tvAvatar != null) tvAvatar.setText(initial);
                    if (tvName != null) tvName.setText(shift.cashierName != null ? shift.cashierName : "Staff");
                    if (tvStarted != null) tvStarted.setText(formatTime(shift.startedAtMillis));
                    if (tvEnded != null) tvEnded.setText(shift.isActive ? "Still working" : formatTime(shift.endedAtMillis));
                    if (tvHours != null) {
                        long durationMillis = (shift.endedAtMillis > 0 ? shift.endedAtMillis : System.currentTimeMillis()) - shift.startedAtMillis;
                        long hrs = durationMillis / (1000 * 60 * 60);
                        long mins = (durationMillis / (1000 * 60)) % 60;
                        tvHours.setText(hrs + "h " + mins + "m");
                    }

                    containerRows.addView(rowView);
                }
            }
        }
    }
}
