package com.beyond.ordersystem.product.controller;

import com.beyond.ordersystem.product.dto.ProductDetailDto;
import com.beyond.ordersystem.product.dto.ProductListDto;
import com.beyond.ordersystem.product.dto.ProductSearchDto;
import com.beyond.ordersystem.product.service.ProductService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // POST 상품등록 (form-data) - ADMIN
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(
            @RequestParam @NotBlank String name,
            @RequestParam @NotNull Long price,
            @RequestParam @NotBlank String category,
            @RequestParam(name = "stockQuantity") @NotNull Integer stockQuantity,
            @RequestParam(required = false) MultipartFile productImage
    ) {
        productService.create(name, price, category, stockQuantity, productImage);
        return ResponseEntity.status(HttpStatus.CREATED).body("OK");
    }

    // GET 상품상세조회 - USER
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        ProductDetailDto dto = productService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }

    // GET 상품목록조회 - USER
    // Params: page, size, productName, category
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<?> list(
            @PageableDefault(size = 10) Pageable pageable,
            @ModelAttribute ProductSearchDto searchDto
    ) {
        Page<ProductListDto> page = productService.findAll(pageable, searchDto);
        return ResponseEntity.status(HttpStatus.OK).body(page);
    }
}
