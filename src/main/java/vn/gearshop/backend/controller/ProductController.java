package vn.gearshop.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.dto.response.ProductResponse;
import vn.gearshop.backend.entity.Product;
import vn.gearshop.backend.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.getAllProductResponses();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return productService.getProductResponseById(id);
    }

    @GetMapping("/type/{type}")
    public List<ProductResponse> getProductsByType(
            @PathVariable String type,
            @RequestParam(required = false) String keyword
    ) {
        return productService.getProductsByType(type, keyword);
    }

    @PostMapping
    public Product create(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "Đã xóa sản phẩm số " + id + " thành công!";
    }
}