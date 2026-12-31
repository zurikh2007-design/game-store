package store;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// DAO = the only place that runs SQL for products
@Repository
public class ProductDao {
    private final JdbcTemplate db;
    private final RowMapper<Product> map = new DataClassRowMapper<>(Product.class);
    public ProductDao(JdbcTemplate db) { this.db = db; }

    List<Product> search(Integer cat, Double minPrice, Double maxPrice, String subCategory) {
        String sql = "SELECT * FROM products WHERE 1=1";
        List<Object> args = new ArrayList<>();
        if (cat != null) { sql += " AND category_id = ?"; args.add(cat); }
        if (minPrice != null) { sql += " AND price >= ?"; args.add(minPrice); }
        if (maxPrice != null) { sql += " AND price <= ?"; args.add(maxPrice); }
        if (subCategory != null) { sql += " AND sub_category = ?"; args.add(subCategory); }
        return db.query(sql, map, args.toArray());
    }
    Product get(int id) {
        return db.query("SELECT * FROM products WHERE product_id=?", map, id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Transactional
    Product create(Product p) {
        db.update("INSERT INTO products (name,price,category_id,description,sub_category,stock,image_url,featured) VALUES (?,?,?,?,?,?,?,?)",
            p.name(), p.price(), p.categoryId(), p.description(), p.subCategory(), p.stock(), p.imageUrl(), p.featured());
        return get(db.queryForObject("SELECT LAST_INSERT_ID()", Integer.class));
    }
    void update(int id, Product p) {
        db.update("UPDATE products SET name=?, price=?, category_id=?, description=?, sub_category=?, stock=?, image_url=?, featured=? WHERE product_id=?",
            p.name(), p.price(), p.categoryId(), p.description(), p.subCategory(),
            p.stock(), p.imageUrl(), p.featured(), id);
    }
    void delete(int id) { db.update("DELETE FROM products WHERE product_id=?", id); }
}