package com.ept.ecommerce.service;

import com.ept.ecommerce.dto.product.ProductResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    List<ProductResponse> listAll();

    ProductResponse getById(Long id);

    ProductResponse create(String name, String description, BigDecimal price);

    ProductResponse update(Long id, String name, String description, BigDecimal price);

    void delete(Long id);
}
