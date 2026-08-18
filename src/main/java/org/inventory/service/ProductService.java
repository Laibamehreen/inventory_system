package org.inventory.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.inventory.dto.request.CreateProductRequest;
import org.inventory.dto.response.ProductResponse;
import org.inventory.entity.Product;
import org.inventory.exception.BadRequestException;
import org.inventory.exception.ResourceNotFoundException;
import org.inventory.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final String uploadDir = "uploads/products/";

    @Transactional
    public ProductResponse addProd(CreateProductRequest req, MultipartFile image) {
        log.info("Attempting to create product with SKU: {}", req.getSku());

        if (productRepository.findBySku(req.getSku()).isPresent()) {
            log.warn("Product creation failed. Duplicate SKU: {}", req.getSku());
            throw new BadRequestException("Product with SKU '" + req.getSku() + "' already exists");
        }

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        Product prod = Product.builder()
                .name(req.getName())
                .sku(req.getSku())
                .price(req.getPrice())
                .count(req.getCount())
                .imageUrl(imageUrl)
                .build();

        Product savedProduct = productRepository.save(prod);
        log.info("Successfully created product with ID: {} and SKU: {}", savedProduct.getId(), savedProduct.getSku());

        return ProductResponse.builder()
                .responseCode("201")
                .responseMessage("Product created successfully")
                .data(List.of(mapToProductData(savedProduct)))
                .build();
    }

    public Page<ProductResponse.ProductData> getAllProducts(String search, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.info("Fetching products with search: '{}', minPrice: {}, maxPrice: {}", search, minPrice, maxPrice);
        return productRepository.findWithFilters(search, minPrice, maxPrice, pageable)
                .map(this::mapToProductData);
    }

    public ProductResponse getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        return ProductResponse.builder()
                .responseCode("200")
                .responseMessage("Product retrieved successfully")
                .data(List.of(mapToProductData(product)))
                .build();
    }

    private String saveImage(MultipartFile file) {
        try {
            Path root = Paths.get(uploadDir);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }
            String originalExt = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + (originalExt != null ? "." + originalExt : "");
            Path targetPath = root.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/" + uploadDir + fileName;
        } catch (IOException e) {
            log.error("Failed to upload product image: {}", e.getMessage());
            throw new BadRequestException("Failed to store product image: " + e.getMessage());
        }
    }

    private ProductResponse.ProductData mapToProductData(Product product) {
        return ProductResponse.ProductData.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .price(product.getPrice())
                .count(product.getCount())
                .imageUrl(product.getImageUrl())
                .build();
    }
}