package com.example.lepauzecafepos;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lepauzecafepos.model.CustomizationGroup;
import com.example.lepauzecafepos.model.CustomizationOption;
import com.example.lepauzecafepos.model.Product;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminMenuController {
    private final Activity activity;
    private View menuView;
    private View customizationsView;

    private String selectedCategoryFilter = "All";
    private final List<String> selectedCustomizationNames = new ArrayList<>();

    public AdminMenuController(Activity activity, View container) {
        this.activity = activity;
    }

    public void bindAndRefresh(View rootView) {
        this.menuView = rootView;

        TabLayout tabMenuMode = rootView.findViewById(R.id.tab_menu_mode);
        if (tabMenuMode != null) {
            TabLayout.Tab tab0 = tabMenuMode.getTabAt(0);
            if (tab0 != null && !tab0.isSelected()) {
                tab0.select();
            }
            tabMenuMode.clearOnTabSelectedListeners();
            tabMenuMode.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getPosition() == 1 && activity instanceof AdminActivity) {
                        ((AdminActivity) activity).showCustomizationsWorkspace();
                    }
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        View btnAdd = rootView.findViewById(R.id.btn_add_menu_item);
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> showNewMenuItemDialog());
        }

        refresh();
    }

    public void bindAndRefreshCustomizations(View rootView) {
        this.customizationsView = rootView;

        TabLayout tabCustomizationsMode = rootView.findViewById(R.id.tab_customizations_mode);
        if (tabCustomizationsMode != null) {
            TabLayout.Tab tab1 = tabCustomizationsMode.getTabAt(1);
            if (tab1 != null && !tab1.isSelected()) {
                tab1.select();
            }
            tabCustomizationsMode.clearOnTabSelectedListeners();
            tabCustomizationsMode.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getPosition() == 0 && activity instanceof AdminActivity) {
                        ((AdminActivity) activity).showMenuWorkspace();
                    }
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }

        View btnNewCust = rootView.findViewById(R.id.btn_new_customization);
        if (btnNewCust != null) {
            btnNewCust.setOnClickListener(v -> showNewCustomizationDialog());
        }

        refreshCustomizations();
    }

    public void refresh() {
        if (menuView == null) return;

        ChipGroup chipGroupMenuCategories = menuView.findViewById(R.id.chip_group_menu_categories);
        populateMenuFilterChips(chipGroupMenuCategories);

        List<Product> allProducts = PosStorageManager.getInstance().getProducts();
        List<Product> filteredProducts = new ArrayList<>();
        for (Product p : allProducts) {
            if ("All".equalsIgnoreCase(selectedCategoryFilter) || (p.getCategory() != null && p.getCategory().equalsIgnoreCase(selectedCategoryFilter))) {
                filteredProducts.add(p);
            }
        }

        TextView tvCount = menuView.findViewById(R.id.tv_menu_count);
        if (tvCount != null) {
            tvCount.setText(filteredProducts.size() + " items");
        }

        RecyclerView recyclerView = menuView.findViewById(R.id.recycler_menu_items);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(activity));
            recyclerView.setAdapter(new RecyclerView.Adapter<>() {
                @NonNull
                @Override
                public RecyclerView.ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
                    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_menu_row, parent, false);
                    return new RecyclerView.ViewHolder(view) {};
                }

                @Override
                public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                    Product p = filteredProducts.get(position);
                    View v = holder.itemView;
                    TextView tvName = v.findViewById(R.id.tv_menu_item_name);
                    TextView tvMeta = v.findViewById(R.id.tv_menu_item_meta);
                    TextView tvPrice = v.findViewById(R.id.tv_menu_item_price);
                    TextView tvStatus = v.findViewById(R.id.tv_menu_item_status);

                    if (tvName != null) tvName.setText(p.getName());
                    if (tvMeta != null) tvMeta.setText(p.getCategory() != null ? p.getCategory() : "General");
                    if (tvPrice != null) tvPrice.setText(String.format(Locale.US, "₱%.2f", p.getPrice()));
                    if (tvStatus != null) tvStatus.setText(p.isAvailable() ? "Available" : "Unavailable");

                    v.setOnClickListener(v1 -> {
                        new AlertDialog.Builder(activity)
                                .setTitle(p.getName())
                                .setItems(new CharSequence[]{"Edit Item", "Delete Item"}, (dialog, which) -> {
                                    if (which == 0) {
                                        showEditMenuItemDialog(p);
                                    } else if (which == 1) {
                                        confirmDeleteMenuItem(p);
                                    }
                                })
                                .show();
                    });
                }

                @Override
                public int getItemCount() {
                    return filteredProducts.size();
                }
            });
        }
    }

    public void refreshCustomizations() {
        if (customizationsView == null) return;

        List<CustomizationGroup> custs = PosStorageManager.getInstance().getCustomizations();
        TextView tvSummary = customizationsView.findViewById(R.id.tv_customizations_summary);
        if (tvSummary != null) {
            tvSummary.setText(custs.size() + " customizations");
        }
    }

    private void styleCategoryChip(Chip chip, boolean isSelected) {
        if (chip == null) return;
        chip.setCheckable(true);
        chip.setChecked(isSelected);
        int greenBg = Color.parseColor("#0F7648");
        int unselectedBg = Color.parseColor("#E5E7EB");
        chip.setChipBackgroundColor(ColorStateList.valueOf(isSelected ? greenBg : unselectedBg));
        chip.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#374151"));
    }

    private void populateMenuFilterChips(ChipGroup chipGroup) {
        if (chipGroup == null) return;

        chipGroup.setOnCheckedChangeListener(null);

        for (int i = chipGroup.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroup.getChildAt(i);
            if (child.getId() != R.id.chip_category_all) {
                chipGroup.removeViewAt(i);
            }
        }

        Chip chipAll = chipGroup.findViewById(R.id.chip_category_all);
        boolean isAll = "All".equalsIgnoreCase(selectedCategoryFilter);
        if (chipAll != null) {
            styleCategoryChip(chipAll, isAll);
            chipAll.setOnClickListener(v -> {
                selectedCategoryFilter = "All";
                refresh();
            });
        }

        List<String> categories = PosStorageManager.getInstance().getCategories();
        for (String cat : categories) {
            Chip chip = new Chip(activity);
            chip.setId(View.generateViewId());
            chip.setText(cat);
            boolean isChecked = cat.equalsIgnoreCase(selectedCategoryFilter);
            styleCategoryChip(chip, isChecked);

            chip.setOnClickListener(v -> {
                selectedCategoryFilter = cat;
                refresh();
            });

            chipGroup.addView(chip);
        }
    }

    private void showNewCustomizationDialog() {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_admin_customization_edit, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnClose = dialogView.findViewById(R.id.btn_close_customization_dialog);
        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());

        EditText etName = dialogView.findViewById(R.id.et_customization_name);
        LinearLayout optionsContainer = dialogView.findViewById(R.id.layout_customization_options_container);
        View btnAddOption = dialogView.findViewById(R.id.btn_add_customization_option);
        View btnDelete = dialogView.findViewById(R.id.btn_delete_customization);
        View btnSave = dialogView.findViewById(R.id.btn_save_customization);

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> dialog.dismiss());
        }

        Runnable addOptionRow = () -> {
            if (optionsContainer == null) return;
            View rowView = LayoutInflater.from(activity).inflate(R.layout.item_admin_customization_option_row, optionsContainer, false);
            ImageButton btnRemove = rowView.findViewById(R.id.btn_remove_option);
            if (btnRemove != null) {
                btnRemove.setOnClickListener(v -> optionsContainer.removeView(rowView));
            }
            optionsContainer.addView(rowView);
        };

        addOptionRow.run();

        if (btnAddOption != null) {
            btnAddOption.setOnClickListener(v -> addOptionRow.run());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : "";
                if (name.isEmpty()) {
                    if (etName != null) etName.setError("Customization name is required");
                    return;
                }

                List<CustomizationOption> optionsList = new ArrayList<>();
                if (optionsContainer != null) {
                    for (int i = 0; i < optionsContainer.getChildCount(); i++) {
                        View row = optionsContainer.getChildAt(i);
                        EditText etOptName = row.findViewById(R.id.et_option_name);
                        EditText etExtraPrice = row.findViewById(R.id.et_option_extra_price);

                        String optName = etOptName != null ? etOptName.getText().toString().trim() : "";
                        String priceRaw = etExtraPrice != null ? etExtraPrice.getText().toString().trim() : "";

                        if (!optName.isEmpty()) {
                            double extraPrice = 0.0;
                            if (!priceRaw.isEmpty()) {
                                try {
                                    extraPrice = Double.parseDouble(priceRaw);
                                } catch (NumberFormatException ignored) {}
                            }
                            optionsList.add(new CustomizationOption(optName, extraPrice));
                        }
                    }
                }

                CustomizationGroup group = new CustomizationGroup(
                        String.valueOf(System.currentTimeMillis()),
                        name,
                        optionsList
                );
                PosStorageManager.getInstance().addCustomization(group);
                refreshCustomizations();

                dialog.dismiss();
                Toast.makeText(activity, "Customization '" + name + "' saved!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private void showNewMenuItemDialog() {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_admin_menu_item_add, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnBack = dialogView.findViewById(R.id.btn_back_new_item);
        if (btnBack != null) btnBack.setOnClickListener(v -> dialog.dismiss());

        EditText etName = dialogView.findViewById(R.id.et_new_item_name);
        EditText etPrice = dialogView.findViewById(R.id.et_new_item_price);
        ChipGroup chipGroupCategories = dialogView.findViewById(R.id.chip_group_item_categories);
        Chip chipNewCategory = dialogView.findViewById(R.id.chip_add_new_category);

        populateDialogCategoryChips(chipGroupCategories, chipNewCategory, "Coffee");

        if (chipNewCategory != null) {
            chipNewCategory.setOnClickListener(v -> showAddCategoryDialog(chipGroupCategories, chipNewCategory));
        }

        View rowCustomizations = dialogView.findViewById(R.id.row_item_customizations);
        View btnAssignCustomization = dialogView.findViewById(R.id.btn_assign_customization);
        TextView tvCustSummary = dialogView.findViewById(R.id.tv_selected_customizations_summary);

        View.OnClickListener custPickListener = v -> {
            List<CustomizationGroup> allCusts = PosStorageManager.getInstance().getCustomizations();
            if (allCusts.isEmpty()) {
                Toast.makeText(activity, "No customizations created yet. Create one first!", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] names = new String[allCusts.size()];
            boolean[] checkedItems = new boolean[allCusts.size()];

            for (int i = 0; i < allCusts.size(); i++) {
                names[i] = allCusts.get(i).getName();
                checkedItems[i] = selectedCustomizationNames.contains(names[i]);
            }

            new AlertDialog.Builder(activity)
                    .setTitle("Assign Customizations")
                    .setMultiChoiceItems(names, checkedItems, (dialog1, which, isChecked) -> {
                        if (isChecked) {
                            if (!selectedCustomizationNames.contains(names[which])) {
                                selectedCustomizationNames.add(names[which]);
                            }
                        } else {
                            selectedCustomizationNames.remove(names[which]);
                        }
                    })
                    .setPositiveButton("Done", (dialog1, which) -> {
                        if (tvCustSummary != null) {
                            if (selectedCustomizationNames.isEmpty()) {
                                tvCustSummary.setText("None selected");
                            } else {
                                tvCustSummary.setText(TextUtils.join(", ", selectedCustomizationNames));
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        };

        if (rowCustomizations != null) rowCustomizations.setOnClickListener(custPickListener);
        if (btnAssignCustomization != null) btnAssignCustomization.setOnClickListener(custPickListener);

        View cardPhoto = dialogView.findViewById(R.id.card_add_item_photo);
        TextView tvPhotoLabel = dialogView.findViewById(R.id.tv_add_item_photo_label);
        final String[] chosenImage = {"No image"};

        if (cardPhoto != null) {
            cardPhoto.setOnClickListener(v -> {
                new AlertDialog.Builder(activity)
                        .setTitle("Select Item Image")
                        .setItems(new CharSequence[]{"No image", "Coffee Icon", "Pastry Icon"}, (d, which) -> {
                            if (which == 0) {
                                chosenImage[0] = "No image";
                                if (tvPhotoLabel != null) tvPhotoLabel.setText("No image");
                            } else if (which == 1) {
                                chosenImage[0] = "Coffee Icon";
                                if (tvPhotoLabel != null) tvPhotoLabel.setText("Coffee");
                            } else if (which == 2) {
                                chosenImage[0] = "Pastry Icon";
                                if (tvPhotoLabel != null) tvPhotoLabel.setText("Pastry");
                            }
                        })
                        .show();
            });
        }

        View btnSave = dialogView.findViewById(R.id.btn_save_new_item);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String itemName = etName != null ? etName.getText().toString().trim() : "";
                String priceRaw = etPrice != null ? etPrice.getText().toString().trim() : "";

                if (itemName.isEmpty()) {
                    if (etName != null) etName.setError("Item name required");
                    return;
                }
                if (priceRaw.isEmpty()) {
                    if (etPrice != null) etPrice.setError("Price required");
                    return;
                }

                double price = 0.0;
                try {
                    price = Double.parseDouble(priceRaw);
                } catch (NumberFormatException e) {
                    if (etPrice != null) etPrice.setError("Valid price required");
                    return;
                }

                int imageResId = 0;
                if ("Coffee Icon".equals(chosenImage[0])) {
                    imageResId = R.drawable.baseline_cafe_24;
                } else if ("Pastry Icon".equals(chosenImage[0])) {
                    imageResId = R.drawable.ic_menu_barista;
                }

                String itemCategory = getSelectedCategoryFromChipGroup(chipGroupCategories);

                Product product = new Product(
                        String.valueOf(System.currentTimeMillis()),
                        itemName,
                        itemCategory,
                        price,
                        imageResId,
                        true
                );
                PosStorageManager.getInstance().addProduct(product);
                refresh();

                dialog.dismiss();
                Toast.makeText(activity, "Menu item '" + itemName + "' added!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private void showEditMenuItemDialog(Product p) {
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_admin_menu_item_edit, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View btnBack = dialogView.findViewById(R.id.btn_back_edit_item);
        if (btnBack != null) btnBack.setOnClickListener(v -> dialog.dismiss());

        EditText etName = dialogView.findViewById(R.id.et_edit_item_name);
        EditText etPrice = dialogView.findViewById(R.id.et_edit_item_price);
        ChipGroup chipGroupCategories = dialogView.findViewById(R.id.chip_group_edit_item_categories);
        Chip chipNewCategory = dialogView.findViewById(R.id.chip_edit_add_new_category);

        if (etName != null) etName.setText(p.getName());
        if (etPrice != null) etPrice.setText(String.valueOf(p.getPrice()));

        populateDialogCategoryChips(chipGroupCategories, chipNewCategory, p.getCategory() != null ? p.getCategory() : "Coffee");

        if (chipNewCategory != null) {
            chipNewCategory.setOnClickListener(v -> showAddCategoryDialog(chipGroupCategories, chipNewCategory));
        }

        View cardPhoto = dialogView.findViewById(R.id.card_edit_item_photo);
        TextView btnRemovePhoto = dialogView.findViewById(R.id.btn_remove_edit_item_photo);
        TextView tvPhotoHint = dialogView.findViewById(R.id.tv_edit_photo_hint);
        final int[] editImageRes = {p.getImageResId()};

        if (cardPhoto != null) {
            cardPhoto.setOnClickListener(v -> {
                new AlertDialog.Builder(activity)
                        .setTitle("Select Item Image")
                        .setItems(new CharSequence[]{"No image", "Coffee Icon", "Pastry Icon"}, (d, which) -> {
                            if (which == 0) {
                                editImageRes[0] = 0;
                                if (tvPhotoHint != null) tvPhotoHint.setText("No image");
                            } else if (which == 1) {
                                editImageRes[0] = R.drawable.baseline_cafe_24;
                                if (tvPhotoHint != null) tvPhotoHint.setText("Coffee");
                            } else if (which == 2) {
                                editImageRes[0] = R.drawable.ic_menu_barista;
                                if (tvPhotoHint != null) tvPhotoHint.setText("Pastry");
                            }
                        })
                        .show();
            });
        }

        if (btnRemovePhoto != null) {
            btnRemovePhoto.setOnClickListener(v -> {
                editImageRes[0] = 0;
                if (tvPhotoHint != null) tvPhotoHint.setText("No image");
                Toast.makeText(activity, "Image removed", Toast.LENGTH_SHORT).show();
            });
        }

        View rowCustomizations = dialogView.findViewById(R.id.row_edit_item_customizations);
        View btnAssignCustomization = dialogView.findViewById(R.id.btn_edit_assign_customization);
        TextView tvCustSummary = dialogView.findViewById(R.id.tv_edit_customizations_summary);

        View.OnClickListener custPickListener = v -> {
            List<CustomizationGroup> allCusts = PosStorageManager.getInstance().getCustomizations();
            if (allCusts.isEmpty()) {
                Toast.makeText(activity, "No customizations created yet.", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] names = new String[allCusts.size()];
            boolean[] checkedItems = new boolean[allCusts.size()];

            for (int i = 0; i < allCusts.size(); i++) {
                names[i] = allCusts.get(i).getName();
                checkedItems[i] = selectedCustomizationNames.contains(names[i]);
            }

            new AlertDialog.Builder(activity)
                    .setTitle("Assign Customizations")
                    .setMultiChoiceItems(names, checkedItems, (dialog1, which, isChecked) -> {
                        if (isChecked) {
                            if (!selectedCustomizationNames.contains(names[which])) {
                                selectedCustomizationNames.add(names[which]);
                            }
                        } else {
                            selectedCustomizationNames.remove(names[which]);
                        }
                    })
                    .setPositiveButton("Done", (dialog1, which) -> {
                        if (tvCustSummary != null) {
                            if (selectedCustomizationNames.isEmpty()) {
                                tvCustSummary.setText("None selected");
                            } else {
                                tvCustSummary.setText(TextUtils.join(", ", selectedCustomizationNames));
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        };

        if (rowCustomizations != null) rowCustomizations.setOnClickListener(custPickListener);
        if (btnAssignCustomization != null) btnAssignCustomization.setOnClickListener(custPickListener);

        View btnDelete = dialogView.findViewById(R.id.btn_delete_edit_item);
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                dialog.dismiss();
                confirmDeleteMenuItem(p);
            });
        }

        View btnSave = dialogView.findViewById(R.id.btn_save_edit_item);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : "";
                String priceRaw = etPrice != null ? etPrice.getText().toString().trim() : "";

                if (name.isEmpty()) {
                    if (etName != null) etName.setError("Name required");
                    return;
                }
                double price = p.getPrice();
                try {
                    price = Double.parseDouble(priceRaw);
                } catch (NumberFormatException ignored) {}

                String itemCategory = getSelectedCategoryFromChipGroup(chipGroupCategories);
                p.setName(name);
                p.setPrice(price);
                p.setCategory(itemCategory);
                p.setImageResId(editImageRes[0]);

                try {
                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("products")
                            .document(p.getId())
                            .set(p);
                } catch (Exception ignored) {}

                refresh();
                dialog.dismiss();
                Toast.makeText(activity, "Item '" + name + "' updated!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private void confirmDeleteMenuItem(Product p) {
        new AlertDialog.Builder(activity)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + p.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    PosStorageManager.getInstance().getProducts().remove(p);
                    try {
                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("products")
                                .document(p.getId())
                                .delete();
                    } catch (Exception ignored) {}

                    refresh();
                    Toast.makeText(activity, "Item deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void populateDialogCategoryChips(ChipGroup chipGroup, Chip chipAddNew, String selectedCategory) {
        if (chipGroup == null) return;

        chipGroup.setSingleSelection(true);

        for (int i = chipGroup.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroup.getChildAt(i);
            if (child != chipAddNew) {
                chipGroup.removeViewAt(i);
            }
        }

        List<String> categories = PosStorageManager.getInstance().getCategories();
        for (String cat : categories) {
            Chip chip = new Chip(activity);
            chip.setId(View.generateViewId());
            chip.setText(cat);
            chip.setCheckable(true);
            if (cat.equalsIgnoreCase(selectedCategory)) {
                chip.setChecked(true);
            }

            int index = chipAddNew != null ? Math.max(0, chipGroup.indexOfChild(chipAddNew)) : chipGroup.getChildCount();
            chipGroup.addView(chip, index);
        }
    }

    private String getSelectedCategoryFromChipGroup(ChipGroup chipGroup) {
        if (chipGroup == null) return "Coffee";
        int checkedId = chipGroup.getCheckedChipId();
        if (checkedId != View.NO_ID) {
            Chip chip = chipGroup.findViewById(checkedId);
            if (chip != null && chip.getText() != null && !"+ New".equalsIgnoreCase(chip.getText().toString().trim())) {
                return chip.getText().toString().trim();
            }
        }
        return "Coffee";
    }

    private void showAddCategoryDialog(ChipGroup dialogChipGroup, Chip chipAddNew) {
        EditText etCategory = new EditText(activity);
        etCategory.setHint("Category Name (e.g. Smoothies, Tea)");
        etCategory.setSingleLine(true);

        int padPx = (int) (20 * activity.getResources().getDisplayMetrics().density);
        FrameLayout container = new FrameLayout(activity);
        container.setPadding(padPx, padPx / 2, padPx, 0);
        container.addView(etCategory);

        new AlertDialog.Builder(activity)
                .setTitle("New Category")
                .setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String categoryName = etCategory.getText().toString().trim();
                    if (!categoryName.isEmpty()) {
                        PosStorageManager.getInstance().addCategory(categoryName);
                        populateDialogCategoryChips(dialogChipGroup, chipAddNew, categoryName);
                        refresh(); // Appends new category chip to menu screen
                        Toast.makeText(activity, "Category '" + categoryName + "' added!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
