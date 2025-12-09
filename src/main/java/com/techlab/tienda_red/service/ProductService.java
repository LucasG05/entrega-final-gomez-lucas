package com.techlab.tienda_red.service;

import com.techlab.tienda_red.entity.Product;
import com.techlab.tienda_red.exception.BadRequestException;
import com.techlab.tienda_red.exception.ProductNotFoundException;
import com.techlab.tienda_red.repository.ProductRepository;
import com.techlab.tienda_red.utils.StringUtils;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final StringUtils stringUtils;

    public ProductService(ProductRepository productRepository, StringUtils stringUtils) {
        this.productRepository = productRepository;
        this.stringUtils = stringUtils;
    }

    private void validateProduct(Product p) {
        if (stringUtils.isEmpty(p.getName())) throw new BadRequestException("El nombre no puede estar vacío");
        if (stringUtils.isEmpty(p.getDescription())) throw new BadRequestException("La descripción no puede estar vacía");
        if (p.getPrice() == null || p.getPrice() < 1) throw new BadRequestException("El precio debe ser mayor o igual a 1");
        if (stringUtils.isEmpty(p.getCategory())) throw new BadRequestException("La categoría no puede estar vacía");
    }

    public Product createProduct(Product product){
        validateProduct(product);
        product.setDeleted(false);
        product.setDeletedDate(null);
        Product saved = this.productRepository.save(product);
        log.info("Producto creado con éxito: {}", saved);
        return saved;
    }

    public Product getProductById(Long id){
        Optional<Product> productOptional = this.productRepository.findById(id);
        if (productOptional.isEmpty() || Boolean.TRUE.equals(productOptional.get().getDeleted())){
            throw new ProductNotFoundException(id);
        }
        log.info("Producto recuperado con éxito: {}", productOptional.get());
        return productOptional.get();
    }

    public List<Product> findAllProducts(String name, String category){
        List<Product> products;
        if (!name.isEmpty() && !category.isEmpty()){
            products = this.productRepository.findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndDeletedFalse(name, category);
        } else if (!name.isEmpty()){
            products = this.productRepository.findByNameContainingIgnoreCaseAndDeletedFalse(name);
        } else if (!category.isEmpty()){
            products = this.productRepository.findByCategoryContainingIgnoreCaseAndDeletedFalse(category);
        } else {
            products = this.productRepository.findByDeletedFalse();
        }
        log.info("Productos listados con éxito, total: {}", products.size());
        return products;
    }

    public Product editProductById(Long id, Product dataToEdit){
        Product product = this.getProductById(id);
        if (!stringUtils.isEmpty(dataToEdit.getName())) product.setName(dataToEdit.getName());
        if (!stringUtils.isEmpty(dataToEdit.getDescription())) product.setDescription(dataToEdit.getDescription());
        if (dataToEdit.getPrice() != null) {
            if (dataToEdit.getPrice() < 1) throw new BadRequestException("El precio debe ser mayor o igual a 1");
            product.setPrice(dataToEdit.getPrice());
        }
        if (!stringUtils.isEmpty(dataToEdit.getCategory())) product.setCategory(dataToEdit.getCategory());
        if (dataToEdit.getDeleted() != null) {
            product.setDeleted(dataToEdit.getDeleted());
            product.setDeletedDate(dataToEdit.getDeleted() ? LocalDate.now() : null);
        }
        Product updated = this.productRepository.save(product);
        log.info("Producto editado con éxito: {}", updated);
        return updated;
    }

    public Product deleteProductById(Long id){
        Product product = this.getProductById(id);
        product.setDeleted(true);
        product.setDeletedDate(LocalDate.now());
        Product deleted = this.productRepository.save(product);
        log.info("Producto eliminado con éxito: {}", deleted);
        return deleted;
    }
}
