package com.example.product_api.application.service;

import com.example.product_api.domain.exception.InvalidImageException;
import com.example.product_api.domain.exception.ProductNotFoundException;
import com.example.product_api.domain.model.ImageData;
import com.example.product_api.domain.model.Product;
import com.example.product_api.domain.ports.in.ProductUseCase;
import com.example.product_api.domain.ports.out.ImageStoragePort;
import com.example.product_api.domain.ports.out.ProductRepositoryPort;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Application service implementing product management and image handling use cases.
 */
public class ProductService implements ProductUseCase {

    public static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024L * 1024L;

    private static final Map<String, String> ALLOWED_CONTENT_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private final ProductRepositoryPort productRepositoryPort;
    private final ImageStoragePort imageStoragePort;

    public ProductService(ProductRepositoryPort productRepositoryPort, ImageStoragePort imageStoragePort) {
        this.productRepositoryPort = Objects.requireNonNull(productRepositoryPort, "productRepositoryPort must not be null");
        this.imageStoragePort = Objects.requireNonNull(imageStoragePort, "imageStoragePort must not be null");
    }

    @Override
    public Product createProduct(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        product.validate();
        LocalDateTime now = LocalDateTime.now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        if (product.getActive() == null) {
            product.setActive(Boolean.TRUE);
        }
        return productRepositoryPort.save(product);
    }

    @Override
    public Product getProductById(Long id) {
        return findProductOrThrow(id);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepositoryPort.findAll();
    }

    @Override
    public Product updateProduct(Long id, Product updatedData) {
        Objects.requireNonNull(updatedData, "Updated product data must not be null");
        updatedData.validate();

        Product existing = findProductOrThrow(id);
        existing.updateDetails(
                updatedData.getName(),
                updatedData.getDescription(),
                updatedData.getPrice(),
                updatedData.getStock(),
                updatedData.getActive()
        );
        return productRepositoryPort.save(existing);
    }

    @Override
    public void deleteProduct(Long id) {
        Product existing = findProductOrThrow(id);
        if (existing.hasImage()) {
            imageStoragePort.deleteImage(existing.getImageBlobName());
        }
        productRepositoryPort.deleteById(id);
    }

    @Override
    public Product uploadProductImage(Long id, String fileName, InputStream data, long size, String contentType) {
        return storeOrReplaceImage(id, fileName, data, size, contentType);
    }

    @Override
    public ImageData getProductImage(Long id) {
        Product product = findProductOrThrow(id);
        if (!product.hasImage()) {
            throw new InvalidImageException("Product with id " + id + " does not have an associated image");
        }
        return imageStoragePort.downloadImage(product.getImageBlobName());
    }

    @Override
    public Product updateProductImage(Long id, String fileName, InputStream data, long size, String contentType) {
        return storeOrReplaceImage(id, fileName, data, size, contentType);
    }

    private Product storeOrReplaceImage(Long id, String fileName, InputStream data, long size, String contentType) {
        String normalizedContentType = validateImageAndNormalizeType(fileName, data, size, contentType);
        Product product = findProductOrThrow(id);

        String previousBlobName = product.getImageBlobName();
        String newBlobName = generateUniqueBlobName(normalizedContentType);

        String storedBlobName = imageStoragePort.uploadImage(newBlobName, data, size, normalizedContentType);

        if (previousBlobName != null && !previousBlobName.isBlank()) {
            imageStoragePort.deleteImage(previousBlobName);
        }

        product.assignImage(storedBlobName);
        return productRepositoryPort.save(product);
    }

    private Product findProductOrThrow(Long id) {
        return productRepositoryPort.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private String validateImageAndNormalizeType(String fileName, InputStream data, long size, String contentType) {
        if (data == null || size <= 0) {
            throw new InvalidImageException("Image file must not be empty");
        }
        if (size > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidImageException("Image size exceeds the maximum allowed limit of 5 MB");
        }
        if (contentType == null || contentType.isBlank()) {
            throw new InvalidImageException("Image content type is required");
        }

        String normalizedType = contentType.toLowerCase(Locale.ROOT).trim();
        if (!ALLOWED_CONTENT_TYPES.containsKey(normalizedType)) {
            throw new InvalidImageException("Unsupported image format. Allowed formats are JPG, PNG, and WebP");
        }

        if (fileName != null && !fileName.isBlank()) {
            validateFileExtension(fileName);
        }

        return normalizedType;
    }

    private void validateFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == fileName.length() - 1) {
            throw new InvalidImageException("Image file must have a valid extension (.jpg, .jpeg, .png, .webp)");
        }
        String ext = fileName.substring(lastDot).toLowerCase(Locale.ROOT);
        if (!ext.equals(".jpg") && !ext.equals(".jpeg") && !ext.equals(".png") && !ext.equals(".webp")) {
            throw new InvalidImageException("Unsupported image extension. Allowed extensions are .jpg, .jpeg, .png, .webp");
        }
    }

    private String generateUniqueBlobName(String normalizedContentType) {
        String extension = ALLOWED_CONTENT_TYPES.get(normalizedContentType);
        return UUID.randomUUID() + extension;
    }
}
