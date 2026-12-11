package com.example.stockify;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    // WARNA STOCKIFY
    private final int PRIMARY = Color.rgb(179, 136, 235);
    private final int PLUM = Color.rgb(247, 174, 248);
    private final int DARK = Color.rgb(48, 39, 68);
    private final int SECONDARY = Color.rgb(135, 122, 145);
    private final int PINK_BG = Color.rgb(252, 225, 233);
    private final int PURPLE_BG = Color.rgb(229, 217, 242);
    private final int WHITE = Color.WHITE;
    private final int RED = Color.rgb(193, 38, 69);
    private final int GREEN = Color.rgb(46, 125, 80);

    // KOMPONEN DASHBOARD
    private TextView txtTotalProducts;
    private TextView txtTotalStock;
    private TextView txtLowStock;
    private TextView txtProductDescription;

    private EditText edtSearch;
    private Button btnAdd;
    private LinearLayout layoutProducts;

    // DATA BARANG
    private ArrayList<Product> products = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        loadProducts();
        setupListeners();
        refreshDashboard();
    }

    // MENGHUBUNGKAN KOMPONEN XML
    private void initializeViews() {

        txtTotalProducts = findViewById(R.id.txtTotalProducts);
        txtTotalStock = findViewById(R.id.txtTotalStock);
        txtLowStock = findViewById(R.id.txtLowStock);
        txtProductDescription = findViewById(R.id.txtProductDescription);

        edtSearch = findViewById(R.id.edtSearch);
        btnAdd = findViewById(R.id.btnAdd);
        layoutProducts = findViewById(R.id.layoutProducts);
    }

    // MEMUAT DATA
    private void loadProducts() {
        products = StorageHelper.getProducts(this);

        if (products == null) {
            products = new ArrayList<>();
        }
    }

    // MENYIMPAN DATA
    private void saveProducts() {
        StorageHelper.saveProducts(this, products);
    }

    // LISTENER
    private void setupListeners() {

        btnAdd.setOnClickListener(v -> showProductDialog(null));

        edtSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                displayProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // MEMPERBARUI DASHBOARD
    private void refreshDashboard() {

        int totalStock = 0;
        int lowStock = 0;

        for (Product p : products) {

            totalStock += p.stock;

            if (p.stock <= 5) {
                lowStock++;
            }
        }

        txtTotalProducts.setText(String.valueOf(products.size()));

        txtTotalStock.setText(totalStock + " Unit");

        txtLowStock.setText(lowStock + " barang");

        txtProductDescription.setText(
                products.size() + " jenis barang terdaftar"
        );

        displayProducts(edtSearch.getText().toString());
    }

    // MENAMPILKAN DAFTAR BARANG
    private void displayProducts(String keyword) {

        layoutProducts.removeAllViews();

        for (Product p : products) {

            if (p.name.toLowerCase(Locale.ROOT)
                    .contains(keyword.toLowerCase(Locale.ROOT))) {

                addProductCard(p);
            }
        }

        if (layoutProducts.getChildCount() == 0) {

            TextView empty = new TextView(this);

            empty.setText(
                    keyword.isEmpty()
                            ? "Belum ada barang.\nTambahkan barang pertamamu!"
                            : "Barang tidak ditemukan."
            );

            empty.setTextSize(13);
            empty.setTextColor(SECONDARY);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(15, 30, 15, 30);

            layoutProducts.addView(empty);
        }
    }

    // MEMBUAT KARTU BARANG
    private void addProductCard(Product p) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));

        card.setBackground(createBackground(
                WHITE, 16, Color.rgb(234, 223, 244), 1
        ));

        card.setElevation(dp(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        -1, -2
                );

        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        // BARIS INFORMASI
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        // IKON BARANG
        TextView icon = new TextView(this);
        icon.setText("▦");
        icon.setTextSize(24);
        icon.setTextColor(PRIMARY);
        icon.setGravity(Gravity.CENTER);

        icon.setBackground(createBackground(PURPLE_BG, 12, PURPLE_BG, 0));

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(42), dp(42));

        iconParams.setMargins(0, 0, dp(10), 0);
        icon.setLayoutParams(iconParams);

        // NAMA DAN KATEGORI
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(0, -2, 1);

        info.setLayoutParams(infoParams);

        TextView name = new TextView(this);
        name.setText(p.name);
        name.setTextSize(13);
        name.setTextColor(DARK);
        name.setTypeface(null, Typeface.BOLD);

        TextView category = new TextView(this);
        category.setText(p.category);
        category.setTextSize(11);
        category.setTextColor(SECONDARY);

        info.addView(name);
        info.addView(category);

        // STATUS BARANG
        TextView status = new TextView(this);

        if (p.stock <= 5) {
            status.setText("Stok Menipis");
            status.setTextColor(RED);
            status.setBackground(createBackground(
                    PINK_BG, 8, PINK_BG, 0
            ));
        } else {
            status.setText("Tersedia");
            status.setTextColor(GREEN);
            status.setBackground(createBackground(
                    Color.rgb(225, 245, 232),
                    8, Color.rgb(225, 245, 232), 0
            ));
        }

        status.setTextSize(9);
        status.setPadding(dp(8), dp(5), dp(8), dp(5));

        top.addView(icon);
        top.addView(info);
        top.addView(status);

        // HARGA DAN STOK
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.HORIZONTAL);
        details.setGravity(Gravity.CENTER_VERTICAL);

        details.setPadding(0, dp(10), 0, dp(10));

        TextView price = new TextView(this);
        price.setText(formatRupiah(p.price));
        price.setTextSize(12);
        price.setTextColor(DARK);

        TextView stock = new TextView(this);
        stock.setText(p.stock + " unit");
        stock.setTextSize(11);
        stock.setTextColor(DARK);
        stock.setTypeface(null, Typeface.BOLD);

        details.addView(price,
                new LinearLayout.LayoutParams(0, -2, 1));

        details.addView(stock);

        // TOMBOL EDIT DAN HAPUS
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView edit = createActionButton(
                "✎  Edit", PURPLE_BG, DARK
        );

        TextView delete = createActionButton(
                "▤  Hapus", PINK_BG, RED
        );

        LinearLayout.LayoutParams actionParams =
                new LinearLayout.LayoutParams(0, dp(38), 1);

        actionParams.setMargins(0, 0, dp(5), 0);
        edit.setLayoutParams(actionParams);

        LinearLayout.LayoutParams deleteParams =
                new LinearLayout.LayoutParams(0, dp(38), 1);

        deleteParams.setMargins(dp(5), 0, 0, 0);
        delete.setLayoutParams(deleteParams);

        edit.setOnClickListener(v -> showProductDialog(p));

        delete.setOnClickListener(v -> confirmDelete(p));

        actions.addView(edit);
        actions.addView(delete);

        card.addView(top);
        card.addView(details);
        card.addView(actions);

        layoutProducts.addView(card);
    }

    // MEMBUAT TOMBOL KARTU
    private TextView createActionButton(
            String text, int background, int textColor) {

        TextView button = new TextView(this);

        button.setText(text);
        button.setTextSize(11);
        button.setTextColor(textColor);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);

        button.setBackground(createBackground(
                background, 10, background, 0
        ));

        return button;
    }

    // DIALOG TAMBAH DAN EDIT BARANG
    private void showProductDialog(Product selectedProduct) {

        boolean isEdit = selectedProduct != null;

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), dp(5));

        EditText inputName = createInput("Nama barang");
        EditText inputCategory = createInput("Kategori barang");
        EditText inputPrice = createInput("Harga barang");
        EditText inputStock = createInput("Jumlah stok");

        inputPrice.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        inputStock.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        form.addView(inputName);
        form.addView(inputCategory);
        form.addView(inputPrice);
        form.addView(inputStock);

        if (isEdit) {

            inputName.setText(selectedProduct.name);
            inputCategory.setText(selectedProduct.category);
            inputPrice.setText(String.valueOf(selectedProduct.price));
            inputStock.setText(String.valueOf(selectedProduct.stock));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Barang" : "Tambah Barang")
                .setView(form)
                .setNegativeButton("Batal", null)
                .setPositiveButton(
                        isEdit ? "Simpan" : "Tambah", null
                )
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(PRIMARY);

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(SECONDARY);

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name = inputName.getText()
                                .toString().trim();

                        String category = inputCategory.getText()
                                .toString().trim();

                        String priceText = inputPrice.getText()
                                .toString().trim();

                        String stockText = inputStock.getText()
                                .toString().trim();

                        if (name.isEmpty() ||
                                category.isEmpty() ||
                                priceText.isEmpty() ||
                                stockText.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "Semua kolom harus diisi!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        try {

                            long price = Long.parseLong(priceText);
                            int stock = Integer.parseInt(stockText);

                            if (price < 0 || stock < 0) {

                                Toast.makeText(
                                        this,
                                        "Harga dan stok tidak boleh negatif!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                return;
                            }

                            if (isEdit) {

                                selectedProduct.name = name;
                                selectedProduct.category = category;
                                selectedProduct.price = price;
                                selectedProduct.stock = stock;

                                Toast.makeText(
                                        this,
                                        "Barang berhasil diperbarui!",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Product newProduct = new Product(
                                        UUID.randomUUID().toString(),
                                        name,
                                        category,
                                        price,
                                        stock
                                );

                                products.add(newProduct);

                                Toast.makeText(
                                        this,
                                        "Barang berhasil ditambahkan!",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                            saveProducts();
                            refreshDashboard();
                            dialog.dismiss();

                        } catch (NumberFormatException e) {

                            Toast.makeText(
                                    this,
                                    "Harga atau stok tidak valid!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // MEMBUAT INPUT FORM
    private EditText createInput(String hint) {

        EditText input = new EditText(this);

        input.setHint(hint);
        input.setTextSize(13);
        input.setTextColor(DARK);
        input.setHintTextColor(SECONDARY);
        input.setSingleLine(true);
        input.setPadding(dp(12), dp(8), dp(12), dp(8));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(48));

        params.setMargins(0, 0, 0, dp(10));

        input.setLayoutParams(params);

        input.setBackground(createBackground(
                Color.rgb(248, 247, 255),
                10,
                Color.rgb(229, 217, 242),
                1
        ));

        return input;
    }

    // KONFIRMASI HAPUS
    private void confirmDelete(Product p) {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Barang")
                .setMessage(
                        "Apakah kamu yakin ingin menghapus " +
                                p.name + "?"
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {

                    products.remove(p);

                    saveProducts();
                    refreshDashboard();

                    Toast.makeText(
                            this,
                            "Barang berhasil dihapus!",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    // FORMAT RUPIAH
    private String formatRupiah(long price) {

        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        format.setMaximumFractionDigits(0);

        return format.format(price);
    }

    // MEMBUAT BACKGROUND ROUNDED TANPA FILE DRAWABLE
    private GradientDrawable createBackground(
            int color, int radius, int strokeColor, int strokeWidth) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeWidth > 0) {
            drawable.setStroke(dp(strokeWidth), strokeColor);
        }

        return drawable;
    }

    // KONVERSI DP
    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}
