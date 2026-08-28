package com.example.layereddemo.service;

import com.example.layereddemo.dto.RequestProduct;
import com.example.layereddemo.entity.Product;

import java.util.List;

public interface ProductService {

    List<Product> getAllProducts();

    Product getProductById(Long id);

    Product addProduct(RequestProduct requestProduct);
}
