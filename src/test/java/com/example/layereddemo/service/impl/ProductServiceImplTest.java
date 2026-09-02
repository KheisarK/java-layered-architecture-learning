package com.example.layereddemo.service.impl;

import com.example.layereddemo.dto.ProductRequestDTO;
import com.example.layereddemo.entity.Product;
import com.example.layereddemo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import java.util.List;
import java.util.Optional;

// Static import agar bisa langsung memanggil method tanpa menulis 'Assertions.' atau 'Mockito.'
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // 1. Aktifkan fitur Mockito di JUnit 5
class ProductServiceImplTest {

    // Membuat objek palsu dari interface ProductRepository
    @Mock
    private ProductRepository productRepository;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository);
    }

    @Test
    @DisplayName("Harus mengembalikan daftar seluruh produk ketika data tersedia")
    void getAllProducts_Success_ReturnsList() {

        // 1. ARRANGE
        Product p1 = Product.builder()
                .id(1L)
                .name("Mouse")
                .price(50000.0)
                .build();

        Product p2 = Product.builder()
                .id(2L)
                .name("Keyboard")
                .price(150000.0)
                .build();

        List<Product> dummyList = List.of(p1, p2);

        // Ajari mock repo: kalau findAll() dipanggil, kembalikan dummyList
        when(productRepository.findAll())
                .thenReturn(dummyList);

        // 2. ACT
        List<Product> result = productService.getAllProducts();

        // 3. ASSERT & VERIFY
        assertNotNull(result);
        assertEquals(2, result.size());                    // Pastikan jumlahnya 2
        assertEquals("Mouse", result.get(0).getName());    // Cek item pertama
        assertEquals("Keyboard", result.get(1).getName()); // Cek item kedua

        verify(productRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Harus mengembalikan list kosong ketika tidak ada produk di database")
    void getAllProducts_EmptyList() {

        // 1. ARRANGE
        // Ajari mock: kembalikan list kosong List.of() atau Collections.emptyList()
        when(productRepository.findAll()).thenReturn(List.of());

        // 2. ACT
        List<Product> result = productService.getAllProducts();

        // 3. ASSERT & VERIFY
        assertNotNull(result);
        assertTrue(result.isEmpty());    // Pastikan list-nya kosong
        assertEquals(0, result.size());  // Ukurannya 0

        verify(productRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Harus mengembalikan produk ketika ID ditemukan di database")
    void getProductById_Success() {
        // 1. ARRANGE / GIVEN (Mempersiapkan data dan aturan simulasi)
        Long targetId = 1L;

        // Buat objek produk contoh yang seolah-olah sudah ada di database
        Product dummyProduct = Product.builder()
                .id(targetId)
                .name("Keyboard Mechanical")
                .price(150000.0)
                .build();

        // Ajari mock: repo apa yang harus dijawab
        // "Kalau method findById dipanggil dengan angka 1L, jawab dengan dummyProduct ini!"
        when(productRepository.findById(targetId))
                .thenReturn(Optional.of(dummyProduct));

        // 2. ACT / WHEN (Menjalankan method yang mau diuji)
        // Di sini ProductServiceImpl asli bekerja memanggil repo palsu
        Product result = productService.getProductById(targetId);

        // 3. ASSERT & VERIFY / THEN (Memeriksa kenyataan vs harapan)
        // Cek 1: Pastikan hasilnya tidak null (ada isinya)
        assertNotNull(result);

        // Cek 2: Pastikan nilai ID dan namanya sesuai dengan dummy yang kita siapkan
        assertEquals(targetId, result.getId());
        assertEquals("Keyboard Mechanical", result.getName());
        assertEquals(150000.0, result.getPrice());

        // Cek 3: Pastikan Service benar-benar memanggil findById(1L) tepat 1 kali
        verify(productRepository, times(1)).findById(targetId);
    }

    @Test
    @DisplayName("Harus mengembalikan null ketika ID tidak ditemukan di database")
    void getProductById_NotFound() {
        // 1. ARRANGE
        Long targetId = 999L;
        // Ajari mock: kalau dicari 999L, jawab kardus kosong
        when(productRepository.findById(targetId))
                .thenReturn(Optional.empty());

        // 2. ACT
        Product result = productService.getProductById(targetId);

        // 3. ASSERT & VERIFY
        assertNull(result); // Pastikan hasilnya null
        verify(productRepository, times(1)).findById(targetId);
    }

    @Test
    @DisplayName("Harus berhasil menyimpan produk dan mengembalikan data produk dengan ID")
    void addProduct_Success() {

        // 1. ARRANGE
        // Data input dari user (DTO belum punya ID)
        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Monitor Gaming");
        requestDTO.setPrice(2500000.0);

        // Data output tiruan yang seolah-olah sudah diberi ID oleh database
        Product savedProduct = Product.builder()
                .id(1L)
                .name("Monitor Gaming")
                .price(2500000.0)
                .build();

        // Ajari mock: "Kalau dipanggil save dengan Product apa pun, kembalikan savedProduct"
        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        // 2. ACT
        Product result = productService.addProduct(requestDTO);

        // 3. ASSERT & VERIFY
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Monitor Gaming", result.getName());
        assertEquals(2500000.0, result.getPrice());

        // Pastikan repo.save() dipanggil tepat 1 kali
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Harus melempar DataAccessException ketika database gagal menyimpan produk")
    void addProduct_DatabaseError_ThrowsException() {

        // 1. ARRANGE
        ProductRequestDTO requestDTO = new ProductRequestDTO();
        requestDTO.setName("Monitor Rusak");
        requestDTO.setPrice(1000000.0);

        // Ajari mock: "Kalau save dipanggil, JANGAN return data, tapi LEMPAR ERROR!"
        // Kita pakai subclass tiruan seperti DataAccessResourceFailureException
        when(productRepository.save(any(Product.class)))
                .thenThrow(new org.springframework.dao.DataAccessResourceFailureException("Koneksi DB Terputus"));

        // 2 & 3. ACT & ASSERT (Digabung pakai assertThrows)
        // JUnit memantau baris di dalam lambda () -> ...
        // Test LULUS jika method benar-benar memuntahkan DataAccessException
        assertThrows(DataAccessException.class, () -> {
            productService.addProduct(requestDTO);
        });

        // Pastikan repo memang sempat dipanggil sebelum meledak
        verify(productRepository, times(1)).save(any(Product.class));
    }
}