package com.example.layereddemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequestDTO {

    @NotBlank(message = "Nama produk harus diisi")
    private String name;

    @NotNull(message = "Harga produk dibutuhkan")
    @Positive(message = "Harga produk harus lebih dari 0")
    private Double price;
}
