package com.example.product_api.domain.ports.in;

import com.example.product_api.domain.model.ImageData;
import com.example.product_api.domain.model.Product;

import java.io.InputStream;
import java.util.List;

public interface ProductUseCase {

    Product createProduct(Product product);

    Product getProductById(Long id);

    List<Product> getAllProducts();

    Product updateProduct(Long id, Product product);

    void deleteProduct(Long id);

    Product uploadProductImage(Long id, String fileName, InputStream data, long size, String contentType);

    ImageData getProductImage(Long id);

    Product updateProductImage(Long id, String fileName, InputStream data, long size, String contentType);
}
