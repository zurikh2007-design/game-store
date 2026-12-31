package store;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @CrossOrigin @RequestMapping("/products")
public class ProductsController {
    private final ProductDao dao;
    private final AuthController auth;
    public ProductsController(ProductDao dao, AuthController auth) { this.dao = dao; this.auth = auth; }

          @GetMapping
    public List<Product> search(@RequestParam(required=false) Integer cat, @RequestParam(required=false) Double minPrice,
            @RequestParam(required=false) Double maxPrice, @RequestParam(required=false) String subCategory) {
        return dao.search(cat, minPrice, maxPrice, subCategory);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable int id) {
        return dao.get(id);
    }
    
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Product add(@RequestBody Product p, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        return dao.create(p);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable int id, @RequestBody Product p, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        dao.update(id, p);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id, @RequestHeader(value="Authorization", required=false) String h) {
        auth.requireAdmin(h);
        dao.delete(id);
    }
}
    

