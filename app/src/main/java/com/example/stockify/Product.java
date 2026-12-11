
package com.example.stockify;

public class Product {
    public String id;
    public String name;
    public String category;
    public long price;
    public int stock;

    public Product(String id, String name,
                   String category, long price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }
}
