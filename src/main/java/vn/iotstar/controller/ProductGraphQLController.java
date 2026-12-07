package vn.iotstar.controller;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;

import vn.iotstar.dto.PageResult;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Controller
public class ProductGraphQLController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductGraphQLController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productRepository.findAllByOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryCategoryIdOrderByUnitPriceAsc(categoryId);
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Product> products(
            @Argument String keyword,
            @Argument Long categoryId,
            @Argument Integer page,
            @Argument Integer size,
            @Argument String sortDir) {
        int pageIndex = page != null && page >= 0 ? page : 0;
        int pageSize = size != null && size > 0 ? Math.min(size, 50) : 5;
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(pageIndex, pageSize, Sort.by(direction, "unitPrice"));

        boolean hasKeyword = StringUtils.hasText(keyword);
        Page<Product> result;
        if (categoryId != null && hasKeyword) {
            result = productRepository.findByCategoryCategoryIdAndProductNameContainingIgnoreCase(
                    categoryId, keyword.trim(), pageable);
        } else if (categoryId != null) {
            result = productRepository.findByCategoryCategoryId(categoryId, pageable);
        } else if (hasKeyword) {
            result = productRepository.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            result = productRepository.findAll(pageable);
        }
        return PageResult.from(result);
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        validateInput(input);
        Category category = categoryRepository.findById(input.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục id=" + input.categoryId()));

        Product product = new Product();
        applyFields(product, input, category);
        product.setCreateDate(new Date());
        return productRepository.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        validateInput(input);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm id=" + id));
        Category category = categoryRepository.findById(input.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục id=" + input.categoryId()));

        applyFields(existing, input, category);
        return productRepository.save(existing);
    }

    @MutationMapping
    public boolean deleteProduct(@Argument Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private void validateInput(ProductInput input) {
        if (input == null || !StringUtils.hasText(input.productName())) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (input.unitPrice() < 0 || input.quantity() < 0 || input.discount() < 0) {
            throw new IllegalArgumentException("Giá, số lượng và giảm giá không được âm");
        }
        if (input.categoryId() == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục");
        }
    }

    private void applyFields(Product target, ProductInput input, Category category) {
        target.setProductName(input.productName().trim());
        target.setQuantity(input.quantity());
        target.setUnitPrice(input.unitPrice());
        target.setImages(input.images());
        target.setDescription(input.description() != null ? input.description().trim() : "");
        target.setDiscount(input.discount());
        target.setStatus(input.status());
        target.setCategory(category);
    }
}
