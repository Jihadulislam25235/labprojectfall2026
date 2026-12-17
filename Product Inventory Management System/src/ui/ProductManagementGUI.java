
package ui;

import exception.OutOfStockException;
import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Category;
import model.Product;
import service.InventoryService;
import util.FileHandler;

public class ProductManagementGUI extends JFrame {

    private static final String DATA_FILE = "products.dat";
    private static final String ALL = "All Categories";

    private final InventoryService service = new InventoryService();

    private JTextField txtId, txtName, txtPrice, txtStock, txtSearch;
    private JComboBox<Category> cmbCategory;
    private JComboBox<String> cmbFilter;
    private JSpinner spnQty;
    private JLabel lblTotal, lblValue, lblLow;
    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    public ProductManagementGUI() {
        setTitle("Product Inventory Manager");
        setSize(1150, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildDashboard(), BorderLayout.NORTH);
        root.add(buildLeftPanel(), BorderLayout.WEST);
        root.add(buildTablePanel(), BorderLayout.CENTER);
        add(root);

        loadFromFile();
        refreshCategoryBoxes();
        refreshTable();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveToFile(false);
            }
        });

        setVisible(true);
    }

    private JPanel buildDashboard() {
        JPanel p = new JPanel(new GridLayout(1, 3, 10, 0));
        lblTotal = dashLabel(new Color(33, 97, 140));
        lblValue = dashLabel(new Color(30, 132, 73));
        lblLow = dashLabel(new Color(176, 58, 46));
        p.add(lblTotal);
        p.add(lblValue);
        p.add(lblLow);
        return p;
    }

    private JLabel dashLabel(Color bg) {
        JLabel l = new JLabel("", SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Arial", Font.BOLD, 16));
        l.setBorder(BorderFactory.createEmptyBorder(14, 5, 14, 5));
        return l;
    }

    private JPanel buildLeftPanel() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(330, 0));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 12));
        form.setBorder(BorderFactory.createTitledBorder("Product Details"));
        txtId = new JTextField();
        txtName = new JTextField();
        txtPrice = new JTextField();
        txtStock = new JTextField();
        cmbCategory = new JComboBox<>();
        JButton btnNewCat = new JButton("+");
        btnNewCat.setToolTipText("Add new category");
        btnNewCat.addActionListener(e -> addNewCategory());
        JPanel catRow = new JPanel(new BorderLayout(4, 0));
        catRow.add(cmbCategory, BorderLayout.CENTER);
        catRow.add(btnNewCat, BorderLayout.EAST);

        form.add(new JLabel("Product ID:"));
        form.add(txtId);
        form.add(new JLabel("Name:"));         
        form.add(txtName);
        form.add(new JLabel("Category:"));     
        form.add(catRow);
        form.add(new JLabel("Price:"));       
        form.add(txtPrice);
        form.add(new JLabel("Stock:"));        
        form.add(txtStock);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        JPanel crud = new JPanel(new GridLayout(2, 3, 8, 8));
        crud.setBorder(BorderFactory.createTitledBorder("Actions"));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnFind = new JButton("Find by ID");
        JButton btnClear = new JButton("Clear");
        JButton btnSave = new JButton("Save File");
        crud.add(btnAdd); 
        crud.add(btnUpdate); 
        crud.add(btnDelete);
        crud.add(btnFind); 
        crud.add(btnClear); 
        crud.add(btnSave);
        crud.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnFind.addActionListener(e -> findProduct());
        btnClear.addActionListener(e -> clearFields());
        btnSave.addActionListener(e -> saveToFile(true));

        JPanel stock = new JPanel(new GridLayout(2, 2, 8, 8));
        stock.setBorder(BorderFactory.createTitledBorder("Stock Management"));
        spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        JButton btnIn = new JButton("Add Stock");
        JButton btnOut = new JButton("Reduce Stock");
        stock.add(new JLabel("Quantity:"));
        stock.add(spnQty);
        stock.add(btnIn);
        stock.add(btnOut);
        stock.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        btnIn.addActionListener(e -> changeStock(true));
        btnOut.addActionListener(e -> changeStock(false));

        left.add(form);
        left.add(Box.createVerticalStrut(10));
        left.add(crud);
        left.add(Box.createVerticalStrut(10));
        left.add(stock);
        left.add(Box.createVerticalGlue());
        return left;
    }

    private JPanel buildTablePanel() {
        JPanel center = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBorder(BorderFactory.createTitledBorder("Live Search & Filter"));
        txtSearch = new JTextField();
        cmbFilter = new JComboBox<>();
        bar.add(new JLabel("Search (ID / Name): "), BorderLayout.WEST);
        bar.add(txtSearch, BorderLayout.CENTER);
        bar.add(cmbFilter, BorderLayout.EAST);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { 
            	applyFilter(); 
            }
            public void removeUpdate(DocumentEvent e) { 
            	applyFilter(); 
            }
            public void changedUpdate(DocumentEvent e) { 
            	applyFilter(); 
            }
        });
        cmbFilter.addActionListener(e -> applyFilter());

        String[] cols = {"ID", "Name", "Category", "Price", "Stock"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override 
            public boolean isCellEditable(int r, int c) {
            	 return false; 
            }
            @Override 
            public Class<?> getColumnClass(int c) {
                if (c == 3) return Double.class;
                if (c == 4) return Integer.class;
                return String.class;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        table.setDefaultRenderer(Object.class, new LowStockRenderer());
        table.setDefaultRenderer(String.class, new LowStockRenderer());
        table.setDefaultRenderer(Double.class, new LowStockRenderer());
        table.setDefaultRenderer(Integer.class, new LowStockRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRow();
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Products (click header to sort | red = low stock)"));

        center.add(bar, BorderLayout.NORTH);
        center.add(sp, BorderLayout.CENTER);
        return center;
    }

    private class LowStockRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            int modelRow = t.convertRowIndexToModel(row);
            int stock = (Integer) tableModel.getValueAt(modelRow, 4);
            if (!sel) {
                if (stock < Product.LOW_STOCK_LIMIT) {
                    c.setBackground(new Color(255, 205, 205));
                    c.setForeground(new Color(150, 0, 0));
                } 
                else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
            }
            return c;
        }
    }

    private void addProduct() {
        if (!validateFields()) return;
        Product p = new Product(txtId.getText().trim(), txtName.getText().trim(),
                (Category) cmbCategory.getSelectedItem(),
                Double.parseDouble(txtPrice.getText().trim()),
                Integer.parseInt(txtStock.getText().trim()));
        if (service.addProduct(p)) {
            refreshTable();
            msg("Product added successfully!");
            clearFields();
        } 
        else {
            msg("Product ID already exists!");
        }
    }

    private void updateProduct() {
        if (!validateFields()) return;
        boolean ok = service.updateProduct(txtId.getText().trim(), txtName.getText().trim(),
                (Category) cmbCategory.getSelectedItem(),
                Double.parseDouble(txtPrice.getText().trim()),
                Integer.parseInt(txtStock.getText().trim()));
        if (ok) {
            refreshTable();
            msg("Product updated successfully!");
            clearFields();
        } else {
            msg("Product not found!");
        }
    }

    private void deleteProduct() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { 
        	msg("Please enter Product ID."); 
        	return; 
        }
        if (service.searchById(id) == null) { 
        	msg("Product not found!"); 
        	return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Delete this product?","Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            service.deleteProduct(id);
            refreshTable();
            clearFields();
            msg("Product deleted!");
        }
    }

    private void findProduct() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { 
        	msg("Please enter Product ID."); 
        	return; 
        }
        Product p = service.searchById(id);
        if (p == null) { 
        	msg("Product not found!"); 
        	return;
        }
        fillForm(p);
        msg("Product found!");
    }

    private void changeStock(boolean add) {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { 
        	msg("Select a product or enter Product ID."); 
        	return; 
        }
        int qty = (Integer) spnQty.getValue();
        try {
            boolean ok = add ? service.increaseStock(id, qty) : service.decreaseStock(id, qty);
            if (!ok) { 
            	msg("Product not found!"); 
            	return; 
            }
            refreshTable();
            Product p = service.searchById(id);
            txtStock.setText(String.valueOf(p.getStock()));
            if (p.isLowStock()) {
                msg("Warning: low stock! Only " + p.getStock() + " left.");
            }
        } 
        catch (OutOfStockException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Out of Stock", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addNewCategory() {
        String name = JOptionPane.showInputDialog(this, "New category name:");
        if (name == null || name.trim().isEmpty()) 
        	return;
        name = name.trim().replace("|", "");
        Category c = new Category(name);
        if (!service.addCategory(c)) { 
        	msg("Category already exists!"); 
        	return; 
        }
        refreshCategoryBoxes();
        cmbCategory.setSelectedItem(c);
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        spnQty.setValue(1);
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
        table.clearSelection();
    }

    private boolean validateFields() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        if (id.isEmpty() || name.isEmpty() || txtPrice.getText().trim().isEmpty() || txtStock.getText().trim().isEmpty()) {
            msg("Please fill in all fields.");
            return false;
        }
        if (id.contains("|") || name.contains("|")) {
            msg("The '|' character is not allowed.");
            return false;
        }
        try {
            if (Double.parseDouble(txtPrice.getText().trim()) < 0) {
                msg("Price cannot be negative.");
                return false;
            }
        } 
        catch (NumberFormatException e) {
            msg("Please enter a valid price.");
            return false;
        }
        try {
            if (Integer.parseInt(txtStock.getText().trim()) < 0) {
                msg("Stock cannot be negative.");
                return false;
            }
        } 
        catch (NumberFormatException e) {
            msg("Stock must be a whole number.");
            return false;
        }
        return true;
    }

    private void fillForm(Product p) {
        txtId.setText(p.getId());
        txtName.setText(p.getName());
        cmbCategory.setSelectedItem(p.getCategory());
        txtPrice.setText(String.valueOf(p.getPrice()));
        txtStock.setText(String.valueOf(p.getStock()));
    }

    private void loadSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;
        int r = table.convertRowIndexToModel(viewRow);
        Product p = service.searchById(tableModel.getValueAt(r, 0).toString());
        if (p != null) fillForm(p);
    }

    private void applyFilter() {
        final String text = txtSearch.getText().trim().toLowerCase();
        final String cat = (String) cmbFilter.getSelectedItem();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                boolean textOk = text.isEmpty() || e.getStringValue(0).toLowerCase().contains(text) || e.getStringValue(1).toLowerCase().contains(text);
                boolean catOk = cat == null || cat.equals(ALL) || e.getStringValue(2).equalsIgnoreCase(cat);
                return textOk && catOk;
            }
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : service.getAllProducts()) {
            tableModel.addRow(new Object[]{p.getId(), p.getName(),
                    p.getCategory().getName(), p.getPrice(), p.getStock()});
        }
        updateDashboard();
        saveToFile(false);
    }

    private void refreshCategoryBoxes() {
        Object selForm = cmbCategory.getSelectedItem();
        Object selFilter = cmbFilter.getSelectedItem();

        cmbCategory.removeAllItems();
        cmbFilter.removeAllItems();
        cmbFilter.addItem(ALL);
        for (Category c : service.getCategories()) {
            cmbCategory.addItem(c);
            cmbFilter.addItem(c.getName());
        }
        if (selForm != null) cmbCategory.setSelectedItem(selForm);
        if (selFilter != null) cmbFilter.setSelectedItem(selFilter);
    }

    private void updateDashboard() {
        lblTotal.setText("Total Products: " + service.getTotalProducts());
        lblValue.setText(String.format("Total Stock Value: %.2f", service.getTotalStockValue()));
        lblLow.setText("Low Stock Items: " + service.getLowStockCount());
    }

    private void loadFromFile() {
        try {
            service.setProducts(FileHandler.load(DATA_FILE));
        } 
        catch (IOException e) {
            msg("Could not load data file: " + e.getMessage());
        }
    }

    private void saveToFile(boolean showMessage) {
        try {
            FileHandler.save(service.getAllProducts(), DATA_FILE);
            if (showMessage) msg("Data saved to " + DATA_FILE);
        } 
        catch (IOException e) {
            msg("Could not save data: " + e.getMessage());
        }
    }

    private void msg(String s) {
        JOptionPane.showMessageDialog(this, s);
    }
}