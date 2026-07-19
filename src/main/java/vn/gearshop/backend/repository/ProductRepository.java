package vn.gearshop.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.gearshop.backend.entity.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    List<Product> findByCategoryNameContainingIgnoreCase(String categoryName);

    List<Product> findByCategoryNameContainingIgnoreCaseAndNameContainingIgnoreCase(
            String categoryName,
            String keyword
    );
}