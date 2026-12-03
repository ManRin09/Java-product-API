package com.example.product_api.infrastructure.adapters.in.rest.controller;

import com.example.product_api.domain.exception.InvalidImageException;
import com.example.product_api.domain.model.ImageData;
import com.example.product_api.domain.model.Product;
import com.example.product_api.domain.ports.in.ProductUseCase;
import com.example.product_api.infrastructure.adapters.in.rest.dto.ProductRequest;
import com.example.product_api.infrastructure.adapters.in.rest.dto.ProductResponse;
import com.example.product_api.infrastructure.adapters.in.rest.mapper.ProductRestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product catalog and image management endpoints")
public class ProductController {

    private final ProductUseCase productUseCase;
    private final ProductRestMapper mapper;

    public ProductController(ProductUseCase productUseCase, ProductRestMapper mapper) {
        this.productUseCase = productUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Invalid product data")
    })
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        Product created = productUseCase.createProduct(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @GetMapping
    @Operation(summary = "List all products")
    @ApiResponse(responseCode = "200", description = "Products retrieved")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        List<ProductResponse> products = productUseCase.getAllProducts().stream()
                .map(mapper::toResponse)
                .toList();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        Product product = productUseCase.getProductById(id);
        return ResponseEntity.ok(mapper.toResponse(product));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "400", description = "Invalid product data"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        Product updated = productUseCase.updateProduct(id, mapper.toDomain(request));
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product and its associated image")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productUseCase.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload an image for a product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image uploaded"),
            @ApiResponse(responseCode = "400", description = "Invalid image file"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> uploadProductImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try (InputStream inputStream = file.getInputStream()) {
            Product updated = productUseCase.uploadProductImage(
                    id,
                    file.getOriginalFilename(),
                    inputStream,
                    file.getSize(),
                    file.getContentType()
            );
            return ResponseEntity.ok(mapper.toResponse(updated));
        } catch (IOException ex) {
            throw new InvalidImageException("Failed to read uploaded image file", ex);
        }
    }

    @GetMapping("/{id}/image")
    @Operation(summary = "Download a product image")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image retrieved"),
            @ApiResponse(responseCode = "400", description = "Product has no image"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<byte[]> getProductImage(@PathVariable Long id) {
        ImageData imageData = productUseCase.getProductImage(id);
        MediaType mediaType = MediaType.parseMediaType(imageData.contentType());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .body(imageData.content());
    }

    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Replace an existing product image")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image replaced"),
            @ApiResponse(responseCode = "400", description = "Invalid image file"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> updateProductImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        try (InputStream inputStream = file.getInputStream()) {
            Product updated = productUseCase.updateProductImage(
                    id,
                    file.getOriginalFilename(),
                    inputStream,
                    file.getSize(),
                    file.getContentType()
            );
            return ResponseEntity.ok(mapper.toResponse(updated));
        } catch (IOException ex) {
            throw new InvalidImageException("Failed to read uploaded image file", ex);
        }
    }
}
