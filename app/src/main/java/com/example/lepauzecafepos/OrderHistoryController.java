package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

public class OrderHistoryController {
    private final Activity activity;
    private PopupWindow historyFilterPopupWindow;

    private int currentHistoryPage = 1;
    private int totalHistoryPages = 5;
    private String selectedServiceFilter = "All";
    private String selectedDateRangeFilter = "All";
    private static final int HISTORY_PAGE_SIZE = 10;

    public OrderHistoryController(Activity activity) {
        this.activity = activity;
    }

    public void dismissPopup() {
        if (historyFilterPopupWindow != null && historyFilterPopupWindow.isShowing()) {
            historyFilterPopupWindow.dismiss();
        }
    }

    public void openHistoryWorkspace(ViewGroup layoutCatalogContainer, View checkoutSidebar) {
        if (checkoutSidebar != null) {
            checkoutSidebar.setVisibility(View.GONE);
        }

        if (layoutCatalogContainer == null) return;
        layoutCatalogContainer.removeAllViews();

        View historyView = LayoutInflater.from(activity)
                .inflate(R.layout.view_order_history, layoutCatalogContainer, false);
        layoutCatalogContainer.addView(historyView);

        if (totalHistoryPages < 1) {
            totalHistoryPages = 5;
        }

        EditText etHistorySearch = historyView.findViewById(R.id.et_history_search);
        View btnFilter = historyView.findViewById(R.id.btn_filter);
        RecyclerView recyclerHistoryLogs = historyView.findViewById(R.id.recycler_history_logs);
        TextView tvPageIndicator = historyView.findViewById(R.id.tv_page_indicator);

        if (recyclerHistoryLogs != null) {
            recyclerHistoryLogs.setLayoutManager(new LinearLayoutManager(activity));
        }

        Runnable refreshHistoryPaginationUi = () -> refreshHistoryDataAndPagination(
                historyView,
                tvPageIndicator,
                0,
                () -> {
                }
        );

        refreshHistoryPaginationUi.run();

        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> toggleHistoryFilterPopup(v, refreshHistoryPaginationUi));
        }
    }

    private void rebuildHistoryPagination(View historyView,
                                          TextView tvPageIndicator,
                                          Runnable onPageChanged) {
        if (totalHistoryPages < 1) {
            totalHistoryPages = 1;
        }
        if (currentHistoryPage < 1) {
            currentHistoryPage = 1;
        } else if (currentHistoryPage > totalHistoryPages) {
            currentHistoryPage = totalHistoryPages;
        }

        if (tvPageIndicator != null) {
            tvPageIndicator.setText("Page " + currentHistoryPage + " of " + totalHistoryPages);
        }

        Button btnPrev = historyView.findViewById(R.id.btn_page_first);
        Button btnNext = historyView.findViewById(R.id.btn_page_next);

        if (btnPrev != null) {
            boolean canPrev = currentHistoryPage > 1;
            btnPrev.setEnabled(canPrev);
            btnPrev.setAlpha(canPrev ? 1.0f : 0.4f);
            btnPrev.setOnClickListener(v -> {
                if (currentHistoryPage > 1) {
                    currentHistoryPage--;
                    rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                    if (onPageChanged != null) onPageChanged.run();
                }
            });
        }

        if (btnNext != null) {
            boolean canNext = currentHistoryPage < totalHistoryPages;
            btnNext.setEnabled(canNext);
            btnNext.setAlpha(canNext ? 1.0f : 0.4f);
            btnNext.setOnClickListener(v -> {
                if (currentHistoryPage < totalHistoryPages) {
                    currentHistoryPage++;
                    rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                    if (onPageChanged != null) onPageChanged.run();
                }
            });
        }

        ViewGroup pageNumbersContainer = historyView.findViewById(R.id.layout_page_numbers);
        if (pageNumbersContainer == null) return;
        pageNumbersContainer.removeAllViews();

        int windowSize = 3;
        int startPage = Math.max(1, currentHistoryPage - 1);
        int endPage = Math.min(totalHistoryPages, startPage + windowSize - 1);
        startPage = Math.max(1, endPage - windowSize + 1);

        if (startPage > 1) {
            pageNumbersContainer.addView(createPageButton(1, historyView, tvPageIndicator, onPageChanged));
            if (startPage > 2) {
                pageNumbersContainer.addView(createEllipsisView());
            }
        }

        for (int page = startPage; page <= endPage; page++) {
            pageNumbersContainer.addView(createPageButton(page, historyView, tvPageIndicator, onPageChanged));
        }

        if (endPage < totalHistoryPages) {
            if (endPage < totalHistoryPages - 1) {
                pageNumbersContainer.addView(createEllipsisView());
            }
            pageNumbersContainer.addView(createPageButton(totalHistoryPages, historyView, tvPageIndicator, onPageChanged));
        }
    }

    private void refreshHistoryDataAndPagination(View historyView,
                                                 TextView tvPageIndicator,
                                                 int filteredItemCount,
                                                 Runnable renderRows) {
        int safeCount = Math.max(0, filteredItemCount);
        totalHistoryPages = Math.max(1, (int) Math.ceil(safeCount / (double) HISTORY_PAGE_SIZE));

        if (currentHistoryPage > totalHistoryPages) {
            currentHistoryPage = totalHistoryPages;
        } else if (currentHistoryPage < 1) {
            currentHistoryPage = 1;
        }

        if (renderRows != null) {
            renderRows.run();
        }

        rebuildHistoryPagination(historyView, tvPageIndicator, () -> {
            if (renderRows != null) {
                renderRows.run();
            }
        });
    }

    private Button createPageButton(int pageNumber,
                                    View historyView,
                                    TextView tvPageIndicator,
                                    Runnable onPageChanged) {
        int sizePx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 36, activity.getResources().getDisplayMetrics());

        Button btn = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sizePx, sizePx);
        btn.setLayoutParams(params);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setPadding(0, 0, 0, 0);
        btn.setText(String.valueOf(pageNumber));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);

        boolean isSelected = (pageNumber == currentHistoryPage);
        if (isSelected) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1A1F17")));
            btn.setTextColor(Color.WHITE);
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            btn.setTextColor(Color.parseColor("#4B5563"));
        }

        btn.setOnClickListener(v -> {
            if (currentHistoryPage != pageNumber) {
                currentHistoryPage = pageNumber;
                rebuildHistoryPagination(historyView, tvPageIndicator, onPageChanged);
                if (onPageChanged != null) onPageChanged.run();
            }
        });

        return btn;
    }

    private TextView createEllipsisView() {
        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 24, activity.getResources().getDisplayMetrics());
        int heightPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 36, activity.getResources().getDisplayMetrics());

        TextView tv = new TextView(activity);
        tv.setLayoutParams(new LinearLayout.LayoutParams(widthPx, heightPx));
        tv.setGravity(Gravity.CENTER);
        tv.setText("...");
        tv.setTextColor(Color.parseColor("#4B5563"));
        return tv;
    }

    private void toggleHistoryFilterPopup(View anchorView, Runnable onFilterChanged) {
        if (historyFilterPopupWindow != null && historyFilterPopupWindow.isShowing()) {
            historyFilterPopupWindow.dismiss();
            return;
        }

        View popupView = LayoutInflater.from(activity)
                .inflate(R.layout.popup_history_filter, null);

        int widthPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 290, activity.getResources().getDisplayMetrics());

        historyFilterPopupWindow = new PopupWindow(
                popupView,
                widthPx,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        historyFilterPopupWindow.setElevation(16f);

        Chip chipServiceAll = popupView.findViewById(R.id.chip_service_all);
        Chip chipServiceDineIn = popupView.findViewById(R.id.chip_service_dine_in);
        Chip chipServiceTakeOut = popupView.findViewById(R.id.chip_service_take_out);

        Chip chipRangeAll = popupView.findViewById(R.id.chip_range_all);
        Chip chipRangeToday = popupView.findViewById(R.id.chip_range_today);
        Chip chipRangeWeek = popupView.findViewById(R.id.chip_range_week);

        Runnable applyCurrentSelectionsToChips = () -> {
            if (chipServiceAll != null) chipServiceAll.setChecked("All".equals(selectedServiceFilter));
            if (chipServiceDineIn != null) chipServiceDineIn.setChecked("Dine In".equals(selectedServiceFilter));
            if (chipServiceTakeOut != null) chipServiceTakeOut.setChecked("Take Out".equals(selectedServiceFilter));

            if (chipRangeAll != null) chipRangeAll.setChecked("All".equals(selectedDateRangeFilter));
            if (chipRangeToday != null) chipRangeToday.setChecked("Today".equals(selectedDateRangeFilter));
            if (chipRangeWeek != null) chipRangeWeek.setChecked("This Week".equals(selectedDateRangeFilter));
        };
        applyCurrentSelectionsToChips.run();

        View btnReset = popupView.findViewById(R.id.btn_filter_reset);
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> {
                selectedServiceFilter = "All";
                selectedDateRangeFilter = "All";
                applyCurrentSelectionsToChips.run();
            });
        }

        View btnCancel = popupView.findViewById(R.id.btn_filter_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> historyFilterPopupWindow.dismiss());
        }

        View btnApply = popupView.findViewById(R.id.btn_filter_apply);
        if (btnApply != null) {
            btnApply.setOnClickListener(v -> {
                if (chipServiceDineIn != null && chipServiceDineIn.isChecked()) {
                    selectedServiceFilter = "Dine In";
                } else if (chipServiceTakeOut != null && chipServiceTakeOut.isChecked()) {
                    selectedServiceFilter = "Take Out";
                } else {
                    selectedServiceFilter = "All";
                }

                if (chipRangeToday != null && chipRangeToday.isChecked()) {
                    selectedDateRangeFilter = "Today";
                } else if (chipRangeWeek != null && chipRangeWeek.isChecked()) {
                    selectedDateRangeFilter = "This Week";
                } else {
                    selectedDateRangeFilter = "All";
                }

                currentHistoryPage = 1;
                if (onFilterChanged != null) {
                    onFilterChanged.run();
                }

                historyFilterPopupWindow.dismiss();
                Toast.makeText(
                        activity,
                        "Filter: " + selectedServiceFilter + " · " + selectedDateRangeFilter,
                        Toast.LENGTH_SHORT
                ).show();
            });
        }

        int yOffsetPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 6, activity.getResources().getDisplayMetrics());
        historyFilterPopupWindow.showAsDropDown(anchorView, -widthPx + anchorView.getWidth(), yOffsetPx);
    }
}
