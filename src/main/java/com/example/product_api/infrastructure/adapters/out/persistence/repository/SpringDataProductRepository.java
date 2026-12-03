package com.example.product_api.infrastructure.adapters.out.persistence.repository;

import com.example.product_api.infrastructure.adapters.out.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, Long> {
}
