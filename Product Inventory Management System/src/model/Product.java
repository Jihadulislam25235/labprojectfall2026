package model;

import exception.OutOfStockException;

public class Product extends Item {
    public static final int LOW_STOCK_LIMIT = 5;

    private Category category;
    private double price;
    private int stock;

    public Product(String id, String name, Category category, double price, int stock) {
        super(id, name);
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public Category getCategory() {
    	return category;
    }
    public double getPrice() {
    	return price;
    }
    public int getStock() { 
    	return stock; 
    }

    public void setCategory(Category category) { 
    	this.category = category; 
    }
    public void setPrice(double price) { 
    	this.price = price; 
    }
    public void setStock(int stock) { 
    	this.stock = stock; 
    }

    public void addStock(int qty) {
        stock += qty;
    }

    public void reduceStock(int qty) throws OutOfStockException {
        if (stock == 0) {
            throw new OutOfStockException(getName() + " is out of stock!");
        }
        if (qty > stock) {
            throw new OutOfStockException(
                "Only " + stock + " unit(s) of " + getName() + " available!");
        }
        stock -= qty;
    }

    public boolean isLowStock() {
    	return stock < LOW_STOCK_LIMIT;
    }

    public double getTotalValue() {
    	return price * stock;
    }

    @Override
    public void displayDetails() {
        System.out.println("ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Category: " + category);
        System.out.println("Price: " + price);
        System.out.println("Stock: " + stock);
    }
}
