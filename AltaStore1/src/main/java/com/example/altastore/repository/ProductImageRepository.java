package com.example.altastore.repository;

import com.example.altastore.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    Optional<ProductImage> findFirstByProduct_ProductIdOrderByImageIdAsc(Long productId);
}
