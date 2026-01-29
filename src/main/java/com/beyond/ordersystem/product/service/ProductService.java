package com.beyond.ordersystem.product.service;

import com.beyond.ordersystem.product.domain.Product;
import com.beyond.ordersystem.product.dto.ProductDetailDto;
import com.beyond.ordersystem.product.dto.ProductListDto;
import com.beyond.ordersystem.product.dto.ProductSearchDto;
import com.beyond.ordersystem.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 1) 상품등록 (ADMIN)
    public void create(String name, Long price, String category, Integer stockQuantity, MultipartFile productImage) {
        String originalName = null;
        String storedPath = null;

        if (productImage != null && !productImage.isEmpty()) {
            originalName = productImage.getOriginalFilename();
            storedPath = storeFile(productImage);
        }

        Product product = Product.builder()
                .name(name)
                .price(price)
                .category(category)
                .stockQuantity(stockQuantity)
                .imageOriginalName(originalName)
                .imageStoredPath(storedPath)
                .build();

        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public ProductDetailDto findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("product not found"));
        return ProductDetailDto.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductListDto> findAll(Pageable pageable, ProductSearchDto search) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (search != null) {
            if (search.getProductName() != null && !search.getProductName().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.like(root.get("name"), "%" + search.getProductName() + "%"));
            }
            if (search.getCategory() != null && !search.getCategory().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), search.getCategory()));
            }
        }

        return productRepository.findAll(spec, pageable)
                .map(ProductListDto::fromEntity);
    }

    private String storeFile(MultipartFile file) {
        try {
            Path baseDir = Paths.get(uploadDir, "products");
            Files.createDirectories(baseDir);

            String ext = "";
            String originalName = file.getOriginalFilename();
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf('.'));
            }

            String storedFileName = UUID.randomUUID() + ext;
            Path target = baseDir.resolve(storedFileName);
            file.transferTo(target);

            // DB에는 상대경로 저장
            return baseDir.resolve(storedFileName).toString().replace("\\", "/");
        } catch (IOException e) {
            throw new IllegalArgumentException("file upload failed");
        }
    }
}
