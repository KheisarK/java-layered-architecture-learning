package com.example.layereddemo.controller;

import com.example.layereddemo.dto.ProductRequestDTO;
import com.example.layereddemo.entity.Product;
import com.example.layereddemo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    // Spring memberikan object ProductService melalui constructor ini.
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Menerima GET /products dari Postman.
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Menerima GET /products/{id}, contoh: /products/1.
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Menerima JSON dari Postman lalu meneruskannya ke Service.
    @PostMapping
    public Product addProduct(@Valid @RequestBody ProductRequestDTO productRequestDTO) {
        return productService.addProduct(productRequestDTO);
    }
}
