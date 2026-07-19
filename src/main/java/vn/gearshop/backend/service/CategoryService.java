package vn.gearshop.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.gearshop.backend.entity.Category;
import vn.gearshop.backend.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getParentCategories() {
        return categoryRepository.findByParentIsNull();
    }

    public List<Category> getChildCategories() {
        return categoryRepository.findAll()
                .stream()
                .filter(c -> c.getParent() != null)
                .toList();
    }

    public List<Category> getChildrenByParentId(Long parentId) {
        return categoryRepository.findByParentId(parentId);
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Category updateCategory(Long id, Category category) {
        Category oldCategory = getCategoryById(id);

        oldCategory.setName(category.getName());
        oldCategory.setDescription(category.getDescription());

        if (category.getParent() != null && category.getParent().getId() != null) {
            Category parent = getCategoryById(category.getParent().getId());
            oldCategory.setParent(parent);
        } else {
            oldCategory.setParent(null);
        }

        return categoryRepository.save(oldCategory);
    }

    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}