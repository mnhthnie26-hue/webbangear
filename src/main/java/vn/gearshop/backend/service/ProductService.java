package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.gearshop.backend.dto.response.ProductResponse;
import vn.gearshop.backend.entity.Category;
import vn.gearshop.backend.entity.Product;
import vn.gearshop.backend.repository.CategoryRepository;
import vn.gearshop.backend.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<ProductResponse> getAllProductResponses() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::fromProduct)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsByType(String type, String keyword) {
        String categoryName = convertTypeToCategoryName(type);

        List<Product> products;

        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productRepository.findByCategoryNameContainingIgnoreCaseAndNameContainingIgnoreCase(
                    categoryName,
                    keyword.trim()
            );
        } else {
            products = productRepository.findByCategoryNameContainingIgnoreCase(categoryName);
        }

        return products.stream()
                .map(ProductResponse::fromProduct)
                .collect(Collectors.toList());
    }

    public ProductResponse getProductResponseById(Long id) {
        Product product = getProductById(id);
        return ProductResponse.fromProduct(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm!"));
    }

    public Product createProduct(Product product) {
        attachCategory(product);
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = getProductById(id);

        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setStockQuantity(productDetails.getStockQuantity());
        product.setImageUrl(productDetails.getImageUrl());
        product.setDescription(productDetails.getDescription());

        if (productDetails.getCategory() != null && productDetails.getCategory().getId() != null) {
            Category category = categoryRepository.findById(productDetails.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục!"));
            product.setCategory(category);
        }

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm!");
        }

        productRepository.deleteById(id);
    }

    private void attachCategory(Product product) {
        if (product.getCategory() != null && product.getCategory().getId() != null) {
            Category category = categoryRepository.findById(product.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục!"));
            product.setCategory(category);
        } else {
            throw new RuntimeException("Sản phẩm bắt buộc phải có Category ID!");
        }
    }

    private String convertTypeToCategoryName(String type) {
        if (type == null) {
            return "";
        }

        switch (type.toLowerCase()) {
            case "gaming":
                return "Gaming Gear";

            case "office":
                return "Office Gear";

            case "used":
            case "2n":
                return "Sản phẩm 2N";

            default:
                return type;
        }
    }
}