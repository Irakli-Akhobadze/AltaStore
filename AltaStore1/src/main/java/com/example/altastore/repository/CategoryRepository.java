package com.example.altastore.repository;

import com.example.altastore.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByIsActiveTrue();

    boolean existsByParentCategory_CategoryIdAndIsActiveTrue(Long categoryId);

    List<Category> findByParentCategoryIsNullAndIsActiveTrue();
}
