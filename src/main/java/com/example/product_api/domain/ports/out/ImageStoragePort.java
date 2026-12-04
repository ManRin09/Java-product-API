package com.example.product_api.domain.ports.out;

import com.example.product_api.domain.model.ImageData;

import java.io.InputStream;

public interface ImageStoragePort {

    String uploadImage(String fileName, InputStream data, long size, String contentType);

    ImageData downloadImage(String blobName);

    void deleteImage(String blobName);
}
