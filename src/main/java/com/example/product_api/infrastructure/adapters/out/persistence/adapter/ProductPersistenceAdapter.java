package com.example.product_api.infrastructure.adapters.out.persistence.adapter;

import com.example.product_api.domain.model.Product;
import com.example.product_api.domain.ports.out.ProductRepositoryPort;
import com.example.product_api.infrastructure.adapters.out.persistence.entity.ProductEntity;
import com.example.product_api.infrastructure.adapters.out.persistence.mapper.ProductPersistenceMapper;
import com.example.product_api.infrastructure.adapters.out.persistence.repository.SpringDataProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final SpringDataProductRepository repository;
    private final ProductPersistenceMapper mapper;

    public ProductPersistenceAdapter(SpringDataProductRepository repository, ProductPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = mapper.toEntity(product);
        ProductEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
}
