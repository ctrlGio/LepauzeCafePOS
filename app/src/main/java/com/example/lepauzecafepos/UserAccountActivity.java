package com.example.lepauzecafepos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class UserAccountActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "extra_user_name";
    public static final String EXTRA_USER_EMAIL = "extra_user_email";
    public static final String EXTRA_USER_PHONE = "extra_user_phone";
    public static final String EXTRA_USER_ROLE = "extra_user_role";
    public static final String EXTRA_USER_AVATAR_URI = "extra_user_avatar_uri";
    public static final String EXTRA_UPDATED_PIN = "extra_updated_pin";

    private ImageView ivUserAvatar;
    private View layoutChangePinFields;
    private TextView tvPinError;
    private Uri selectedAvatarUri;
    private boolean isChangingPin = false;

    private final EditText[] newPinBoxes = new EditText[6];
    private final EditText[] confirmPinBoxes = new EditText[6];

    private final ActivityResultLauncher<String> pickAvatarLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedAvatarUri = uri;
                    if (ivUserAvatar != null) {
                        ivUserAvatar.setImageURI(uri);
                        ivUserAvatar.clearColorFilter();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_account);

        String name = getIntent().getStringExtra(EXTRA_USER_NAME);
        String email = getIntent().getStringExtra(EXTRA_USER_EMAIL);
        String phone = getIntent().getStringExtra(EXTRA_USER_PHONE);
        String role = getIntent().getStringExtra(EXTRA_USER_ROLE);
        String avatarUriStr = getIntent().getStringExtra(EXTRA_USER_AVATAR_URI);

        TextView tvName = findViewById(R.id.tv_user_account_name);
        TextView tvEmail = findViewById(R.id.tv_user_account_email);
        TextView tvPhone = findViewById(R.id.tv_user_account_phone);
        TextView tvRole = findViewById(R.id.tv_user_account_role);
        ivUserAvatar = findViewById(R.id.iv_user_avatar);
        layoutChangePinFields = findViewById(R.id.layout_change_pin_fields);
        tvPinError = findViewById(R.id.tv_user_pin_error);

        if (tvName != null && name != null && !name.trim().isEmpty()) {
            tvName.setText(name.trim());
        }
        if (tvEmail != null && email != null && !email.trim().isEmpty()) {
            tvEmail.setText(email.trim());
        }
        if (tvPhone != null && phone != null && !phone.trim().isEmpty()) {
            tvPhone.setText(phone.trim());
        }
        if (tvRole != null) {
            tvRole.setText(role != null && !role.trim().isEmpty() ? role.trim() : "Cashier");
        }
        if (ivUserAvatar != null && avatarUriStr != null && !avatarUriStr.isEmpty()) {
            selectedAvatarUri = Uri.parse(avatarUriStr);
            ivUserAvatar.setImageURI(selectedAvatarUri);
            ivUserAvatar.clearColorFilter();
        }

        bindPinBoxes(newPinBoxes, new int[]{
                R.id.et_new_pin_1, R.id.et_new_pin_2, R.id.et_new_pin_3,
                R.id.et_new_pin_4, R.id.et_new_pin_5, R.id.et_new_pin_6
        });
        bindPinBoxes(confirmPinBoxes, new int[]{
                R.id.et_confirm_pin_1, R.id.et_confirm_pin_2, R.id.et_confirm_pin_3,
                R.id.et_confirm_pin_4, R.id.et_confirm_pin_5, R.id.et_confirm_pin_6
        });

        View btnChangePin = findViewById(R.id.btn_change_pin);
        if (btnChangePin != null) {
            btnChangePin.setOnClickListener(v -> togglePinChangeSection());
        }

        View cardAvatar = findViewById(R.id.card_user_avatar);
        if (cardAvatar != null) {
            cardAvatar.setOnClickListener(v -> pickAvatarLauncher.launch("image/*"));
        }

        ImageButton btnClose = findViewById(R.id.btn_close_user_account);
        View btnCancel = findViewById(R.id.btn_cancel_user_account);
        View btnSave = findViewById(R.id.btn_save_user_account);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                setResult(RESULT_CANCELED);
                finish();
            });
        }
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                setResult(RESULT_CANCELED);
                finish();
            });
        }
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> handleSave());
        }
    }

    private void togglePinChangeSection() {
        isChangingPin = !isChangingPin;
        if (layoutChangePinFields != null) {
            layoutChangePinFields.setVisibility(isChangingPin ? View.VISIBLE : View.GONE);
        }
        if (!isChangingPin) {
            clearPinBoxes(newPinBoxes);
            clearPinBoxes(confirmPinBoxes);
            if (tvPinError != null) {
                tvPinError.setVisibility(View.GONE);
            }
        } else if (newPinBoxes[0] != null) {
            newPinBoxes[0].requestFocus();
        }
    }

    private void clearPinBoxes(EditText[] boxes) {
        for (EditText box : boxes) {
            if (box != null) {
                box.setText("");
            }
        }
    }

    private void bindPinBoxes(EditText[] boxes, int[] ids) {
        for (int i = 0; i < boxes.length; i++) {
            boxes[i] = findViewById(ids[i]);
            final int index = i;
            if (boxes[i] != null) {
                boxes[i].addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        if (tvPinError != null && tvPinError.getVisibility() == View.VISIBLE) {
                            tvPinError.setVisibility(View.GONE);
                        }
                        if (s.length() == 1 && index < boxes.length - 1 && boxes[index + 1] != null) {
                            boxes[index + 1].requestFocus();
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) { }
                });

                boxes[i].setOnKeyListener((v, keyCode, event) -> {
                    if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                        if (boxes[index].getText().length() == 0 && index > 0 && boxes[index - 1] != null) {
                            boxes[index - 1].requestFocus();
                            boxes[index - 1].setText("");
                            return true;
                        }
                    }
                    return false;
                });
            }
        }
    }

    private String readPin(EditText[] boxes) {
        StringBuilder sb = new StringBuilder(6);
        for (EditText box : boxes) {
            if (box == null) return "";
            sb.append(box.getText().toString().trim());
        }
        return sb.toString();
    }

    private void handleSave() {
        Intent result = new Intent();

        if (isChangingPin) {
            String newPin = readPin(newPinBoxes);
            String confirmPin = readPin(confirmPinBoxes);

            if (newPin.length() != 6 || confirmPin.length() != 6 || !newPin.equals(confirmPin)) {
                if (tvPinError != null) {
                    tvPinError.setText("PINs must be 6 digits and match");
                    tvPinError.setVisibility(View.VISIBLE);
                }
                Toast.makeText(this, "Enter and confirm a matching 6-digit PIN.", Toast.LENGTH_SHORT).show();
                return;
            }
            result.putExtra(EXTRA_UPDATED_PIN, newPin);
        }

        if (selectedAvatarUri != null) {
            result.putExtra(EXTRA_USER_AVATAR_URI, selectedAvatarUri.toString());
        }

        setResult(RESULT_OK, result);
        finish();
    }
}
