package com.techlab.tienda_red.controller;

import com.techlab.tienda_red.entity.Product;
import com.techlab.tienda_red.service.ProductService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public Map<String, Object> createProduct(@RequestBody Product product){
        Product saved = this.productService.createProduct(product);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Producto creado con éxito");
        response.put("product", saved);
        return response;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getProductById(@PathVariable Long id){
        Product product = this.productService.getProductById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Producto encontrado");
        response.put("product", product);
        return response;
    }

    @GetMapping
    public Map<String, Object> getAllProducts(
            @RequestParam(required = false, defaultValue = "") String name,
            @RequestParam(required = false, defaultValue = "") String category){
        List<Product> products = this.productService.findAllProducts(name, category);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Productos listados con éxito");
        response.put("products", products);
        return response;
    }

    @PutMapping("/{id}")
    public Map<String, Object> editProductById(@PathVariable Long id, @RequestBody Product dataToEdit){
        Product updated = this.productService.editProductById(id, dataToEdit);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Producto actualizado con éxito");
        response.put("product", updated);
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteProductById(@PathVariable Long id){
        Product deleted = this.productService.deleteProductById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Producto eliminado con éxito");
        response.put("product", deleted);
        return response;
    }
}
