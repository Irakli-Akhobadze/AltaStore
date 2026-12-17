package com.example.altastore.controller;
import com.example.altastore.entity.*;
import com.example.altastore.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.UUID;
import java.io.IOException;
import javax.imageio.ImageIO;

@Controller
public class AdminController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductImageRepository images;
    public AdminController(ProductRepository products, CategoryRepository categories, BrandRepository brands, ProductImageRepository images) {
        this.products = products; this.categories = categories; this.brands = brands;
        this.images = images;
    }
    @GetMapping({"/admin", "/admin/", "/admin/products"})
    public String index(@RequestParam(defaultValue = "1") int page, Model model) {
        com.example.altastore.service.ProductPages.addToModel(products.findByIsActiveTrue(), page, model);
        model.addAttribute("categories", categories.findByIsActiveTrue());
        return "admin";
    }
    @PostMapping("/admin/categories")
    public String category(@RequestParam String name, @RequestParam(required=false) Long parentId, RedirectAttributes flash) {
        if (name.isBlank() || name.length()>100) { flash.addFlashAttribute("error","Invalid category name"); return "redirect:/admin"; }
        Category c = new Category(); c.setCategoryName(name.trim());
        c.setIsActive(true);
        if (parentId != null) c.setParentCategory(categories.findById(parentId).orElseThrow());
        categories.saveAndFlush(c);
        flash.addFlashAttribute("success", "კატეგორია დამატებულია");
        return "redirect:/admin";
    }
    @GetMapping("/admin/categories/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        Category category = categories.findById(id).orElseThrow();
        model.addAttribute("category", category);
        model.addAttribute("parents", categories.findByIsActiveTrue().stream()
                .filter(parent -> !invalidParent(parent, id)).toList());
        return "admin-category";
    }

    private boolean invalidParent(Category parent, Long id) {
        java.util.Set<Long> visited = new java.util.HashSet<>();
        while (parent != null) {
            if (parent.getCategoryId().equals(id) || !visited.add(parent.getCategoryId())) {
                return true;
            }
            parent = parent.getParentCategory();
        }
        return false;
    }

    @PostMapping("/admin/categories/{id}/edit")
    public String updateCategory(@PathVariable Long id, @RequestParam String name,
            @RequestParam(required = false) Long parentId, RedirectAttributes flash) {
        Category category = categories.findById(id).orElseThrow();
        Category parent = parentId == null ? null : categories.findById(parentId).orElse(null);
        if (name.isBlank() || name.length() > 100 ||
                (parentId != null && (parent == null || !Boolean.TRUE.equals(parent.getIsActive())
                        || invalidParent(parent, id)))) {
            flash.addFlashAttribute("error", "კატეგორიის მონაცემები არასწორია");
            return "redirect:/admin/categories/" + id + "/edit";
        }
        category.setCategoryName(name.trim());
        category.setParentCategory(parent);
        categories.saveAndFlush(category);
        flash.addFlashAttribute("success", "კატეგორია განახლებულია");
        return "redirect:/admin";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes flash) {
        Category category = categories.findById(id).orElseThrow();
        if (categories.existsByParentCategory_CategoryIdAndIsActiveTrue(id)
                || !products.findByCategory_CategoryIdAndIsActiveTrue(id).isEmpty()) {
            flash.addFlashAttribute("error", "ჯერ გადაიტანეთ ან წაშალეთ პროდუქტები და ქვეკატეგორიები");
            return "redirect:/admin";
        }
        category.setIsActive(false);
        categories.saveAndFlush(category);
        flash.addFlashAttribute("success", "კატეგორია წაშლილია");
        return "redirect:/admin";
    }

    @GetMapping("/admin/products/new")
    public String create(Model model) { return form(new Product(), model); }
    @GetMapping("/admin/products/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        return form(products.findById(id).orElseThrow(), model);
    }
    private String form(Product product, Model model) {
        model.addAttribute("product", product);
        model.addAttribute("categoryOptions", com.example.altastore.service.CategoryBuilder.buildOptions(categories.findByIsActiveTrue()));
        model.addAttribute("categories", categories.findByIsActiveTrue());
        model.addAttribute("brands", brands.findAll());
        return "admin-product";
    }
    @PostMapping("/admin/products/save")
    public String save(@RequestParam(required=false) Long productId,
        @RequestParam String productName, @RequestParam String sku, @RequestParam BigDecimal currentPrice,
        @RequestParam Integer stockQuantity, @RequestParam Long categoryId, @RequestParam(required=false) Long brandId,
        @RequestParam(defaultValue="") String description, @RequestParam("photo") MultipartFile photo, RedirectAttributes flash) {
        if (productName.isBlank() || productName.length()>150 || sku.isBlank() || sku.length()>60 ||
            currentPrice.signum()<0 || currentPrice.scale()>2 || currentPrice.precision()-currentPrice.scale()>10 ||
            stockQuantity<0 || description.length()>1500) {
            flash.addFlashAttribute("error","Invalid product values"); return "redirect:/admin";
        }
        for (Product existing : products.findAll()) {
            if (existing.getSku().equalsIgnoreCase(sku) && !existing.getProductId().equals(productId)) {
                flash.addFlashAttribute("error","SKU already exists"); return "redirect:/admin";
            }
        }
        Product p = productId == null ? new Product() : products.findById(productId).orElseThrow();
        p.setIsActive(true);
        p.setProductName(productName); p.setSku(sku); p.setCurrentPrice(currentPrice);
        p.setStockQuantity(stockQuantity); p.setDescription(description);
        p.setCategory(categories.findById(categoryId).orElseThrow());
        p.setBrand(brandId == null ? null : brands.findById(brandId).orElseThrow());
        // Validate and save the optional photo before updating the product.
        String fileName = null;
        if (!photo.isEmpty()) {
            try {
                if (photo.getSize() > 1024 * 1024) throw new IOException("Photo too large");
                var picture = ImageIO.read(photo.getInputStream());
                if (picture == null) throw new IOException("Invalid image");
                Files.createDirectories(Path.of("uploads"));
                fileName = UUID.randomUUID() + ".png";
                ImageIO.write(picture, "png", Path.of("uploads", fileName).toFile());
            } catch (IOException ex) {
                flash.addFlashAttribute("error", "Choose a valid photo under 1 MB");
                return "redirect:/admin";
            }
        }
        p.setUpdatedAt(java.time.LocalDateTime.now());
        products.saveAndFlush(p);
        if (fileName != null) {
            ProductImage image = images.findFirstByProduct_ProductIdOrderByImageIdAsc(p.getProductId())
                    .orElseGet(ProductImage::new);
            image.setProduct(p);
            image.setImageUrl(fileName);
            image.setIsMain(true);
            images.save(image);
        }
        flash.addFlashAttribute("success", "პროდუქტი შენახულია");
        return "redirect:/admin";
    }
    @PostMapping("/admin/products/{id}/delete")
    public String delete(@PathVariable Long id) {
        Product p = products.findById(id).orElseThrow(); p.setIsActive(false); products.save(p);
        return "redirect:/admin";
    }
}
