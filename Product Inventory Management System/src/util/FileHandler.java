package util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Product;

public class FileHandler {
    private static final String SEP = "|";

    public static void save(List<Product> products, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            for (Product p : products) {
                out.println(p.getId() + SEP + p.getName() + SEP + p.getCategory().getName() + SEP + p.getPrice() + SEP + p.getStock());
            }
        }
    }

    public static List<Product> load(String path) throws IOException {
        List<Product> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return list;

        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) 
                	continue;
                String[] f = line.split("\\|");
                if (f.length != 5)
                	continue;
                try {
                    list.add(new Product(f[0], f[1], new Category(f[2]), Double.parseDouble(f[3]), Integer.parseInt(f[4])));
                } 
                catch (NumberFormatException ignored) {
                	
                }
            }
        }
        return list;
    }
}
