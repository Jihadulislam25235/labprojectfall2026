package service;

import exception.OutOfStockException;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Product;

public class InventoryService implements Searchable<Product> {
    private final List<Product> products = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();

    public InventoryService() {
        for (String c : new String[]{"Electronics", "Grocery", "Clothing", "Stationery", "Others"}) {
            categories.add(new Category(c));
        }
    }
    
    public boolean addProduct(Product p) {
        if (searchById(p.getId()) != null) return false;
        addCategory(p.getCategory());
        products.add(p);
        return true;
    }

    public boolean updateProduct(String id, String name, Category cat, double price, int stock) {
        Product p = searchById(id);
        if (p == null) return false;
        addCategory(cat);
        p.setName(name);
        p.setCategory(cat);
        p.setPrice(price);
        p.setStock(stock);
        return true;
    }

    public boolean deleteProduct(String id) {
        Product p = searchById(id);
        return p != null && products.remove(p);
    }

    public List<Product> getAllProducts() {
    	 return products; 
    }

    public void setProducts(List<Product> list) {
        products.clear();
        for (Product p : list) addProduct(p);
    }

    @Override
    public Product searchById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    @Override
    public List<Product> searchByKeyword(String keyword) {
        List<Product> result = new ArrayList<>();
        String k = keyword.toLowerCase();
        for (Product p : products) {
            if (p.getId().toLowerCase().contains(k) || p.getName().toLowerCase().contains(k)) {
                result.add(p);
            }
        }
        return result;
    }

    public boolean increaseStock(String id, int qty) {
        Product p = searchById(id);
        if (p == null) return false;
        p.addStock(qty);
        return true;
    }

    public boolean decreaseStock(String id, int qty) throws OutOfStockException {
        Product p = searchById(id);
        if (p == null) return false;
        p.reduceStock(qty);
        return true;
    }

    public int getTotalProducts() { 
    	return products.size(); 
    }

    public double getTotalStockValue() {
        double sum = 0;
        for (Product p : products) sum += p.getTotalValue();
        return sum;
    }

    public int getLowStockCount() {
        int count = 0;
        for (Product p : products) if (p.isLowStock()) count++;
        return count;
    }

    public List<Category> getCategories() { 
    	return categories; 
    }

    public boolean addCategory(Category c) {
        if (categories.contains(c)) return false;
        categories.add(c);
        return true;
    }
}
