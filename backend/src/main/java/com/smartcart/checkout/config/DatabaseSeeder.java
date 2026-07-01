package com.smartcart.checkout.config;

import com.smartcart.checkout.model.Product;
import com.smartcart.checkout.model.Role;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.repository.ProductRepository;
import com.smartcart.checkout.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedProducts();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            // Seed Admin User
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@smartcart.com")
                    .password(passwordEncoder.encode("password"))
                    .role(Role.ADMIN)
                    .phone("+123456789")
                    .build();
            userRepository.save(admin);

            // Seed Customer User
            User customer = User.builder()
                    .name("John Doe")
                    .email("customer@smartcart.com")
                    .password(passwordEncoder.encode("password"))
                    .role(Role.CUSTOMER)
                    .phone("+987654321")
                    .build();
            userRepository.save(customer);

            System.out.println("Default users seeded: admin@smartcart.com / customer@smartcart.com (password: password)");
        }
    }

    private void seedProducts() {
        if (productRepository.count() == 0) {
            List<Product> products = List.of(
                Product.builder()
                    .name("Fresh Milk")
                    .description("Farm fresh pasteurized milk (500ml)")
                    .price(new BigDecimal("55.00"))
                    .barcode("1234567890123")
                    .weightGrams(500)
                    .category("Dairy")
                    .stockQuantity(100)
                    .imageUrl("https://images.unsplash.com/photo-1550583724-b2692b85b150?w=400")
                    .build(),
                Product.builder()
                    .name("Sandwich Bread")
                    .description("Freshly baked white sandwich bread (400g)")
                    .price(new BigDecimal("45.00"))
                    .barcode("2345678901234")
                    .weightGrams(400)
                    .category("Bakery")
                    .stockQuantity(50)
                    .imageUrl("https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400")
                    .build(),
                Product.builder()
                    .name("Amul Salted Butter")
                    .description("Classic Amul salted butter (200g)")
                    .price(new BigDecimal("120.00"))
                    .barcode("3456789012345")
                    .weightGrams(200)
                    .category("Dairy")
                    .stockQuantity(60)
                    .imageUrl("https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=400")
                    .build(),
                Product.builder()
                    .name("Potato Chips")
                    .description("Crispy salted potato chips (50g)")
                    .price(new BigDecimal("20.00"))
                    .barcode("4567890123456")
                    .weightGrams(50)
                    .category("Snacks")
                    .stockQuantity(80)
                    .imageUrl("https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400")
                    .build(),
                Product.builder()
                    .name("Bourbon Chocolate Biscuits")
                    .description("Classic chocolate cream bourbon biscuits (100g)")
                    .price(new BigDecimal("10.00"))
                    .barcode("5678901234567")
                    .weightGrams(100)
                    .category("Snacks")
                    .stockQuantity(70)
                    .imageUrl("https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400")
                    .build(),
                Product.builder()
                    .name("Premium Basmati Rice")
                    .description("Aged premium long-grain basmati rice (5kg)")
                    .price(new BigDecimal("499.00"))
                    .barcode("6789012345678")
                    .weightGrams(5000)
                    .category("Grocery")
                    .stockQuantity(120)
                    .imageUrl("https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400")
                    .build(),
                Product.builder()
                    .name("Mustard Cooking Oil")
                    .description("Cold-pressed mustard cooking oil (5L)")
                    .price(new BigDecimal("899.00"))
                    .barcode("7890123456789")
                    .weightGrams(5000)
                    .category("Grocery")
                    .stockQuantity(30)
                    .imageUrl("https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400")
                    .build(),
                Product.builder()
                    .name("Fresh Apples")
                    .description("Crisp and sweet fresh apples (1kg)")
                    .price(new BigDecimal("180.00"))
                    .barcode("8901234567890")
                    .weightGrams(1000)
                    .category("Fruits")
                    .stockQuantity(90)
                    .imageUrl("https://images.unsplash.com/photo-1560806887-1e4cd0b6fc6c?w=400")
                    .build(),
                Product.builder()
                    .name("Red Onions")
                    .description("Fresh red onions (1kg)")
                    .price(new BigDecimal("60.00"))
                    .barcode("9012345678901")
                    .weightGrams(1000)
                    .category("Vegetables")
                    .stockQuantity(40)
                    .imageUrl("https://images.unsplash.com/photo-1518977956812-cd3dbadaaf31?w=400")
                    .build(),
                Product.builder()
                    .name("Organic Tomatoes")
                    .description("Fresh farm organic tomatoes (1kg)")
                    .price(new BigDecimal("80.00"))
                    .barcode("0123456789012")
                    .weightGrams(1000)
                    .category("Vegetables")
                    .stockQuantity(110)
                    .imageUrl("https://images.unsplash.com/photo-1561136594-7f68413baa99?w=400")
                    .build()
            );

            productRepository.saveAll(products);
            System.out.println("Default products seeded successfully.");
        }
    }
}
