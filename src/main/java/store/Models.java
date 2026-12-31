package store;
import java.util.Map;
record Category(int categoryId, String name, String description) {}
record Product(int productId, String name, double price, int categoryId, String description,
               String subCategory, int stock, String imageUrl, boolean featured) {}
record CartItem(Product product, int quantity, double discountPercent, double lineTotal) {}
record Cart(Map<Integer, CartItem> items, double total) {}
record Profile(String firstName, String lastName, String phone, String email,
               String address, String city, String state, String zip) {}
record Credentials(String username, String password, String confirmPassword, String role) {}
record Quantity(int quantity) {}
