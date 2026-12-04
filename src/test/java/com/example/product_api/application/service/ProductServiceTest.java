package com.example.product_api.application.service;

import com.example.product_api.domain.exception.InvalidImageException;
import com.example.product_api.domain.exception.InvalidProductDataException;
import com.example.product_api.domain.exception.ProductNotFoundException;
import com.example.product_api.domain.model.ImageData;
import com.example.product_api.domain.model.Product;
import com.example.product_api.domain.ports.out.ImageStoragePort;
import com.example.product_api.domain.ports.out.ProductRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @Mock
    private ImageStoragePort imageStoragePort;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldCreateProductSuccessfully() {
        Product input = new Product("Keyboard", "Mechanical", new BigDecimal("99.99"), 15, true);
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Product created = productService.createProduct(input);

        assertEquals(1L, created.getId());
        assertEquals("Keyboard", created.getName());
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getUpdatedAt());
        verify(productRepositoryPort).save(input);
    }

    @Test
    void shouldGetProductByIdSuccessfully() {
        Product existing = sampleProduct(1L, null);
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));

        Product found = productService.getProductById(1L);

        assertEquals(1L, found.getId());
        assertEquals("Mouse", found.getName());
    }

    @Test
    void shouldThrowProductNotFoundWhenGettingMissingProduct() {
        when(productRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    void shouldReturnAllProducts() {
        when(productRepositoryPort.findAll()).thenReturn(List.of(sampleProduct(1L, null), sampleProduct(2L, "img.png")));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
    }

    @Test
    void shouldUpdateProductAndPreserveCreatedAtAndImageBlobName() {
        LocalDateTime originalCreatedAt = LocalDateTime.now().minusDays(5);
        Product existing = new Product(
                1L, "Old", "Old desc", new BigDecimal("20.00"), 5,
                "keep-me.jpg", true, originalCreatedAt, originalCreatedAt
        );
        Product updatePayload = new Product("New", "New desc", new BigDecimal("35.50"), 12, false);

        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = productService.updateProduct(1L, updatePayload);

        assertEquals("New", updated.getName());
        assertEquals(new BigDecimal("35.50"), updated.getPrice());
        assertEquals(12, updated.getStock());
        assertEquals(false, updated.getActive());
        assertEquals(originalCreatedAt, updated.getCreatedAt());
        assertEquals("keep-me.jpg", updated.getImageBlobName());
        verify(productRepositoryPort).save(existing);
    }

    @Test
    void shouldDeleteProductWithImageAndInvokeDeleteImage() {
        Product existing = sampleProduct(1L, "blob-123.png");
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));

        productService.deleteProduct(1L);

        verify(imageStoragePort).deleteImage("blob-123.png");
        verify(productRepositoryPort).deleteById(1L);
    }

    @Test
    void shouldDeleteProductWithoutImageWithoutCallingDeleteImage() {
        Product existing = sampleProduct(1L, null);
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));

        productService.deleteProduct(1L);

        verify(imageStoragePort, never()).deleteImage(anyString());
        verify(productRepositoryPort).deleteById(1L);
    }

    @Test
    void shouldThrowProductNotFoundWhenDeletingMissingProduct() {
        when(productRepositoryPort.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(404L));
        verify(productRepositoryPort, never()).deleteById(anyLong());
        verify(imageStoragePort, never()).deleteImage(anyString());
    }

    @ParameterizedTest
    @CsvSource({
            "photo.jpg, image/jpeg, .jpg",
            "photo.jpeg, image/jpeg, .jpg",
            "graphic.png, image/png, .png",
            "banner.webp, image/webp, .webp"
    })
    void shouldUploadValidImages(String fileName, String contentType, String expectedExtension) {
        Product existing = sampleProduct(1L, null);
        byte[] bytes = new byte[]{1, 2, 3, 4};
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(imageStoragePort.uploadImage(anyString(), any(InputStream.class), eq((long) bytes.length), eq(contentType)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = productService.uploadProductImage(
                1L, fileName, new ByteArrayInputStream(bytes), bytes.length, contentType
        );

        ArgumentCaptor<String> blobCaptor = ArgumentCaptor.forClass(String.class);
        verify(imageStoragePort).uploadImage(blobCaptor.capture(), any(InputStream.class), eq(4L), eq(contentType));
        assertTrue(blobCaptor.getValue().endsWith(expectedExtension));
        assertEquals(blobCaptor.getValue(), updated.getImageBlobName());
    }

    @Test
    void shouldReplaceExistingImageAndDeletePreviousBlob() {
        Product existing = sampleProduct(1L, "old-blob.jpg");
        byte[] bytes = new byte[]{10, 20, 30};
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(imageStoragePort.uploadImage(anyString(), any(InputStream.class), eq(3L), eq("image/png")))
                .thenAnswer(inv -> inv.getArgument(0));
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = productService.updateProductImage(
                1L, "new.png", new ByteArrayInputStream(bytes), bytes.length, "image/png"
        );

        verify(imageStoragePort).deleteImage("old-blob.jpg");
        assertTrue(updated.getImageBlobName().endsWith(".png"));
    }

    @Test
    void shouldRejectUnsupportedImageFormat() {
        byte[] bytes = new byte[]{1, 2, 3};

        assertThrows(InvalidImageException.class, () -> productService.uploadProductImage(
                1L, "document.pdf", new ByteArrayInputStream(bytes), bytes.length, "application/pdf"
        ));
        assertThrows(InvalidImageException.class, () -> productService.uploadProductImage(
                1L, "anim.gif", new ByteArrayInputStream(bytes), bytes.length, "image/gif"
        ));

        verify(imageStoragePort, never()).uploadImage(anyString(), any(), anyLong(), anyString());
    }

    @Test
    void shouldRejectImageExceedingFiveMegabytes() {
        long overLimit = (5L * 1024L * 1024L) + 1L;
        InputStream stream = new ByteArrayInputStream(new byte[]{1});

        assertThrows(InvalidImageException.class, () -> productService.uploadProductImage(
                1L, "huge.png", stream, overLimit, "image/png"
        ));

        verify(imageStoragePort, never()).uploadImage(anyString(), any(), anyLong(), anyString());
    }

    @Test
    void shouldGetProductImageSuccessfully() {
        Product existing = sampleProduct(1L, "blob.webp");
        byte[] expectedBytes = new byte[]{5, 6, 7};
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(imageStoragePort.downloadImage("blob.webp")).thenReturn(new ImageData(expectedBytes, "image/webp"));

        ImageData result = productService.getProductImage(1L);

        assertArrayEquals(expectedBytes, result.content());
        assertEquals("image/webp", result.contentType());
    }

    @Test
    void shouldThrowWhenGettingImageForProductWithoutImage() {
        Product existing = sampleProduct(1L, null);
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(InvalidImageException.class, () -> productService.getProductImage(1L));
        verify(imageStoragePort, never()).downloadImage(anyString());
    }

    @Test
    void shouldThrowInvalidProductDataOnInvalidDomainInputs() {
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Valid", "Desc", BigDecimal.ZERO, 1, true));
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Valid", "Desc", new BigDecimal("10.00"), -5, true));
    }

    private Product sampleProduct(Long id, String imageBlobName) {
        LocalDateTime now = LocalDateTime.now();
        return new Product(id, "Mouse", "Wireless mouse", new BigDecimal("29.99"), 20, imageBlobName, true, now, now);
    }
}
