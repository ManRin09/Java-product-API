package com.example.product_api.domain.model;

import java.util.Objects;

/**
 * Immutable value object representing image binary content and its MIME type.
 */
public record ImageData(byte[] content, String contentType) {

    public ImageData {
        Objects.requireNonNull(content, "Image content must not be null");
        Objects.requireNonNull(contentType, "Image contentType must not be null");
    }
}
