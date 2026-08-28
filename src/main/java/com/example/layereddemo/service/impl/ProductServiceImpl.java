package com.example.layereddemo.service.impl;

import com.example.layereddemo.dto.RequestProduct;
import com.example.layereddemo.entity.Product;
import com.example.layereddemo.repository.ProductRepository;
import com.example.layereddemo.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public Product addProduct(RequestProduct requestProduct) {
        Product product = Product.builder()
                .name(requestProduct.getName())
                .price(requestProduct.getPrice())
                .build();

        return productRepository.save(product);
    }
}
