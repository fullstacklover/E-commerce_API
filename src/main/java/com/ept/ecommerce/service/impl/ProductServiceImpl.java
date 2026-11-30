package com.ept.ecommerce.service.impl;

import com.ept.ecommerce.dto.product.ProductResponse;
import com.ept.ecommerce.entity.Product;
import com.ept.ecommerce.exception.ResourceNotFoundException;
import com.ept.ecommerce.repository.ProductRepository;
import com.ept.ecommerce.service.ProductService;
import com.ept.ecommerce.validation.FieldValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    @Override
    @Transactional
    public ProductResponse create(String rawName, String rawDescription, BigDecimal rawPrice) {
        Map<String, String> errors = FieldValidator.newErrorBag();
        String name = FieldValidator.validateName("name", rawName, errors);
        String description = FieldValidator.validateDescription(rawDescription, errors);
        BigDecimal price = FieldValidator.validatePrice(rawPrice, errors);
        FieldValidator.failIfErrors(errors);

        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .build();
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, String rawName, String rawDescription, BigDecimal rawPrice) {
        Product product = findOrThrow(id);

        Map<String, String> errors = FieldValidator.newErrorBag();
        String name = FieldValidator.validateName("name", rawName, errors);
        String description = FieldValidator.validateDescription(rawDescription, errors);
        BigDecimal price = FieldValidator.validatePrice(rawPrice, errors);
        FieldValidator.failIfErrors(errors);

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        productRepository.delete(product);
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : id=" + id));
    }
}
