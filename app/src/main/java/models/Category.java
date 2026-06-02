package com.example.shoppinglist.models;

public class Category {
    private int id;
    private String name;

    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }
    // геттеры и сеттеры...
    public int getId() { return id; }
    public String getName() { return name; }
}