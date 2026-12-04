package com.example.product_api.infrastructure.adapters.in.rest.mapper;

import com.example.product_api.domain.model.Product;
import com.example.product_api.infrastructure.adapters.in.rest.dto.ProductRequest;
import com.example.product_api.infrastructure.adapters.in.rest.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductRestMapper {

    public Product toDomain(ProductRequest request) {
        return new Product(
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.active()
        );
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageBlobName(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
