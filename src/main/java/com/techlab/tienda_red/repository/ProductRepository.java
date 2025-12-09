package com.techlab.tienda_red.repository;

import com.techlab.tienda_red.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByDeletedFalse();

    List<Product> findByNameContainingIgnoreCaseAndDeletedFalse(String name);

    List<Product> findByCategoryContainingIgnoreCaseAndDeletedFalse(String category);

    List<Product> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndDeletedFalse(String name, String category);
}
