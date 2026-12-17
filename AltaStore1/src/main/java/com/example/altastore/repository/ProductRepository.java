package com.example.altastore.repository;

import com.example.altastore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Product> findLockedByProductId(Long id);


    List<Product> findByIsActiveTrue();

    List<Product> findByProductNameContainingIgnoreCaseAndIsActiveTrue(String name);

    List<Product> findByCategory_CategoryIdAndIsActiveTrue(Long categoryId);
}
