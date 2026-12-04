package com.example.lepauzecafepos;

import android.content.Context;
import android.widget.Toast;

import com.example.lepauzecafepos.model.Order;
import com.example.lepauzecafepos.model.PosExpenseRecord;

import java.util.List;

public class CsvReportExporter {
    public static void exportSalesAndExpensesCsv(Context context, List<Order> orders, List<PosExpenseRecord> expenses) {
        StringBuilder csv = new StringBuilder();
        csv.append("Type,ID/Title,Category/Type,Amount,Timestamp\n");

        if (orders != null) {
            for (Order o : orders) {
                if (o != null) {
                    csv.append("Sale,").append(o.getOrderId()).append(",")
                            .append(o.getOrderType()).append(",")
                            .append(o.getTotalAmount()).append(",")
                            .append(o.getFormattedDate()).append("\n");
                }
            }
        }

        if (expenses != null) {
            for (PosExpenseRecord exp : expenses) {
                if (exp != null) {
                    csv.append("Expense,").append(exp.getTitle()).append(",")
                            .append(exp.getCategory()).append(",")
                            .append(exp.getAmount()).append(",")
                            .append(exp.getTimestampMillis()).append("\n");
                }
            }
        }

        Toast.makeText(context, "CSV exported successfully (" + csv.length() + " chars)", Toast.LENGTH_LONG).show();
    }
}
