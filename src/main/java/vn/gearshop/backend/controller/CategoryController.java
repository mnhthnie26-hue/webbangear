package vn.gearshop.backend.controller;

import org.springframework.web.bind.annotation.*;
import vn.gearshop.backend.entity.Category;
import vn.gearshop.backend.repository.CategoryRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toCategoryMap)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getCategoryById(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        return toCategoryMap(category);
    }

    @PostMapping
    public Map<String, Object> createCategory(@RequestBody Map<String, Object> request) {
        Category category = new Category();

        category.setName(getString(request, "name"));
        category.setDescription(getString(request, "description"));

        Long parentId = getParentIdFromRequest(request);

        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha"));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        Category saved = categoryRepository.save(category);

        return toCategoryMap(saved);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateCategory(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        category.setName(getString(request, "name"));
        category.setDescription(getString(request, "description"));

        Long parentId = getParentIdFromRequest(request);

        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục cha"));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        Category saved = categoryRepository.save(category);

        return toCategoryMap(saved);
    }

    @DeleteMapping("/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return "Đã xóa danh mục thành công";
    }

    private Map<String, Object> toCategoryMap(Category category) {
        Map<String, Object> map = new HashMap<>();

        map.put("id", category.getId());
        map.put("name", category.getName());
        map.put("description", category.getDescription());

        if (category.getParent() != null) {
            map.put("parentId", category.getParent().getId());
            map.put("parentName", category.getParent().getName());
        } else {
            map.put("parentId", null);
            map.put("parentName", null);
        }

        return map;
    }

    private String getString(Map<String, Object> request, String key) {
        Object value = request.get(key);
        return value == null ? "" : value.toString();
    }

    private Long getParentIdFromRequest(Map<String, Object> request) {
        Object parentIdValue = request.get("parentId");

        if (parentIdValue != null && !parentIdValue.toString().isBlank()) {
            return Long.valueOf(parentIdValue.toString());
        }

        Object parentObject = request.get("parent");

        if (parentObject instanceof Map<?, ?> parentMap) {
            Object idValue = parentMap.get("id");

            if (idValue != null && !idValue.toString().isBlank()) {
                return Long.valueOf(idValue.toString());
            }
        }

        return null;
    }
}