package com.example.product_api.infrastructure.config;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.example.product_api.application.service.ProductService;
import com.example.product_api.domain.ports.in.ProductUseCase;
import com.example.product_api.domain.ports.out.ImageStoragePort;
import com.example.product_api.domain.ports.out.ProductRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public ProductUseCase productUseCase(
            ProductRepositoryPort productRepositoryPort,
            ImageStoragePort imageStoragePort
    ) {
        return new ProductService(productRepositoryPort, imageStoragePort);
    }

    @Bean
    public BlobServiceClient blobServiceClient(
            @Value("${azure.storage.connection-string}") String connectionString
    ) {
        return new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient();
    }
}
