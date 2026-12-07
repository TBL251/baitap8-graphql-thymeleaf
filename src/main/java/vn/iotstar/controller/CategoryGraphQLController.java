package vn.iotstar.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.PageResult;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;

@Controller
public class CategoryGraphQLController {

    private final CategoryRepository categoryRepository;

    public CategoryGraphQLController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Category> allCategories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryId"));
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Category> categories(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int pageIndex = page != null && page >= 0 ? page : 0;
        int pageSize = size != null && size > 0 ? Math.min(size, 50) : 5;
        PageRequest pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.ASC, "categoryId"));

        Page<Category> result = StringUtils.hasText(keyword)
                ? categoryRepository.findByCategoryNameContainingIgnoreCase(keyword.trim(), pageable)
                : categoryRepository.findAll(pageable);
        return PageResult.from(result);
    }

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        if (input == null || !StringUtils.hasText(input.categoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        String name = input.categoryName().trim();
        if (categoryRepository.findByCategoryNameIgnoreCase(name).isPresent()) {
            throw new IllegalArgumentException("Danh mục đã tồn tại: " + name);
        }
        Category category = new Category();
        category.setCategoryName(name);
        category.setIcon(input.icon());
        return categoryRepository.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục id=" + id));
        if (input == null || !StringUtils.hasText(input.categoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống");
        }
        existing.setCategoryName(input.categoryName().trim());
        existing.setIcon(input.icon());
        return categoryRepository.save(existing);
    }

    @MutationMapping
    public boolean deleteCategory(@Argument Long id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
