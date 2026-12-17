package com.example.altastore.controller;

import com.example.altastore.repository.ProductImageRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*;

@Controller
public class ProductImageController {
    private final ProductImageRepository images;

    public ProductImageController(ProductImageRepository images) {
        this.images = images;
    }

    @GetMapping("/product-image/{id}")
    @ResponseBody
    public ResponseEntity<FileSystemResource> image(@PathVariable("id") Long id) {
        var image = images.findFirstByProduct_ProductIdOrderByImageIdAsc(id);
        if (image.isEmpty()) return ResponseEntity.notFound().build();
        String name = image.get().getImageUrl();
        if (!name.matches("[a-f0-9-]{36}\\.(jpg|png)")) return ResponseEntity.notFound().build();
        Path file = Path.of("uploads", name);
        if (!Files.isRegularFile(file)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .contentType(name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
                .body(new FileSystemResource(file));
    }
}
