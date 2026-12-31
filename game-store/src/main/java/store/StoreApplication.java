package store;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// The whole backend. The browser sends a request, Spring picks the method
// whose annotation matches the URL, and the return value is sent back as JSON.
@SpringBootApplication
@RestController
@CrossOrigin
public class StoreApplication {

    // MODELS: the shape of the data
    record Game(int id, String title, String platform, double price, int stock) {}
    record Login(String username, String password) {}
    record CartLine(Game game, int quantity, double lineTotal) {}
    record Cart(List<CartLine> items, double total) {}

    // DATA: lives in MySQL. JdbcTemplate runs our SQL; each ? is filled in safely.
    private final JdbcTemplate db;
    private final Map<String, String> tokens = new ConcurrentHashMap<>(); // token -> username

    public StoreApplication(JdbcTemplate db) {
        this.db = db;
    }

    // Turns one database row into a Game
    private static final RowMapper<Game> GAME = (rs, n) -> new Game(rs.getInt("id"),
        rs.getString("title"), rs.getString("platform"), rs.getDouble("price"), rs.getInt("stock"));

    public static void main(String[] args) {
        SpringApplication.run(StoreApplication.class, args);
    }

    // SEARCH: GET /games?platform=PC&maxPrice=30&q=star  (every filter is optional)
    @GetMapping("/games")
    public List<Game> search(@RequestParam(required = false) String platform,
                             @RequestParam(required = false) Double maxPrice,
                             @RequestParam(required = false) String q) {
        String sql = "SELECT * FROM games WHERE 1=1";
        List<Object> args = new ArrayList<>();
        if (platform != null) { sql += " AND platform = ?"; args.add(platform); }
        if (maxPrice != null) { sql += " AND price < ?"; args.add(BigDecimal.valueOf(maxPrice)); }
        if (q != null) { sql += " AND title LIKE ?"; args.add("%" + q + "%"); }
        return db.query(sql + " ORDER BY id", GAME, args.toArray());
    }

    // LOGIN: check the password, then hand back a token that proves who you are
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Login login) {
        List<String> found = db.queryForList(
            "SELECT password FROM users WHERE username = ?", String.class, login.username());
        if (found.isEmpty() || !found.get(0).equals(login.password()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        String token = UUID.randomUUID().toString();
        tokens.put(token, login.username());
        return Map.of("token", token, "username", login.username());
    }

    // Turns the "Authorization: Bearer <token>" header back into a username
    private String userFrom(String header) {
        String user = header == null ? null : tokens.get(header.replace("Bearer ", ""));
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return user;
    }

    private Cart build(String user) {
        List<CartLine> lines = new ArrayList<>();
        double total = 0;
        db.query("SELECT g.*, c.quantity FROM cart c JOIN games g ON g.id = c.game_id WHERE c.username = ?",
            rs -> {
                Game g = GAME.mapRow(rs, 0);
                int quantity = rs.getInt("quantity");
                lines.add(new CartLine(g, quantity, g.price() * quantity));
            }, user);
        for (CartLine line : lines) total += line.game().price();
        return new Cart(lines, total);
    }

    @GetMapping("/cart")
    public Cart cart(@RequestHeader(value = "Authorization", required = false) String auth) {
        return build(userFrom(auth));
    }

    @PostMapping("/cart/{id}")
    public Cart add(@PathVariable int id,
                    @RequestHeader(value = "Authorization", required = false) String auth) {
        String user = userFrom(auth);
        if (db.queryForObject("SELECT COUNT(*) FROM games WHERE id = ?", Integer.class, id) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        db.update("INSERT INTO cart VALUES (?, ?, 1) ON DUPLICATE KEY UPDATE quantity = quantity + 1", user, id);
        return build(user);
    }

    @DeleteMapping("/cart")
    public Cart clear(@RequestHeader(value = "Authorization", required = false) String auth) {
        String user = userFrom(auth);
        db.update("DELETE FROM cart WHERE username = ?", user);
        return build(user);
    }

    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestHeader(value = "Authorization", required = false) String auth) {
        String user = userFrom(auth);
        Cart cart = build(user);
        if (cart.items().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        db.update("INSERT INTO orders (username, total) VALUES (?, ?)", user, cart.total());
        Integer orderId = db.queryForObject(
            "SELECT MAX(id) FROM orders WHERE username = ?", Integer.class, user);
        return Map.of("orderId", orderId, "total", cart.total());
    }
}
