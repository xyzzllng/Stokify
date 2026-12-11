package com.example.stockify;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class StorageHelper {

    private static final String PREF_NAME = "StockifyData";
    private static final String KEY_PRODUCTS = "products";

    public static void saveProducts(
            Context context, ArrayList<Product> products) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        JSONArray jsonArray = new JSONArray();

        try {
            for (Product product : products) {
                JSONObject object = new JSONObject();

                object.put("id", product.id);
                object.put("name", product.name);
                object.put("category", product.category);
                object.put("price", product.price);
                object.put("stock", product.stock);

                jsonArray.put(object);
            }

            prefs.edit()
                    .putString(KEY_PRODUCTS, jsonArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Product> getProducts(Context context) {

        SharedPreferences prefs = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        String data = prefs.getString(KEY_PRODUCTS, "[]");

        ArrayList<Product> products = new ArrayList<>();

        try {
            JSONArray jsonArray = new JSONArray(data);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.getJSONObject(i);

                Product product = new Product(
                        object.getString("id"),
                        object.getString("name"),
                        object.getString("category"),
                        object.getLong("price"),
                        object.getInt("stock")
                );

                products.add(product);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }
}
