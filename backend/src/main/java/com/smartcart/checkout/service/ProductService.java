package com.smartcart.checkout.service;

import com.smartcart.checkout.dto.ProductDto;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    Page<ProductDto> getAllProducts(String category, String query, int page, int size, String sortBy, String sortDir);
    ProductDto getProductById(UUID id);
    ProductDto getProductByBarcode(String barcode);
    ProductDto createProduct(ProductDto productDto);
    ProductDto updateProduct(UUID id, ProductDto productDto);
    void deleteProduct(UUID id);
    List<ProductDto> searchVoiceProducts(String command);
}
