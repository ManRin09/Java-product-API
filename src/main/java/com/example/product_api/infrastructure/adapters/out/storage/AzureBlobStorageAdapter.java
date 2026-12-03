package com.example.product_api.infrastructure.adapters.out.storage;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.example.product_api.domain.exception.InvalidImageException;
import com.example.product_api.domain.model.ImageData;
import com.example.product_api.domain.ports.out.ImageStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Azure Blob Storage adapter operating on a private container.
 */
@Component
public class AzureBlobStorageAdapter implements ImageStoragePort {

    private final BlobContainerClient containerClient;

    public AzureBlobStorageAdapter(
            BlobServiceClient blobServiceClient,
            @Value("${azure.storage.container-name}") String containerName
    ) {
        this.containerClient = blobServiceClient.getBlobContainerClient(containerName);
    }

    @Override
    public String uploadImage(String fileName, InputStream data, long size, String contentType) {
        ensurePrivateContainerExists();
        BlobClient blobClient = containerClient.getBlobClient(fileName);
        blobClient.upload(data, size, true);
        blobClient.setHttpHeaders(new BlobHttpHeaders().setContentType(contentType));
        return fileName;
    }

    @Override
    public ImageData downloadImage(String blobName) {
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        if (!Boolean.TRUE.equals(blobClient.exists())) {
            throw new InvalidImageException("Image blob not found: " + blobName);
        }
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        blobClient.downloadStream(outputStream);
        String contentType = blobClient.getProperties().getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }
        return new ImageData(outputStream.toByteArray(), contentType);
    }

    @Override
    public void deleteImage(String blobName) {
        if (blobName == null || blobName.isBlank()) {
            return;
        }
        BlobClient blobClient = containerClient.getBlobClient(blobName);
        blobClient.deleteIfExists();
    }

    private void ensurePrivateContainerExists() {
        // createIfNotExists() creates a private container (no public access) by default.
        containerClient.createIfNotExists();
    }
}
