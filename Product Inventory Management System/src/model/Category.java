package model;

public class Category {
	private final String name;
	public Category(String name) {
		this.name=name.trim();
	}
	
	public String getName() {
		return name;
	}
	
	@Override
	public String toString() {
		return name;
	}
	
	@Override
	public boolean equals(Object o) {
		if(!(o instanceof Category)) return false;
		return ((Category) o).name.equalsIgnoreCase(name);
	}
	
	@Override
	public int hashCode() {
		return name.toLowerCase().hashCode();
	}
}
