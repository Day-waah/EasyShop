package com.smartcart.checkout.service.impl;

import com.smartcart.checkout.dto.ProductDto;
import com.smartcart.checkout.exception.ResourceNotFoundException;
import com.smartcart.checkout.model.Product;
import com.smartcart.checkout.repository.ProductRepository;
import com.smartcart.checkout.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Page<ProductDto> getAllProducts(String category, String query, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products;
        
        boolean hasCategory = category != null && !category.trim().isEmpty();
        boolean hasQuery = query != null && !query.trim().isEmpty();

        if (hasCategory && hasQuery) {
            products = productRepository.searchByCategoryAndQuery(category, query, pageable);
        } else if (hasCategory) {
            products = productRepository.findByCategoryIgnoreCase(category, pageable);
        } else if (hasQuery) {
            products = productRepository.searchProducts(query, pageable);
        } else {
            products = productRepository.findAll(pageable);
        }

        return products.map(this::convertToDto);
    }

    @Override
    public ProductDto getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        return convertToDto(product);
    }

    @Override
    public ProductDto getProductByBarcode(String barcode) {
        Product product = productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with barcode: " + barcode));
        return convertToDto(product);
    }

    @Override
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        Product product = Product.builder()
                .name(productDto.getName())
                .description(productDto.getDescription())
                .price(productDto.getPrice())
                .barcode(productDto.getBarcode())
                .weightGrams(productDto.getWeightGrams())
                .imageUrl(productDto.getImageUrl())
                .category(productDto.getCategory())
                .stockQuantity(productDto.getStockQuantity())
                .build();

        return convertToDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDto updateProduct(UUID id, ProductDto productDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setBarcode(productDto.getBarcode());
        product.setWeightGrams(productDto.getWeightGrams());
        product.setImageUrl(productDto.getImageUrl());
        product.setCategory(productDto.getCategory());
        product.setStockQuantity(productDto.getStockQuantity());

        return convertToDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        productRepository.delete(product);
    }

    @Override
    public List<ProductDto> searchVoiceProducts(String command) {
        // Simple full text/like search similar to Deno edge function
        List<Product> products = productRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(command, command);
        // Limit to 5 elements
        return products.stream()
                .limit(5)
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private ProductDto convertToDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .barcode(product.getBarcode())
                .weightGrams(product.getWeightGrams())
                .imageUrl(product.getImageUrl())
                .category(product.getCategory())
                .stockQuantity(product.getStockQuantity())
                .build();
    }
}
