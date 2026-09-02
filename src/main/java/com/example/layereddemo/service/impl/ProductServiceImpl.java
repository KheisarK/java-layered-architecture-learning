package com.example.layereddemo.service.impl;

import com.example.layereddemo.dto.ProductRequestDTO;
import com.example.layereddemo.entity.Product;
import com.example.layereddemo.repository.ProductRepository;
import com.example.layereddemo.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getAllProducts() {
        log.info("PRODUCT - SERVICE | getAllProducts | Mengambil daftar produk dari database");
        List<Product> products = productRepository.findAll();

        if (products.isEmpty()) {
            log.info("PRODUCT - SERVICE | getAllProducts | Daftar produk masih kosong");
        } else {
            log.info("PRODUCT - SERVICE | getAllProducts | Jumlah produk yang ditemukan: {}", products.size());
        }

        return products;
    }

    @Override
    public Product getProductById(Long id) {
        log.info("PRODUCT - SERVICE | getProductById | Mencari produk dengan id={}", id);
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            log.warn("PRODUCT - SERVICE | getProductById | Produk tidak ditemukan, id={}", id);
        } else {
            log.info("PRODUCT - SERVICE | getProductById | Produk ditemukan, id={}", product.getId());
        }

        return product;
    }

    @Override
    public Product addProduct(ProductRequestDTO productRequestDTO) {
        log.info("PRODUCT - SERVICE | addProduct | Memulai proses penambahan produk");
        Product product = Product.builder()
                .name(productRequestDTO.getName())
                .price(productRequestDTO.getPrice())
                .build();

        try {
            log.info("PRODUCT - SERVICE | addProduct | Menyimpan produk ke database");
            Product savedProduct = productRepository.save(product);
            log.info("PRODUCT - SERVICE | addProduct | Produk berhasil ditambahkan, id={}", savedProduct.getId());
            return savedProduct;
        } catch (DataAccessException exception) {
            log.error("PRODUCT - SERVICE | addProduct | Gagal menyimpan produk ke database", exception);
            throw exception;
        }
    }
}
