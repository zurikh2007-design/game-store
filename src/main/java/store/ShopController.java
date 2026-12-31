package store;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Cart, profile and checkout: everything that belongs to the logged-in user
@RestController @CrossOrigin
public class ShopController {
    private final JdbcTemplate db;
    private final AuthController auth;
    private final ProductDao products;
    public ShopController(JdbcTemplate db, AuthController auth, ProductDao products) {
        this.db = db; this.auth = auth; this.products = products;
    }
    private Cart build(int user) {
        Map<Integer, CartItem> items = new LinkedHashMap<>();
        double total = 0;
        for (var row : db.queryForList("SELECT product_id, quantity FROM shopping_cart WHERE user_id=?", user)) {
            Product p = products.get((Integer) row.get("product_id"));
            int q = (Integer) row.get("quantity");
            items.put(p.productId(), new CartItem(p, q, 0, p.price() * q));
            total += p.price() * q;
        }
        return new Cart(items, Math.round(total * 100) / 100.0);
    }
    @GetMapping("/cart")
    public Cart cart(@RequestHeader(value="Authorization", required=false) String h) { return build(auth.userId(h)); }

    @PostMapping("/cart/products/{id}")
    public Cart add(@PathVariable int id, @RequestHeader(value="Authorization", required=false) String h) {
        int user = auth.userId(h);
        products.get(id);
        db.update("INSERT INTO shopping_cart VALUES (?,?,1) ON DUPLICATE KEY UPDATE quantity=quantity+1", user, id);
        return build(user);
    }
    @PutMapping("/cart/products/{id}")
    public Cart change(@PathVariable int id, @RequestBody Quantity body, @RequestHeader(value="Authorization", required=false) String h) {
        int user = auth.userId(h);
        if (body.quantity() < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        db.update("UPDATE shopping_cart SET quantity=? WHERE user_id=? AND product_id=?", body.quantity(), user, id);
        return build(user);
    }
    @DeleteMapping("/cart")
    public Cart clear(@RequestHeader(value="Authorization", required=false) String h) {
        int user = auth.userId(h);
        db.update("DELETE FROM shopping_cart WHERE user_id=?", user);
        return build(user);
    }
    @GetMapping("/profile")
    public Profile profile(@RequestHeader(value="Authorization", required=false) String h) {
        return db.queryForObject("SELECT * FROM profiles WHERE user_id=?", new DataClassRowMapper<>(Profile.class), auth.userId(h));
    }
    @PutMapping("/profile")
    public Profile save(@RequestBody Profile p, @RequestHeader(value="Authorization", required=false) String h) {
        db.update("UPDATE profiles SET first_name=?,last_name=?,phone=?,email=?,address=?,city=?,state=?,zip=? WHERE user_id=?",
            p.firstName(), p.lastName(), p.phone(), p.email(), p.address(), p.city(), p.state(), p.zip(), auth.userId(h));
        return profile(h);
    }
    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public Map<String, Object> checkout(@RequestHeader(value="Authorization", required=false) String h) {
        int user = auth.userId(h);
        Cart cart = build(user);
        if (cart.items().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        db.update("INSERT INTO orders (user_id,address,city,state,zip) SELECT user_id,address,city,state,zip FROM profiles WHERE user_id=?", user);
        int order = db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
        for (CartItem i : cart.items().values())
            db.update("INSERT INTO order_line_items (order_id,product_id,sales_price,quantity) VALUES (?,?,?,?)",
                order, i.product().productId(), i.product().price(), i.quantity());
        db.update("DELETE FROM shopping_cart WHERE user_id=?", user);
        return Map.of("orderId", order, "total", cart.total());
    }
}
