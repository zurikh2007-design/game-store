package store;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Register, log in, and check who is calling
@RestController @CrossOrigin
public class AuthController {
    private final JdbcTemplate db;
    private final Map<String, Integer> tokens = new ConcurrentHashMap<>(); // token -> user id
    public AuthController(JdbcTemplate db) { this.db = db; }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public void register(@RequestBody Credentials c) {
        if (c.username() == null || c.password() == null || !c.password().equals(c.confirmPassword())
                || db.queryForObject("SELECT COUNT(*) FROM users WHERE username=?", Integer.class, c.username()) > 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        db.update("INSERT INTO users (username,password,role) VALUES (?,?,?)",
            c.username(), c.password(), "ADMIN".equals(c.role()) ? "ADMIN" : "USER");
        db.update("INSERT INTO profiles (user_id) VALUES (LAST_INSERT_ID())");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Credentials c) {
        var found = db.queryForList("SELECT * FROM users WHERE username=?", c.username());
        if (found.isEmpty() || !found.get(0).get("password").equals(c.password()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var u = found.get(0);
        String token = UUID.randomUUID().toString();
        tokens.put(token, (Integer) u.get("user_id"));
        return Map.of("token", token, "user", Map.of("id", u.get("user_id"), "username", u.get("username"),
            "authorities", List.of(Map.of("name", "ROLE_" + u.get("role")))));
    }

    int userId(String header) {
        Integer id = header == null ? null : tokens.get(header.replace("Bearer ", ""));
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return id;
    }
    void requireAdmin(String header) {
        String role = db.queryForObject("SELECT role FROM users WHERE user_id=?", String.class, userId(header));
        if (!"ADMIN".equals(role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    
}
