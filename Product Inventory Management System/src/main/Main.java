package main;

import javax.swing.SwingUtilities;
import ui.ProductManagementGUI;

public class Main {
	public static void main(String[]args) {
		SwingUtilities.invokeLater(ProductManagementGUI::new);
	}
}