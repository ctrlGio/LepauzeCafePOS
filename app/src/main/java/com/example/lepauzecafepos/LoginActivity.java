package com.example.lepauzecafepos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lepauzecafepos.model.CashierUser;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_CASHIER_ID = "extra_cashier_id";
    public static final String EXTRA_CASHIER_NAME = "extra_cashier_name";
    public static final String EXTRA_CASHIER_ROLE = "extra_cashier_role";

    private static final int MAX_PIN_LENGTH = 6;
    private static final int MIN_PIN_LENGTH = 4;

    private AutoCompleteTextView autoCompleteCashier;
    private StringBuilder pinBuilder;
    private TextView[] pinBoxes;

    private List<CashierUser> userList;
    private CashierUser selectedUser = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        autoCompleteCashier = findViewById(R.id.auto_complete_cashier);
        pinBuilder = new StringBuilder();

        pinBoxes = new TextView[]{
                findViewById(R.id.tv_pin_box_1),
                findViewById(R.id.tv_pin_box_2),
                findViewById(R.id.tv_pin_box_3),
                findViewById(R.id.tv_pin_box_4),
                findViewById(R.id.tv_pin_box_5),
                findViewById(R.id.tv_pin_box_6)
        };

        loadUsersFromStorage();
        updatePinDisplay();

        Button btnClear = findViewById(R.id.btn_clear);
        if (btnClear != null) {
            btnClear.setOnClickListener(v -> {
                clearPinInput();
                Toast.makeText(LoginActivity.this, "PIN cleared", Toast.LENGTH_SHORT).show();
            });
        }

        Button btnDelete = findViewById(R.id.btn_delete);
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                if (pinBuilder.length() > 0) {
                    pinBuilder.deleteCharAt(pinBuilder.length() - 1);
                    updatePinDisplay();
                }
            });
        }

        TextView tvForgotPin = findViewById(R.id.tv_forgot_pin);
        if (tvForgotPin != null) {
            tvForgotPin.setOnClickListener(v ->
                    Toast.makeText(LoginActivity.this, "Please contact Admin to reset PIN.", Toast.LENGTH_LONG).show()
            );
        }

        MaterialButton btnStartShift = findViewById(R.id.btn_start_shift);
        if (btnStartShift != null) {
            btnStartShift.setOnClickListener(v -> attemptLogin());
        }
    }

    public void onPinDigitClick(View view) {
        if (view instanceof Button) {
            String digit = ((Button) view).getText().toString().trim();
            if (!digit.isEmpty() && pinBuilder.length() < MAX_PIN_LENGTH) {
                pinBuilder.append(digit);
                updatePinDisplay();
            }
        }
    }

    private void clearPinInput() {
        pinBuilder.setLength(0);
        updatePinDisplay();
    }

    private void updatePinDisplay() {
        int enteredLength = pinBuilder.length();
        for (int i = 0; i < pinBoxes.length; i++) {
            if (pinBoxes[i] != null) {
                pinBoxes[i].setText(i < enteredLength ? "•" : "");
            }
        }
    }

    private void loadUsersFromStorage() {
        userList = PosStorageManager.getInstance().getUsers();
        if (userList == null || userList.isEmpty()) {
            userList = new ArrayList<>();
            userList.add(new CashierUser("1", "Gio", "Admin", "123456"));
            userList.add(new CashierUser("2", "Harvey", "Barista", "654321"));
        }

        List<String> userDisplayNames = new ArrayList<>();
        for (CashierUser user : userList) {
            if (user != null) {
                userDisplayNames.add(user.getName() + " (" + user.getRole() + ")");
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                userDisplayNames
        );

        if (autoCompleteCashier != null) {
            autoCompleteCashier.setAdapter(adapter);
            autoCompleteCashier.setOnClickListener(v -> autoCompleteCashier.showDropDown());
            autoCompleteCashier.setOnItemClickListener((parent, view, position, id) -> {
                if (position >= 0 && position < userList.size()) {
                    selectedUser = userList.get(position);
                    clearPinInput();
                }
            });
        }
    }

    private void attemptLogin() {
        if (selectedUser == null) {
            Toast.makeText(this, "Please select a user profile first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String enteredPin = pinBuilder.toString();
        if (enteredPin.length() < MIN_PIN_LENGTH) {
            Toast.makeText(this, "Please enter your complete PIN.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Objects.equals(selectedUser.getPin(), enteredPin)) {
            Toast.makeText(this, "Welcome, " + selectedUser.getName() + "!", Toast.LENGTH_SHORT).show();

            String role = selectedUser.getRole() != null ? selectedUser.getRole().trim() : "";
            boolean isAdmin = "Admin".equalsIgnoreCase(role) || "Owner".equalsIgnoreCase(role);
            Class<?> targetActivity = isAdmin ? AdminActivity.class : MainActivity.class;

            Intent intent = new Intent(LoginActivity.this, targetActivity);
            intent.putExtra(EXTRA_CASHIER_ID, selectedUser.getId());
            intent.putExtra(EXTRA_CASHIER_NAME, selectedUser.getName());
            intent.putExtra(EXTRA_CASHIER_ROLE, selectedUser.getRole());
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Incorrect PIN. Try again.", Toast.LENGTH_SHORT).show();
            clearPinInput();
        }
    }
}