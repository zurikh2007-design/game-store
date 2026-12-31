package store;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @CrossOrigin @RequestMapping("/categories")
public class CategoriesController {
    private final JdbcTemplate db;
    private final AuthController auth;
    private final RowMapper<Category> map = new DataClassRowMapper<>(Category.class);
    public CategoriesController(JdbcTemplate db, AuthController auth) { this.db = db; this.auth = auth; }

    @GetMapping
    public List<Category> all() { return db.query("SELECT * FROM categories", map); }

    @GetMapping("/{id}")
    public Category get(@PathVariable int id) {
        return db.query("SELECT * FROM categories WHERE category_id=?", map, id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
    public Category add(@RequestBody Category c, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        db.update("INSERT INTO categories (name,description) VALUES (?,?)", c.name(), c.description());
        return get(db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class));
    }
    @PutMapping("/{id}")
    public void update(@PathVariable int id, @RequestBody Category c, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        db.update("UPDATE categories SET name=?, description=? WHERE category_id=?", c.name(), c.description(), id);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        db.update("DELETE FROM categories WHERE category_id=?", id);
    }
}
