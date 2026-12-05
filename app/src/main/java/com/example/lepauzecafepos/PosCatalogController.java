package com.example.lepauzecafepos;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lepauzecafepos.model.CartItem;
import com.example.lepauzecafepos.model.Product;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PosCatalogController {
    private final Activity activity;
    private final List<CartItem> cartItems;
    private final Runnable onCartUpdated;
    private View catalogView;
    private String selectedCategory = "All";
    private String searchQuery = "";

    public PosCatalogController(Activity activity, List<CartItem> cartItems, Runnable onCartUpdated) {
        this.activity = activity;
        this.cartItems = cartItems;
        this.onCartUpdated = onCartUpdated;
    }

    public void bindCatalog(View rootView) {
        this.catalogView = rootView;

        EditText etSearch = rootView.findViewById(R.id.et_search_product);
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s != null ? s.toString().trim() : "";
                    refreshCatalog();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        ChipGroup chipGroup = rootView.findViewById(R.id.chip_group_categories);
        populateCategoryChips(chipGroup);

        refreshCatalog();
    }

    private void populateCategoryChips(ChipGroup chipGroup) {
        if (chipGroup == null) return;

        for (int i = chipGroup.getChildCount() - 1; i >= 0; i--) {
            View child = chipGroup.getChildAt(i);
            if (child.getId() != R.id.chip_all) {
                chipGroup.removeViewAt(i);
            }
        }

        Chip chipAll = chipGroup.findViewById(R.id.chip_all);
        if (chipAll != null) {
            chipAll.setChecked("All".equalsIgnoreCase(selectedCategory));
            chipAll.setOnClickListener(v -> {
                selectedCategory = "All";
                refreshCatalog();
            });
        }

        List<String> categories = PosStorageManager.getInstance().getCategories();
        for (String cat : categories) {
            Chip chip = new Chip(activity);
            chip.setId(View.generateViewId());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(cat.equalsIgnoreCase(selectedCategory));
            chip.setOnClickListener(v -> {
                selectedCategory = cat;
                refreshCatalog();
            });
            chipGroup.addView(chip);
        }
    }

    public void refreshCatalog() {
        if (catalogView == null) return;

        RecyclerView rvProducts = catalogView.findViewById(R.id.rv_products);
        if (rvProducts == null) return;

        List<Product> allProducts = PosStorageManager.getInstance().getProducts();
        List<Product> filtered = new ArrayList<>();

        for (Product p : allProducts) {
            if (p == null) continue;
            boolean matchesCategory = "All".equalsIgnoreCase(selectedCategory) ||
                    (p.getCategory() != null && p.getCategory().equalsIgnoreCase(selectedCategory));
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (p.getName() != null && p.getName().toLowerCase(Locale.getDefault()).contains(searchQuery.toLowerCase(Locale.getDefault())));

            if (matchesCategory && matchesSearch) {
                filtered.add(p);
            }
        }

        rvProducts.setLayoutManager(new GridLayoutManager(activity, 3));
        rvProducts.setAdapter(new RecyclerView.Adapter<>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pos_product_card, parent, false);
                return new RecyclerView.ViewHolder(view) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                Product p = filtered.get(position);
                View v = holder.itemView;

                TextView tvName = v.findViewById(R.id.tv_product_name);
                TextView tvCategory = v.findViewById(R.id.tv_product_category);
                TextView tvPrice = v.findViewById(R.id.tv_product_price);

                if (tvName != null) tvName.setText(p.getName());
                if (tvCategory != null) tvCategory.setText(p.getCategory() != null ? p.getCategory() : "General");
                if (tvPrice != null) tvPrice.setText(String.format(Locale.US, "₱%.2f", p.getPrice()));

                v.setOnClickListener(v1 -> addToCart(p));
                View card = v.findViewById(R.id.card_product_item);
                if (card != null) {
                    card.setOnClickListener(v1 -> addToCart(p));
                }
            }

            @Override
            public int getItemCount() {
                return filtered.size();
            }
        });
    }

    private void addToCart(Product p) {
        boolean found = false;
        for (CartItem item : cartItems) {
            if (item.getProduct() != null && item.getProduct().getId() != null && item.getProduct().getId().equals(p.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                found = true;
                break;
            }
        }
        if (!found) {
            cartItems.add(new CartItem(p, 1));
        }

        if (onCartUpdated != null) {
            onCartUpdated.run();
        }
        Toast.makeText(activity, p.getName() + " added to cart", Toast.LENGTH_SHORT).show();
    }
}
