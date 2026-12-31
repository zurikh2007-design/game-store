package store;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Uses your practice database. @Transactional undoes each test's changes afterward.
@SpringBootTest
@Transactional
class ProductDaoTest {

    @Autowired
    ProductDao dao;

    @Test
    void minPriceOnlyReturnsProductsAtOrAboveIt() {
        assertThat(dao.search(null, 30.0, null, null))
            .isNotEmpty()
            .allMatch(p -> p.price() >= 30.0);
    }

    @Test
    void subCategoryWorksOnItsOwn() {
        assertThat(dao.search(null, null, null, "Red"))
            .isNotEmpty()
            .allMatch(p -> p.subCategory().equalsIgnoreCase("Red"));
    }

    @Test
    void updateChangesTheProductWithoutAddingOne() {
        int before = dao.search(null, null, null, null).size();
        Product old = dao.get(1);

        dao.update(1, new Product(1, old.name(), 12.00, old.categoryId(), old.description(),
            old.subCategory(), old.stock(), old.imageUrl(), old.featured()));

        assertThat(dao.search(null, null, null, null)).hasSize(before);
        assertThat(dao.get(1).price()).isEqualTo(12.00);
    }
}
